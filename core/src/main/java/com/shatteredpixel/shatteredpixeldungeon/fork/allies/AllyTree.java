package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.classes.BoneMinion;
import com.shatteredpixel.shatteredpixeldungeon.fork.fate.Pet;
import com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllySkills.Skill;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Ally skill trees. Every ally has three branches (Ferocity, Guard, Instinct); creatures with a
 * species of their own (each pet shape, the necromancer's skeletons) get a fourth one first.
 * Each branch has three tiers: the root is an active skill known from the start, tiers 2 and 3
 * need ally level {@link #TIER_LEVEL} and a skill point (one every two levels: 4 at level 9).
 * Points can't cover every node, so each ally ends up with its own build.
 *
 * Actives are used by the ally on its own when they make sense ({@link #auto}), or by you from
 * the tree window. Passives work all the time through the hooks below.
 *
 * To give a new creature its own branch: {@code species(key, active, perk2, perk3)} in the
 * static block, and make {@link #speciesKey} return that key for it.
 *
 * Points spent on a species branch only count while the ally has that shape: another shape gets them
 * back to spend, and the old nodes wait for it to return ({@link #reshaped}).
 *
 * Saves: learned nodes are "branch:tier" strings in AllyData; allies from older saves keep
 * their roots (what they had) and get their points to spend.
 */
public class AllyTree {

	public static final int[] TIER_LEVEL = {1, 3, 6};

	public enum Perk {
		FEROCITY     (11),  //+15% damage
		THICK_HIDE   (9),   //-15% damage taken
		HARD_SHELL   (131), //-20% damage taken
		RENDING      (14),  //hits can make enemies bleed
		PLAGUE       (101), //hits can poison
		CRIPPLING    (152), //hits can cripple
		VENOM_FANG   (141), //hits often poison, hard
		BURNING_HIDE (50),  //melee attackers can catch fire
		SPIKES       (23),  //melee attackers get hurt
		LIFESTEAL    (47),  //heals a part of the damage dealt
		FRENZY       (12),  //+30% damage under half health
		LAST_STAND   (85),  //a shield when badly hurt, now and then
		FORAGER      (96);  //heals faster away from fights, from level 1

		public final int icon;

		Perk( int icon ){
			this.icon = icon;
		}

		public String title(){
			return Messages.get(AllyTree.class, "perk_" + name().toLowerCase());
		}

		public String desc(){
			return Messages.get(AllyTree.class, "perk_" + name().toLowerCase() + "_desc");
		}
	}

	/** One node: an active skill or a passive perk. */
	public static class Node {
		public final Skill skill;
		public final Perk perk;

		Node( Skill skill ){ this.skill = skill; this.perk = null; }
		Node( Perk perk ){ this.skill = null; this.perk = perk; }

		public boolean active(){ return skill != null; }
		public int icon(){ return skill != null ? skillIcon(skill) : perk.icon; }
		public String title(){ return skill != null ? skill.title() : perk.title(); }
		public String desc(){ return skill != null ? skill.desc() : perk.desc(); }
	}

	public static class Branch {
		public final String key;
		public final Node[] nodes;

		Branch( String key, Node... nodes ){
			this.key = key;
			this.nodes = nodes;
		}

		public String title(){
			return Messages.get(AllyTree.class, "branch_" + key);
		}
	}

	private static final Branch FEROCITY_B = new Branch("ferocity",
			new Node(Skill.CHARGE), new Node(Perk.FEROCITY), new Node(Perk.RENDING));
	private static final Branch GUARD_B = new Branch("guard",
			new Node(Skill.TAUNT), new Node(Perk.THICK_HIDE), new Node(Perk.LAST_STAND));
	private static final Branch INSTINCT_B = new Branch("instinct",
			new Node(Skill.SECOND_WIND), new Node(Perk.FORAGER), new Node(Perk.LIFESTEAL));

	private static final HashMap<String, Branch> SPECIES = new HashMap<>();
	//built once per species and reused: this is read on every hit and every turn
	private static final HashMap<String, ArrayList<Branch>> TREES = new HashMap<>();

	public static void species( String key, Skill root, Perk tier2, Perk tier3 ){
		SPECIES.put(key, new Branch(key, new Node(root), new Node(tier2), new Node(tier3)));
		TREES.remove(key);
	}

	static {
		species("rat",        Skill.BITE,        Perk.PLAGUE,       Perk.FRENZY);
		species("crab",       Skill.SHELL,       Perk.HARD_SHELL,   Perk.SPIKES);
		species("bat",        Skill.SWOOP,       Perk.LIFESTEAL,    Perk.FRENZY);
		species("salamander", Skill.FIRE_BREATH, Perk.BURNING_HIDE, Perk.FEROCITY);
		species("spider",     Skill.WEB,         Perk.CRIPPLING,    Perk.VENOM_FANG);
		species("snake",      Skill.VENOM,       Perk.VENOM_FANG,   Perk.CRIPPLING);
		species("dragon_fire",   Skill.FIRE_BREATH, Perk.BURNING_HIDE, Perk.FEROCITY);
		species("dragon_water",  Skill.SHELL,       Perk.THICK_HIDE,   Perk.LIFESTEAL);
		species("dragon_poison", Skill.VENOM,       Perk.VENOM_FANG,   Perk.PLAGUE);
		species("dragon_ice",    Skill.WEB,         Perk.CRIPPLING,    Perk.HARD_SHELL);
		species("dragon_shadow", Skill.SWOOP,       Perk.LIFESTEAL,    Perk.FRENZY);
		species("dragon_five",   Skill.FIRE_BREATH, Perk.HARD_SHELL,   Perk.FRENZY);
		species("bones",      Skill.BONE_BURST,  Perk.HARD_SHELL,   Perk.RENDING);
	}

	//the species branch this creature gets, or null
	public static String speciesKey( Mob m ){
		if (m instanceof Pet) return ((Pet) m).form().name().toLowerCase();
		if (m instanceof BoneMinion) return "bones";
		if (m instanceof Dragon) return "dragon_" + ((Dragon) m).kind().key();
		return null;
	}

	public static ArrayList<Branch> treeOf( Mob m ){
		String k = speciesKey(m);
		if (k == null || !SPECIES.containsKey(k)) k = "";
		ArrayList<Branch> t = TREES.get(k);
		if (t == null){
			t = new ArrayList<>(4);
			if (!k.isEmpty()) t.add(SPECIES.get(k));
			t.add(FEROCITY_B);
			t.add(GUARD_B);
			t.add(INSTINCT_B);
			TREES.put(k, t);
		}
		return t;
	}

	// ---- learning ----

	private static String id( Branch b, int tier ){
		return b.key + ":" + tier;
	}

	public static boolean knows( Mob m, Branch b, int tier ){
		if (tier == 0) return true;
		AllyProgress.AllyData d = m.buff(AllyProgress.AllyData.class);
		return d != null && d.learned.contains(id(b, tier));
	}

	public static int pointsTotal( int lvl ){
		return AllyProgress.on() ? (lvl - 1) / 2 : 0;
	}

	public static int pointsLeft( Mob m ){
		AllyProgress.AllyData d = AllyProgress.data(m);
		return Math.max(0, pointsTotal(d.lvl) - spent(m, d));
	}

	//points in the branches of the shape it has now
	private static int spent( Mob m, AllyProgress.AllyData d ){
		int n = 0;
		for (Branch b : treeOf(m)){
			for (int t = 1; t < b.nodes.length; t++) if (d.learned.contains(id(b, t))) n++;
		}
		return n;
	}

	//Pet.setForm: back in a shape whose points went elsewhere meanwhile, it forgets the top of that branch
	public static void reshaped( Mob m ){
		AllyProgress.AllyData d = m.buff(AllyProgress.AllyData.class);
		String k = speciesKey(m);
		if (d == null || k == null || !SPECIES.containsKey(k)) return;
		Branch b = SPECIES.get(k);
		for (int t = b.nodes.length - 1; t > 0 && spent(m, d) > pointsTotal(d.lvl); t--) d.learned.remove(id(b, t));
	}

	public static boolean canLearn( Mob m, Branch b, int tier ){
		if (tier == 0 || knows(m, b, tier) || !knows(m, b, tier - 1)) return false;
		return AllyProgress.data(m).lvl >= TIER_LEVEL[tier] && pointsLeft(m) > 0;
	}

	public static void learn( Mob m, Branch b, int tier ){
		if (canLearn(m, b, tier)) AllyProgress.data(m).learned.add(id(b, tier));
	}

	//every active skill the ally knows, species first
	public static ArrayList<Skill> actives( Mob m ){
		ArrayList<Skill> out = new ArrayList<>();
		for (Branch b : treeOf(m)){
			for (int t = 0; t < b.nodes.length; t++){
				if (b.nodes[t].active() && knows(m, b, t)) out.add(b.nodes[t].skill);
			}
		}
		return out;
	}

	//how many times the ally has this perk (two branches can give the same one)
	public static int perk( Char ch, Perk p ){
		if (!(ch instanceof Mob) || ch.alignment != Char.Alignment.ALLY) return 0;
		AllyProgress.AllyData d = ch.buff(AllyProgress.AllyData.class);
		if (d == null || d.learned.isEmpty()) return 0;
		int n = 0;
		for (Branch b : treeOf((Mob) ch)){
			for (int t = 1; t < b.nodes.length; t++){
				if (b.nodes[t].perk == p && d.learned.contains(id(b, t))) n++;
			}
		}
		return n;
	}

	// ---- passive hooks (through AllyProgress and Char.attack) ----

	public static float damageMulti( Char ch ){
		float m = 1f + 0.15f * perk(ch, Perk.FEROCITY);
		if (ch.HP < ch.HT / 2) m += 0.3f * perk(ch, Perk.FRENZY);
		return m;
	}

	public static int incomingDamage( Char ch, int dmg, Object src ){
		float f = 1f - 0.15f * perk(ch, Perk.THICK_HIDE) - 0.2f * perk(ch, Perk.HARD_SHELL);
		dmg = Math.round(dmg * Math.max(0.5f, f));

		if (src instanceof Char && ((Char) src).isAlive() && Dungeon.level.adjacent(ch.pos, ((Char) src).pos)){
			Char a = (Char) src;
			if (perk(ch, Perk.SPIKES) > 0) a.damage(Random.NormalIntRange(1, 3 + ch.HT / 15), ch);
			if (perk(ch, Perk.BURNING_HIDE) > 0 && Random.Int(3) == 0 && !Dungeon.level.water[a.pos])
				Buff.affect(a, Burning.class).reignite(a);
		}

		if (perk(ch, Perk.LAST_STAND) > 0 && ch.HP - dmg < ch.HT * 0.3f && ch.HP - dmg > 0){
			AllyProgress.AllyData d = ch.buff(AllyProgress.AllyData.class);
			if (d != null && d.cooldowns[AllyProgress.LAST_STAND_CD] <= 0){
				d.cooldowns[AllyProgress.LAST_STAND_CD] = 100;
				Buff.affect(ch, Barrier.class).setShield(Math.max(4, ch.HT * 3 / 10));
				if (ch.sprite != null && ch.sprite.visible) ch.sprite.showStatus(CharSprite.POSITIVE, Perk.LAST_STAND.title());
			}
		}
		return dmg;
	}

	//Char.attack, after attackProc: on-hit perks
	public static int onHit( Char att, Char enemy, int dmg ){
		if (att.alignment != Char.Alignment.ALLY || !(att instanceof Mob) || dmg <= 0 || !enemy.isAlive()) return dmg;
		if (perk(att, Perk.RENDING) > 0 && Random.Int(4) == 0) Buff.affect(enemy, Bleeding.class).set(Math.max(2, dmg / 2));
		if (perk(att, Perk.PLAGUE) > 0 && Random.Int(4) == 0) Buff.affect(enemy, Poison.class).set(3);
		if (perk(att, Perk.VENOM_FANG) > 0 && Random.Int(3) == 0) Buff.affect(enemy, Poison.class).set(3 + att.HT / 8);
		if (perk(att, Perk.CRIPPLING) > 0 && Random.Int(4) == 0) Buff.affect(enemy, Cripple.class, 3f);
		int steal = perk(att, Perk.LIFESTEAL);
		if (steal > 0 && att.HP < att.HT){
			int heal = Math.min(att.HT - att.HP, Math.max(1, dmg * steal / 5));
			att.HP += heal;
		}
		return dmg;
	}

	// ---- using actives on their own ----

	//AllyData.act, once per turn: uses one ready skill if the moment is right
	public static void auto( Mob m, AllyProgress.AllyData d ){
		if (!d.autoSkills || !AllyOrders.commandable(m) || !m.isAlive() || m.paralysed > 0 || Dungeon.hero == null || !Dungeon.level.mobs.contains(m)) return;
		if (m.buff(Captive.Shackles.class) != null) return;
		AllyOrders.OrderBuff ob = m.buff(AllyOrders.OrderBuff.class);
		boolean passive = ob != null && ob.stance == AllyOrders.Stance.PASSIVE;
		Char e = m.forkEnemy();
		boolean fighting = m.state == m.HUNTING && e != null && e.isAlive() && e.alignment == Char.Alignment.ENEMY
				&& Dungeon.level.heroFOV[e.pos] && Actor.chars().contains(e);

		for (Skill s : actives(m)){
			if (AllySkills.cooldown(m, s) > 0) continue;
			int cell = -2;
			switch (s){
				case SECOND_WIND:
					if (m.HP < m.HT * 0.4f) cell = -1;
					break;
				case SHELL:
					if (m.HP < m.HT * 0.5f && enemiesNear(m.pos, 1) > 0) cell = -1;
					break;
				case TAUNT:
					if (!passive && Dungeon.hero.HP < Dungeon.hero.HT / 2 && m.HP > m.HT / 2
							&& enemiesNear(Dungeon.hero.pos, 2) > 0) cell = -1;
					break;
				case BONE_BURST:
					if (!passive && m.HP < m.HT / 4 && enemiesNear(m.pos, 1) >= 2) cell = -1;
					break;
				case CHARGE: case SWOOP:
					if (!passive && fighting && Dungeon.level.distance(m.pos, e.pos) >= 2
							&& Dungeon.level.distance(m.pos, e.pos) <= 5) cell = e.pos;
					break;
				case BITE: case VENOM:
					if (!passive && fighting && Dungeon.level.adjacent(m.pos, e.pos)) cell = e.pos;
					break;
				case FIRE_BREATH:
					if (!passive && fighting && Dungeon.level.distance(m.pos, e.pos) <= 4
							&& Dungeon.level.distance(Dungeon.hero.pos, e.pos) >= 3) cell = e.pos;
					break;
				case WEB:
					if (!passive && fighting && Dungeon.level.distance(m.pos, e.pos) <= 5
							&& Dungeon.level.distance(Dungeon.hero.pos, e.pos) >= 2) cell = e.pos;
					break;
			}
			if (cell == -2) continue;
			AllySkills.quiet = true;
			boolean used;
			try {
				used = AllySkills.perform(m, s, cell);
			} finally {
				AllySkills.quiet = false;
			}
			if (used){
				AllySkills.done(m, s);
				return;
			}
		}
	}

	private static int enemiesNear( int pos, int dist ){
		int n = 0;
		for (Mob e : Dungeon.level.mobs){
			if (e.alignment == Char.Alignment.ENEMY && e.isAlive() && Dungeon.level.distance(e.pos, pos) <= dist) n++;
		}
		return n;
	}

	public static int skillIcon( Skill s ){
		switch (s){
			case TAUNT:       return 2;
			case CHARGE:      return 145;
			case SECOND_WIND: return 24;
			case BITE:        return 66;
			case SHELL:       return 111;
			case SWOOP:       return 83;
			case FIRE_BREATH: return 53;
			case WEB:         return 120;
			case VENOM:       return 162;
			case BONE_BURST:  return 18;
		}
		return 0;
	}
}
