package com.shatteredpixel.shatteredpixeldungeon.fork.oaths;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Oaths and perks. An oath altar at the start of each region offers 3 oaths; keep the one
 * you take until that region's boss dies and you pick 1 of 3 perks. Breaking an oath only
 * loses the reward. At most 5 perks per run, one per region.
 * State lives in ForkQuests so it saves with the run.
 */
public class Oaths {

	public enum Oath {
		FAST,         //no eating in the region
		NO_HEALING,   //no healing potions
		SILENCE,      //no reading scrolls
		NO_WANDS,     //no zapping wands
		ELEMENTAL,    //hit enemies' elemental weakness 15 times
		UNTOUCHABLE,  //take less than half your max health in damage during the boss fight
		PENANCE       //wear something cursed all the way
	}

	public enum Perk {
		TOUGH_SKIN,   //20% less damage from fire, gas, cold and lightning
		HUNTER_EYE,   //kills count double for the bestiary
		SCAVENGER,    //relics drop twice as often
		SECOND_WIND,  //once per floor, a shield when you drop under 25% health
		SHADOW,       //+2 stealth when you are not lit
		PATIENCE,     //resting recharges artifacts a little
		STURDY,       //+15 max health
		LUCKY,        //+10% gold
		WILDFIRE,     //enemies that die burning set fire to the ones around them
		RIPOSTE,      //after dodging, your next blow hits harder
		SHOCKWAVE     //when your shield breaks, enemies around you are pushed away
	}

