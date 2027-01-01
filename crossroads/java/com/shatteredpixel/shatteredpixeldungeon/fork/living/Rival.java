package com.shatteredpixel.shatteredpixeldungeon.fork.living;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

/**
 * Another adventurer on the way down. You meet them once in each of the first four regions, and can
 * trade, hire them for the floor or fight. If you take too long they get to a chest before you.
 * Everything is decided when a floor is made: nothing runs while they are not on screen.
 */
public class Rival extends DirectableAlly {

	//what they think of you, kept for the whole run under this key
	private static final String STATE = "rival";
	public static final int UNMET = 0, NEUTRAL = 1, FRIEND = 2, FOE = 3, DEAD = 4;

	//turns per floor before they start to get ahead of you
	public static final int PACE = 1100;

	{
		spriteClass = Sprite.class;
		alignment = Alignment.NEUTRAL;
		state = PASSIVE;
		properties.add(Property.MINIBOSS);
		EXP = 0;
	}

	private Item taken;      //what they got before you
	private Item sale;       //what they offer
	private int hiredOn = 0;    //the floor they were hired for
	private int home = 0;       //the floor they were made on, 0 in saves up to v2.0

	private static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.RIVAL) && ForkSettings.on(ForkSettings.Feature.QUESTS);
	}

	//on one floor of each of SPD's first four regions
	private static boolean floorHere(){
		if (Dungeon.branch != 0 || Dungeon.depth > 19) return false;
		int r = (Dungeon.depth - 1) / 5;
		Living.pushSeed(700 + r);
		int floor = Random.IntRange(r == 0 ? 3 : 2, 4);
		Random.popGenerator();
		return (Dungeon.depth - 1) % 5 + 1 == floor;
	}

	public static HeroClass look(){
		Living.pushSeed(699);
		HeroClass c;
		do {
			c = Random.oneOf(HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS, HeroClass.DUELIST, HeroClass.CLERIC);
		} while (Dungeon.hero != null && c == Dungeon.hero.heroClass);
		Random.popGenerator();
		return c;
	}

	//friends to the end of the run: neither dead nor a foe
	public static boolean dead(){
		return ForkQuests.get(STATE) == DEAD;
	}

	public static boolean befriended(){
		return ForkQuests.get(STATE) == FRIEND;
	}

	public static void place( Level level ){
		if (!on() || !floorHere() || ForkQuests.get(STATE) == DEAD) return;
		int cell = QuestNPC.freeCell(level, level.entrance(), 6);
		if (cell < 0) return;
		Rival r = new Rival();
		r.setup();
		r.pos = cell;
		if (Statistics.duration > PACE * (float) com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions.displayDepth()) r.taken = takeChest(level);
		if (ForkQuests.get(STATE) == FOE) r.becomeFoe();
		level.mobs.add(r);
	}

	private static int healthAt( int depth ){
		return 25 + 8 * depth;
	}

	/**
	 * Up to v2.0 rivals followed the hero down the stairs without being hired, and piled up. Leaves only the one
	 * who belongs to this floor, and nobody once the rival is dead. Runs before those who come along arrive.
	 */
	static void sendStraysAway( Level level ){
		Rival stays = null;
		for (Mob m : level.mobs.toArray(new Mob[0])){
			if (!(m instanceof Rival)) continue;
			Rival r = (Rival) m;
			if (r.alignment == Alignment.ALLY && r.hiredOn != here()) continue; //says goodbye on their first turn
			if (r.alignment != Alignment.ALLY && !r.belongsHere()) level.mobs.remove(r);
			else if (stays == null) stays = r;
			else if (r.closerToHome(stays)){
				level.mobs.remove(stays);
				stays = r;
			} else level.mobs.remove(r);
		}
		if (stays != null && stays.home == 0) stays.home = here();
	}

	private boolean belongsHere(){
		if (ForkQuests.get(STATE) == DEAD) return false;
		return home == 0 ? floorHere() : home == here();
	}

	//somebody hired goes first; in older saves only their health tells on which floor they were made
	private boolean closerToHome( Rival other ){
		if ((alignment == Alignment.ALLY) != (other.alignment == Alignment.ALLY)) return alignment == Alignment.ALLY;
		return Math.abs(HT - healthAt(Dungeon.depth)) < Math.abs(other.HT - healthAt(Dungeon.depth));
	}

	public void setup(){
		int d = Dungeon.scalingDepth();
		home = here();
		HP = HT = healthAt(d);
		defenseSkill = 5 + d;
		do {
			sale = Generator.random(Random.oneOf(Generator.Category.WEAPON, Generator.Category.ARMOR,
					Generator.Category.WAND, Generator.Category.RING));
		} while (sale == null);
		sale.cursed = false;
		sale.identify(false);
	}

	//opens a chest and leaves it empty; never the floor's keys or guaranteed items
	private static Item takeChest( Level level ){
		for (Heap h : level.heaps.valueList()){
			if (h.type != Heap.Type.CHEST || h.size() != 1) continue;
			Item i = h.peek();
			if (i.unique || i instanceof Key || i instanceof Artifact) continue;
			level.heaps.remove(h.pos);
			return i;
		}
		return null;
	}

	private static Rival onFloor(){
		for (Mob m : Dungeon.level.mobs) if (m instanceof Rival && m.isAlive()) return (Rival) m;
		return null;
	}

	public static void announce(){
		Rival r = onFloor();
		if (r == null) return;
		if (r.taken != null) GLog.w(Messages.get(Rival.class, "ahead", r.name(), r.taken.name()));
		else GLog.i(Messages.get(Rival.class, "around"));
	}

	private static int here(){
		return Dungeon.depth + 1000 * Dungeon.branch;
	}

	//somebody hired works for one floor only
	private void vanish(){
		if (sprite != null && sprite.visible) CellEmitter.get(pos).burst(Speck.factory(Speck.WOOL), 6);
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	private void becomeFoe(){
		alignment = Alignment.ENEMY;
		hiredOn = 0;
		state = WANDERING;
	}

	private void turnAgainst(){
		if (alignment == Alignment.ENEMY) return;
		ForkQuests.set(STATE, FOE);
		becomeFoe();
		state = HUNTING;
		aggro(Dungeon.hero);
		if (Dungeon.level.heroFOV[pos]) yell(Messages.get(Rival.class, "fight"));
	}

	@Override
	public String name() {
		return Messages.get(Rival.class, "name_" + look().name().toLowerCase());
	}

	@Override
	public String description() {
		String s = Messages.get(Rival.class, "desc");
		return taken == null ? s : s + "\n\n" + Messages.get(Rival.class, "carries", taken.name());
	}

	@Override
	protected boolean act() {
		if (alignment == Alignment.NEUTRAL){
			if (Dungeon.level.heroFOV[pos] && Dungeon.hero != null && sprite != null) sprite.turnTo(pos, Dungeon.hero.pos);
			spend(TICK);
			return true;
		}
		if (alignment == Alignment.ALLY && hiredOn != here()){
			yell(Messages.get(Rival.class, "farewell"));
			vanish();
			return true;
		}
		return super.act();
	}

	//as an enemy they look for you like any other would, instead of following you around
	@Override
	protected Char chooseEnemy() {
		if (alignment == Alignment.ENEMY && Dungeon.hero != null && fieldOfView != null
				&& fieldOfView[Dungeon.hero.pos] && Dungeon.hero.invisible <= 0) return Dungeon.hero;
		return super.chooseEnemy();
	}

	@Override
	public int attackSkill( Char target ) {
		return 10 + Dungeon.scalingDepth();
	}

	@Override
	public int damageRoll() {
		int d = Dungeon.scalingDepth();
		return Random.NormalIntRange(2 + d / 2, 6 + d);
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 1 + Dungeon.scalingDepth() / 2);
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (alignment == Alignment.NEUTRAL) turnAgainst();
		super.damage(dmg, src);
	}

	private int salePrice(){
		int price = sale.value() * (3 + Dungeon.depth / 5);
		return ForkQuests.get(STATE) == FRIEND ? price * 3 / 4 : price;
	}

	private static int hirePrice(){
		return 40 + 15 * Dungeon.depth;
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero || alignment != Alignment.NEUTRAL) return super.interact(c);
		if (sprite != null) sprite.turnTo(pos, c.pos);
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				talk();
			}
		});
		return true;
	}

	private void talk(){
		if (ForkQuests.get(STATE) == UNMET) ForkQuests.set(STATE, NEUTRAL);
		ForkQuests.log("rival", Dungeon.depth);
		String text = Messages.get(Rival.class, ForkQuests.get(STATE) == FRIEND ? "hello_friend" : "hello");
		if (taken != null) text += "\n\n" + Messages.get(Rival.class, "boast", taken.name());
		text = com.shatteredpixel.shatteredpixeldungeon.fork.story.AmuletTalk.after(this, text);
		final boolean sells = sale != null;
		String hire = Messages.get(Rival.class, "opt_hire", hirePrice());
		String fight = Messages.get(Rival.class, "opt_fight"), bye = Messages.get(Rival.class, "opt_bye");
		String[] options = sells ? new String[]{ Messages.get(Rival.class, "opt_buy", sale.title(), salePrice()), hire, fight, bye }
				: new String[]{ hire, fight, bye };
		//called while the window is being made: may only use captured variables
		final boolean canBuy = sells && Dungeon.gold >= salePrice(), canHire = Dungeon.gold >= hirePrice();
		GameScene.show(new WndOptions(sprite(), Messages.titleCase(name()), text, options){
			@Override
			protected boolean enabled( int index ) {
				int i = sells ? index : index + 1;
				return i == 0 ? canBuy : i != 1 || canHire;
			}

			@Override
			protected String lockedReason( int index ) {
				int i = sells ? index : index + 1;
				return com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.gold(i == 0 ? salePrice() : hirePrice());
			}

			@Override
			protected void onSelect( int index ) {
				if (alignment != Alignment.NEUTRAL || !isAlive()) return;
				if (!sells) index++;
				if (index == 0) buy();
				else if (index == 1) hire();
				else if (index == 2) turnAgainst();
			}
		});
	}

	private boolean pay( int price ){
		if (Dungeon.gold < price){
			yell(Messages.get(Rival.class, "no_gold"));
			return false;
		}
		Dungeon.gold -= price;
		Sample.INSTANCE.play(Assets.Sounds.GOLD);
		ForkQuests.set(STATE, FRIEND);
		return true;
	}

	private void buy(){
		if (!pay(salePrice())) return;
		Item i = sale;
		sale = null;
		if (!i.doPickUp(Dungeon.hero)) Dungeon.level.drop(i, Dungeon.hero.pos).sprite.drop();
	}

	private void hire(){
		if (!pay(hirePrice())) return;
		alignment = Alignment.ALLY;
		hiredOn = here();
		followHero();
		//the first time they tell you their dream, later they start to doubt it
		String said = ForkQuests.get("rival_dream") == 0 ? "dream_" + look().name().toLowerCase(java.util.Locale.ENGLISH) : "doubt";
		ForkQuests.set("rival_dream", 1);
		GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest(this, Messages.get(Rival.class, said)));
	}

	@Override
	public void die( Object cause ) {
		boolean foe = alignment == Alignment.ENEMY;
		ForkQuests.set(STATE, DEAD);
		super.die(cause);
		ForkQuests.finish("rival");
		if (taken != null) Dungeon.level.drop(taken, pos);
		if (foe && sale != null) Dungeon.level.drop(sale, pos);
		taken = sale = null;
		GLog.w(Messages.get(Rival.class, "died", name()));
	}

	@Override
	public void storeInBundle( Bundle b ) {
		super.storeInBundle(b);
		b.put("taken", taken);
		b.put("sale", sale);
		b.put("hired_on", hiredOn);
		b.put("home", home);
		b.put("side", alignment.name());
		b.put("defense", defenseSkill);
	}

	@Override
	public void restoreFromBundle( Bundle b ) {
		super.restoreFromBundle(b);
		taken = (Item) b.get("taken");
		sale = (Item) b.get("sale");
		hiredOn = b.getInt("hired_on");
		home = b.getInt("home");
		if (b.contains("side")) alignment = Alignment.valueOf(b.getString("side"));
		defenseSkill = b.getInt("defense");
	}

	/** SPD's own hero art, of another class than yours. */
	public static class Sprite extends MobSprite {
		public Sprite(){
			super();
			texture(look().spritesheet());
			TextureFilm film = new TextureFilm(HeroSprite.tiers(), 3, 12, 15);
			idle = new Animation(1, true);
			idle.frames(film, 0, 0, 0, 1, 0, 0, 1, 1);
			run = new Animation(20, true);
			run.frames(film, 2, 3, 4, 5, 6, 7);
			attack = new Animation(15, false);
			attack.frames(film, 13, 14, 15, 0);
			die = new Animation(20, false);
			die.frames(film, 8, 9, 10, 11, 12, 11);
			play(idle);
		}
	}
}
