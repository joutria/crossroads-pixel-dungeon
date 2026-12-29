package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.ClassArtifact;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.UniqueGrowth;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.DarkestArtifact;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.GoldPlatedStatue;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.HeartOfSatan;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.artifacts.darkest.ManifoldShield;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.staffs.SummonStaff;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.wands.WandOfConjuration;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Masteries;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EtherealChains;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SandalsOfNature;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;

/**
 * Items that level up with the hero: how far along they are and what makes them grow.
 * Shown under the title in the item window (ItemPanel) and as a thin bar on the item's slot (ItemSlot).
 * A new item that levels up needs its threshold in {@link #artifact} and a "how_[class name]" text;
 * anything extending ClassArtifact or DarkestArtifact already works.
 */
public class ItemGrowth {

	public final String level;    //"Level +3 (up to +10)"
	public final String progress; //"45/200 experience"
	public final float fill;      //0 to 1
	public final String how;      //what makes it grow
	public final boolean onSlot;  //whether the slot shows the bar too

	private ItemGrowth( String level, String progress, float fill, String how, boolean onSlot ){
		this.level = level;
		this.progress = progress;
		this.fill = Math.max(0, Math.min(1, fill));
		this.how = how;
		this.onSlot = onSlot;
	}

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.ITEM_GROWTH);
	}

	//null for items that don't grow, or when the level isn't known yet
	public static ItemGrowth of( Item item ){
		if (item == null || Dungeon.hero == null || !on()) return null;
		if (item instanceof Artifact)          return artifact((Artifact) item);
		if (item instanceof SpiritBow)         return bow((SpiritBow) item);
		if (item instanceof SummonStaff
				|| item instanceof WandOfConjuration) return withHero(item);
		if (UniqueGrowth.grows(item))          return unique(item);
		if (item instanceof Weapon)            return mastery(item);
		return null;
	}

	//the bar on the slot, -1 for none. Cheaper than of(): slots refresh often
	public static float slotFill( Item item ){
		if (!(item instanceof Artifact || item instanceof SpiritBow || UniqueGrowth.grows(item))) return -1;
		ItemGrowth g = of(item);
		return g == null || !g.onSlot ? -1 : g.fill;
	}

	private static ItemGrowth artifact( Artifact a ){
		int cap = a.levelCap(), lvl = a.level();
		if (cap <= 0 || !a.isIdentified()) return null;
		if (lvl >= cap) return new ItemGrowth(txt("max", a.visiblyUpgraded()), "", 1, null, false);
		if (a.exp() < 0) return null; //a copy made by the Trinity ability, it can't grow

		String level = txt("level", a.visiblyUpgraded(), Math.round(10f * (lvl + 1) / cap));
		int have = a.exp(), need = 0;
		String unit = "xp";
		if (a instanceof CloakOfShadows || a instanceof HolyTome) need = 50 * (lvl + 1);
		else if (a instanceof CapeOfThorns)         need = 5 * (lvl + 1);
		else if (a instanceof EtherealChains)       need = 101 + 100 * lvl;
		else if (a instanceof TalismanOfForesight)  need = 50 + 50 * lvl;
		else if (a instanceof MasterThievesArmband) need = 10 + Math.round(3.33f * lvl);
		else if (a instanceof SkeletonKey)          need = 5 + lvl;
		else if (a instanceof HornOfPlenty){        have = ((HornOfPlenty) a).storedFood(); need = (int) Hunger.HUNGRY; unit = "food"; }
		else if (a instanceof SandalsOfNature){     have = ((SandalsOfNature) a).seeds.size(); need = 3 + 2 * lvl; unit = "seeds"; }
		else if (a instanceof AlchemistsToolkit){   have = Dungeon.energy; need = 6; unit = "energy"; }
		else if (a instanceof GoldPlatedStatue){    have = Dungeon.gold; need = ((GoldPlatedStatue) a).investCost(); unit = "gold"; }
		else if (a instanceof HeartOfSatan)         need = 0; //only by pricking
		else if (a instanceof ManifoldShield){      need = 2 + lvl; unit = "blocks"; }
		else if (a instanceof ClassArtifact){       need = ((ClassArtifact) a).expNeeded(); unit = "charges"; }
		else if (a instanceof DarkestArtifact){     need = ((DarkestArtifact) a).expNeeded(); unit = "uses"; }

		String how = how(a);
		//the rest grow in one go (a petal, a sandbag, a prick...), so the bar shows levels instead
		if (need <= 0) return new ItemGrowth(level, "", lvl / (float) cap, how, false);
		have = Math.max(0, Math.min(have, need));
		//resources the hero spends on it are not the item's own progress
		boolean own = !unit.equals("energy") && !unit.equals("gold");
		return new ItemGrowth(level, txt("unit_" + unit, have, need), have / (float) need, how, own);
	}

	private static String how( Item item ){
		for (Class<?> c = item.getClass(); c != null && c != Item.class; c = c.getSuperclass()){
			String s = txt("how_" + c.getSimpleName().toLowerCase(java.util.Locale.ENGLISH));
			if (!s.equals(Messages.NO_TEXT_FOUND)) return s;
		}
		return null;
	}

	private static ItemGrowth bow( SpiritBow bow ){
		int lvl = Dungeon.hero.lvl;
		if (lvl >= Hero.MAX_LEVEL) return new ItemGrowth(txt("max", bow.level()), "", 1, null, false);
		return new ItemGrowth(txt("level_now", bow.level()), txt("unit_hero", lvl % 5, 5), (lvl % 5) / 5f, how(bow), true);
	}

	//no level of their own, but every level of the hero makes them stronger
	private static ItemGrowth withHero( Item item ){
		Hero hero = Dungeon.hero;
		return new ItemGrowth(txt("with_hero", hero.lvl), txt("unit_xp", hero.exp, hero.maxExp()),
				hero.exp / (float) hero.maxExp(), how(item), false);
	}

	//each unique weapon or armor has its own count; a weapon's family's mastery goes in the small line
	private static ItemGrowth unique( Item item ){
		int rank = UniqueGrowth.rank(item), top = UniqueGrowth.MILESTONES.length;
		String how = rank < top ? txt(item instanceof Weapon ? "how_unique" : "how_unique_armor") : null;
		ItemGrowth m = item instanceof Weapon ? mastery(item) : null;
		if (m != null){
			String line = m.progress.isEmpty() ? m.level : m.level + " (" + m.progress + ")";
			how = how == null ? line : how + "\n" + line;
		}
		String title = txt("own_level", rank, top);
		if (rank >= top) return new ItemGrowth(title, "", 1, how, false);
		int need = UniqueGrowth.MILESTONES[rank], kills = UniqueGrowth.kills(item);
		return new ItemGrowth(title, txt("unit_kills", kills, need), kills / (float) need, how, true);
	}

	private static ItemGrowth mastery( Item weapon ){
		if (!Masteries.on()) return null;
		Masteries.Family f = Masteries.family(weapon);
		if (f == null) return null;
		int rank = Masteries.rank(f), kills = Masteries.count(f);
		String title = txt("mastery", Masteries.name(f), rank, Masteries.MILESTONES.length);
		if (rank >= Masteries.MILESTONES.length) return new ItemGrowth(title, "", 1, null, false);
		int need = Masteries.MILESTONES[rank];
		return new ItemGrowth(title, txt("unit_kills", kills, need), kills / (float) need,
				txt("mastery_next", Masteries.bonus(f, rank + 1)), false);
	}

	private static String txt( String key, Object... args ){
		return Messages.get(ItemGrowth.class, key, args);
	}

	//------- telling the player -------

	private static Item leveled = null;

	//Artifact.upgrade: several levels at once give one message
	public static void leveledUp( Item item ){
		Hero hero = Dungeon.hero;
		if (hero == null || hero.sprite == null || hero.sprite.parent == null || !on()
				|| !hero.belongings.contains(item)) return;
		boolean waiting = leveled != null;
		leveled = item;
		if (waiting) return;
		Game.runOnRenderThread(() -> {
			Item i = leveled;
			leveled = null;
			if (i != null) announce(i, i.visiblyUpgraded());
		});
	}

	//Hero.earnExp
	public static void heroLeveled( Hero hero ){
		if (!on() || hero.lvl % 5 != 0) return;
		SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
		if (bow != null) announce(bow, bow.level());
	}

	private static void announce( Item item, int level ){
		Hero hero = Dungeon.hero;
		if (hero == null || hero.sprite == null) return;
		hero.sprite.showStatus(CharSprite.POSITIVE, txt("up", Messages.titleCase(item.name()), level));
	}
}