	public static final int ELEMENTAL_HITS = 15;
	public static final int MAX_PERKS = 5;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.QUESTS) && ForkSettings.on(ForkSettings.Feature.OATHS);
	}

	public static int region(){
		return Math.max(0, Math.min(4, (Dungeon.depth - 1) / 5));
	}

	//the oath taken in this region, or null
	public static Oath active(){
		int v = ForkQuests.get("oath_" + region());
		return v <= 0 ? null : Oath.values()[v - 1];
	}

	public static Oath of( int region ){
		int v = ForkQuests.get("oath_" + region);
		return v <= 0 ? null : Oath.values()[v - 1];
	}

	//the oath of a region as the journal tells it: how it is going
	public static String journalText( int region ){
		int v = ForkQuests.get("oath_" + region);
		if (v <= 0) return "";
		Oath o = Oath.values()[v - 1];
		String state;
		if (ForkQuests.get("oath_done_" + region) > 0) state = Messages.get(OathAltar.class, "state_done");
		else if (ForkQuests.get("oath_broken_" + region) > 0) state = Messages.get(OathAltar.class, "state_broken");
		else if (over(region)) state = Messages.get(OathAltar.class, "state_missed");
		else if (o == Oath.ELEMENTAL) state = Messages.get(OathAltar.class, "state_hits",
				ForkQuests.get("oath_hits_" + region), ELEMENTAL_HITS);
		else state = Messages.get(OathAltar.class, "state_kept");
		StringBuilder s = new StringBuilder(state);
		//what earlier oaths have already given you
		for (Perk p : Perk.values()) if (has(p)) s.append("\n\n_").append(name(p)).append(":_ ").append(desc(p));
		return s.toString();
	}

	//nothing more can happen to this region's oath: rewarded, broken, or its boss is behind you
	public static boolean over( int region ){
		return ForkQuests.get("oath_done_" + region) > 0 || ForkQuests.get("oath_broken_" + region) > 0
				|| (Statistics.deepestFloor - 1) / 5 > region;
	}

	public static boolean broken(){
		return ForkQuests.get("oath_broken_" + region()) > 0;
	}

	public static void take( Oath oath ){
		if (oath == Oath.PENANCE && !startPenance()){
			GLog.w(Messages.get(Oaths.class, "penance_nothing"));
			return;
		}
		ForkQuests.set("oath_" + region(), oath.ordinal() + 1);
		ForkQuests.log("oath" + region(), Dungeon.depth);
		GLog.p(Messages.get(Oaths.class, "taken", name(oath)));
	}

	public static String name( Oath o ){
		return Messages.get(Oaths.class, "oath_" + o.name().toLowerCase());
	}

	public static String desc( Oath o ){
		return Messages.get(Oaths.class, "oath_" + o.name().toLowerCase() + "_desc", ELEMENTAL_HITS);
	}

	public static String name( Perk p ){
		return Messages.get(Oaths.class, "perk_" + p.name().toLowerCase());
	}

	public static String desc( Perk p ){
		return Messages.get(Oaths.class, "perk_" + p.name().toLowerCase() + "_desc");
	}

	//three oaths for this region's altar, the same every time you look
	public static Oath[] offered(){
		Random.pushGenerator(Dungeon.seed + 101L*region());
		ArrayList<Oath> list = new ArrayList<>(java.util.Arrays.asList(Oath.values()));
		Random.shuffle(list);
		Random.popGenerator();
		//without weaknesses in the game there is no way to keep this one
		if (!ForkSettings.on(ForkSettings.Feature.ELEMENT_WEAKNESS)) list.remove(Oath.ELEMENTAL);
		return new Oath[]{ list.get(0), list.get(1), list.get(2) };
	}

	private static void breakIf( Oath o ){
		if (!on() || active() != o || broken()) return;
		ForkQuests.set("oath_broken_" + region(), 1);
		GLog.n(Messages.get(Oaths.class, "broken", name(o)));
	}

	public static void ate(){ breakIf(Oath.FAST); }
	public static void drankHealing(){ breakIf(Oath.NO_HEALING); }
	public static void readScroll(){ breakIf(Oath.SILENCE); }
	public static void zappedWand(){ breakIf(Oath.NO_WANDS); }

	public static void weakHit(){
		if (on() && active() == Oath.ELEMENTAL) ForkQuests.add("oath_hits_" + region(), 1);
	}

	public static void heroDamaged( int dmg ){
		if (on() && active() == Oath.UNTOUCHABLE
				&& Dungeon.branch == 0 && Dungeon.bossLevel()){ //not in the echo of an old boss
			ForkQuests.add("oath_bossdmg_" + region(), dmg);
		}
	}

	public static boolean isRegionBoss( Mob mob ){
		return mob instanceof Goo || mob instanceof Tengu || mob instanceof DM300
				|| mob instanceof DwarfKing || mob instanceof YogDzewa;
	}

	//region boss died: if the oath held, pick a perk
	public static void bossKilled( Mob mob ){
		if (!on() || !isRegionBoss(mob) || Dungeon.branch != 0) return;
		Oath o = active();
		if (o == null || broken() || ForkQuests.get("oath_done_" + region()) > 0) return;
		if (o == Oath.ELEMENTAL && ForkQuests.get("oath_hits_" + region()) < ELEMENTAL_HITS){
			GLog.w(Messages.get(Oaths.class, "not_met", name(o)));
			return;
		}
		if (o == Oath.UNTOUCHABLE && ForkQuests.get("oath_bossdmg_" + region())*2 >= Dungeon.hero.HT){
			GLog.w(Messages.get(Oaths.class, "not_met", name(o)));
			return;
		}
		if (o == Oath.PENANCE) endPenance();
		ForkQuests.set("oath_done_" + region(), 1);
		ForkQuests.finish("oath" + region());
		ForkQuests.add(PERKS_OWED, 1);
		offerOwed();
	}

	//perks earned but not picked yet: kept with the run, in case the game closes with the window open
	private static final String PERKS_OWED = "perks_owed";
	private static boolean offering = false;

	//Dungeon.switchLevel (also when a saved game is loaded): no window is open any more
	public static void levelSwitched(){
		offering = false;
	}

	//every turn, and right after the boss dies
	public static void offerOwed(){
		if (offering || !on() || ForkQuests.get(PERKS_OWED) <= 0) return;
		if (perkCount() >= MAX_PERKS){
			ForkQuests.set(PERKS_OWED, 0);
			return;
		}
		offering = true;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				offerPerks();
			}
		});
	}

	public static int perkCount(){
		int n = 0;
		for (Perk p : Perk.values()) if (has(p)) n++;
		return n;
	}

	public static boolean has( Perk p ){
		return on() && ForkQuests.get("perk_" + p.name()) > 0;
	}

	public static void offerPerks(){
		if (perkCount() >= MAX_PERKS) return;
		ArrayList<Perk> left = new ArrayList<>();
		for (Perk p : Perk.values()) if (!has(p)) left.add(p);
		Random.shuffle(left);
		final Perk[] choice = left.subList(0, Math.min(3, left.size())).toArray(new Perk[0]);
		String[] opts = new String[choice.length];
		StringBuilder text = new StringBuilder(Messages.get(Oaths.class, "perk_prompt"));
		for (int i = 0; i < choice.length; i++){
			opts[i] = name(choice[i]);
			text.append("\n\n_").append(name(choice[i])).append(":_ ").append(desc(choice[i]));
		}
		GameScene.show(new WndOptions(Messages.get(Oaths.class, "perk_title"), text.toString(), opts){
			@Override
			protected void onSelect( int index ) {
				ForkQuests.add(PERKS_OWED, -1);
				offering = false;
				grant(choice[index]);
			}

			@Override
			public void onBackPressed() {
				//a perk must be chosen
			}
		});
	}

	public static void grant( Perk p ){
		ForkQuests.set("perk_" + p.name(), 1);
		if (p == Perk.STURDY){
			Dungeon.hero.HTBoost += 15;
			Dungeon.hero.updateHT(true);
		}
		GLog.p(Messages.get(Oaths.class, "perk_gained", name(p)));
	}

	//---- perk effects, called from ForkHooks ----

	public static int incomingDamage( Hero hero, int dmg, Object src ){
		if (has(Perk.TOUGH_SKIN) && src != null && !(src instanceof Char)){
			String n = src.getClass().getSimpleName();
			if (n.contains("Fire") || n.contains("Burning") || n.contains("Gas") || n.contains("Frost")
					|| n.contains("Freezing") || n.contains("Electricity") || n.contains("Lightning")
					|| n.contains("Corrosion") || n.contains("Poison") || n.contains("Lava") || n.contains("Steam")){
				dmg = Math.round(dmg * 0.8f);
			}
		}
		return dmg;
	}

	public static void afterDamage( Hero hero ){
		if (has(Perk.SECOND_WIND) && hero.isAlive() && hero.HP*4 < hero.HT){
			String key = "second_wind_" + Dungeon.depth + "_" + Dungeon.branch;
			if (ForkQuests.get(key) == 0){
				ForkQuests.set(key, 1);
				Buff.affect(hero, Barrier.class).setShield(Math.round(hero.HT * 0.3f));
				GLog.p(Messages.get(Oaths.class, "second_wind"));
			}
		}
	}

	//---- the oath of penance ----

	private static ArrayList<Item> worn(){
		ArrayList<Item> list = new ArrayList<>();
		Belongings b = Dungeon.hero.belongings;
		for (Item i : new Item[]{ b.weapon, b.armor, b.ring, b.misc }){
			if (i instanceof Weapon || i instanceof Armor || i instanceof Ring) list.add(i);
		}
		return list;
	}

	private static boolean wearsCurse(){
		for (Item i : worn()) if (i.cursed) return true;
		return false;
	}

	//something you wear is cursed, if nothing is yet. Your own enchantments are never replaced
	private static boolean startPenance(){
		if (wearsCurse()) return true;
		ArrayList<Item> worn = worn();
		if (worn.isEmpty()) return false;
		Item pick = null;
		for (Item i : worn){
			if (i instanceof Weapon && ((Weapon) i).enchantment == null || i instanceof Armor && ((Armor) i).glyph == null){
				pick = i;
				break;
			}
		}
		if (pick instanceof Weapon) ((Weapon) pick).enchant(Weapon.Enchantment.randomCurse());
		else if (pick instanceof Armor) ((Armor) pick).inscribe(Armor.Glyph.randomCurse());
		else pick = worn.get(worn.size() - 1);
		pick.cursed = pick.cursedKnown = true;
		Item.updateQuickslot();
		GLog.w(Messages.get(Oaths.class, "penance_cursed", pick.name()));
		return true;
	}

	private static void endPenance(){
		for (Item i : worn()) if (i.cursed) ScrollOfRemoveCurse.uncurse(Dungeon.hero, i);
		Item.updateQuickslot();
	}

	//every turn: taking the curse off breaks the oath
	public static void checkPenance( Hero hero ){
		if (on() && active() == Oath.PENANCE && !broken() && ForkQuests.get("oath_done_" + region()) == 0
				&& !wearsCurse()) breakIf(Oath.PENANCE);
	}

	//---- perks that set things off ----

	public static class Riposte extends FlavourBuff {
		{ type = buffType.POSITIVE; }

		@Override
		public int icon() {
			return BuffIndicator.WEAPON;
		}

		@Override
		public void tintIcon( Image icon ) {
			icon.hardlight(1f, 0.6f, 0.2f);
		}
	}

	public static final float RIPOSTE_TURNS = 4f;

	//Mob.die
	public static void mobKilled( Mob mob ){
		if (!has(Perk.WILDFIRE) || mob.alignment != Char.Alignment.ENEMY || mob.buff(Burning.class) == null) return;
		//only enemies catch fire: neither the floor nor your side does
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m != mob && m.isAlive() && m.alignment == Char.Alignment.ENEMY && Dungeon.level.adjacent(m.pos, mob.pos)
					&& !Dungeon.level.water[m.pos] && !m.isImmune(Burning.class)){
				Buff.affect(m, Burning.class).reignite(m, 4f);
			}
		}
	}

	//Hero.defenseVerb: an attack just missed
	public static void dodged( Hero hero ){
		if (has(Perk.RIPOSTE)) Buff.prolong(hero, Riposte.class, RIPOSTE_TURNS);
	}

	public static int riposte( Hero hero, int damage ){
		Riposte r = hero.buff(Riposte.class);
		if (r == null) return damage;
		r.detach();
		return Math.round(damage * 1.35f);
	}

	private static int shieldBefore = 0;

	public static void beforeHit( Hero hero ){
		shieldBefore = has(Perk.SHOCKWAVE) ? hero.shielding() : 0;
	}

	public static void shieldHit( Hero hero ){
		if (shieldBefore <= 0 || hero.shielding() > 0 || !hero.isAlive() || !has(Perk.SHOCKWAVE)) return;
		shieldBefore = 0;
		boolean any = false;
		for (int n : PathFinder.NEIGHBOURS8){
			Char ch = Actor.findChar(hero.pos + n);
			if (ch == null || ch.alignment != Char.Alignment.ENEMY || Char.hasProp(ch, Char.Property.IMMOVABLE)) continue;
			Ballistica push = new Ballistica(ch.pos, ch.pos + n, Ballistica.MAGIC_BOLT);
			WandOfBlastWave.throwChar(ch, push, 2, true, false, hero);
			any = true;
		}
		if (any){
			WandOfBlastWave.BlastWave.blast(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.6f);
		}
	}

	public static boolean offering(){
		return offering || on() && ForkQuests.get(PERKS_OWED) > 0;
	}

	public static float relicMulti(){
		return has(Perk.SCAVENGER) ? 2f : 1f;
	}

	public static int goldMulti( int gold ){
		return has(Perk.LUCKY) ? Math.round(gold * 1.1f) : gold;
	}

	public static float stealth( boolean lit ){
		return has(Perk.SHADOW) && !lit ? 2f : 0f;
	}

	public static void rested( Hero hero ){
		if (has(Perk.PATIENCE)){
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge.chargeArtifacts(hero, 0.5f);
		}
	}

	public static int bestiaryBonus(){
		return has(Perk.HUNTER_EYE) ? 1 : 0;
	}
}
