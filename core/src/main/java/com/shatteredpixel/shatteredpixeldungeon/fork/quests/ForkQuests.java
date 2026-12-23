package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.Chronicler;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoShard;
import com.shatteredpixel.shatteredpixeldungeon.fork.oaths.Oaths;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingGridPane;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournalItem;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.LinkedHashMap;

/**
 * Run-wide state for the fork's quests: which NPCs show up this run and on which floors,
 * the progress of each quest, and the list shown in the journal.
 * Saved inside SPD's own "quests" bundle through one hook in Dungeon.
 */
public class ForkQuests {

	//the NPCs that can be picked at random; Sister Ash and the Chronicler always come
	//To add one: a line here (new ones go last, saves store them by position), its floor in pickExtra,
	//its switch in ForkSettings and its texts. ForkWorld places it and the journal lists it by itself.
	public enum Npc {
		ASH          ( Feature.NPC_ASH,          "ash",          null, 6, false ),
		HUNTER       ( Feature.NPC_HUNTER,       "hunter",       null, 6, false ),
		PRISONER     ( Feature.NPC_PRISONER,     "prisoner",     null, 8, false ),
		ADVENTURER   ( Feature.NPC_ADVENTURER,   "adventurer",   null, 4, false ),
		ALCHEMIST    ( Feature.NPC_ALCHEMIST,    "alchemist",    WanderingAlchemist.class, 5, true ),
		ECHO         ( Feature.NPC_FALLEN_ECHO,  "echo",         null, 0, false ),
		CHRONICLER   ( Feature.NPC_CHRONICLER,   "chronicler",   Chronicler.class, 5, false ),
		GAMBLER      ( Feature.NPC_GAMBLER,      "gambler",      Gambler.class, 5, true ),
		CARTOGRAPHER ( Feature.NPC_CARTOGRAPHER, "cartographer", Cartographer.class, 3, true ),
		TAMER        ( Feature.NPC_TAMER,        "tamer",        Tamer.class, 4, true ),
		BARD         ( Feature.NPC_BARD,         "bard",         Bard.class, 4, true ),
		RELIC_TRADER ( Feature.NPC_RELIC_TRADER, "relic_trader", RelicTrader.class, 5, true ),
		TWINS        ( Feature.TWIN_ALTARS,      "twins",        com.shatteredpixel.shatteredpixeldungeon.fork.living.TwinAltar.class, 4, false ),
		FORGE        ( Feature.TRINKET_FORGE,    "forge",        com.shatteredpixel.shatteredpixeldungeon.fork.living.TrinketForge.class, 4, true );

		public final Feature feature;
		//name of their quest in the journal, and of their floor ("floor_<id>")
		public final String id;
		//who to place on their floor; null if ForkWorld places them in a way of their own
		public final Class<? extends QuestNPC> cls;
		//how far from the stairs
		public final int distance;
		//sells or trades: nothing to complete, so never listed as an open quest
		public final boolean trader;

		Npc( Feature feature, String id, Class<? extends QuestNPC> cls, int distance, boolean trader ){
			this.feature = feature;
			this.id = id;
			this.cls = cls;
			this.distance = distance;
			this.trader = trader;
		}
	}

	//quest progress, by quest id: 0 = not started, then each quest counts its own steps
	private static final LinkedHashMap<String, Integer> progress = new LinkedHashMap<>();
	//floors already used for an NPC this run, so two NPCs never fight over a floor
	private static boolean picked;
	private static boolean[] present = new boolean[Npc.values().length];

	public static int ashFreeBlessings;
	//where to go back to after leaving a fork branch (zone or echo)
	public static int returnDepth = -1, returnBranch = 0, returnPos = -1;

	public static void reset(){
		progress.clear();
		picked = false;
		present = new boolean[Npc.values().length];
		ashFreeBlessings = 0;
		returnDepth = -1;
		returnBranch = 0;
		returnPos = -1;
		com.shatteredpixel.shatteredpixeldungeon.fork.allies.PetFlight.reset();
		com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods.reset();
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.Uniques.reset();
		com.shatteredpixel.shatteredpixeldungeon.fork.fate.Heirloom.reset();
		PendingUse.used();
		com.shatteredpixel.shatteredpixeldungeon.fork.report.RunLog.reset();
	}

	//every run gets Sister Ash, the Chronicler and the Fallen Echo, plus 2-3 of the other four
	private static void pick(){
		if (picked) return;
		picked = true;
		Random.pushGenerator(Dungeon.seed + 7717);
		present[Npc.ASH.ordinal()] = true;
		present[Npc.CHRONICLER.ordinal()] = true;
		present[Npc.ECHO.ordinal()] = true;
		Npc[] pool = {Npc.HUNTER, Npc.PRISONER, Npc.ADVENTURER, Npc.ALCHEMIST};
		int count = 2 + Random.Int(2);
		java.util.ArrayList<Npc> list = new java.util.ArrayList<>(java.util.Arrays.asList(pool));
		Random.shuffle(list);
		for (int i = 0; i < count; i++) present[list.get(i).ordinal()] = true;
		//the floor of each NPC is picked once from the seed too
		set("floor_ash_1", Random.IntRange(6, 9));
		set("floor_ash_2", Random.IntRange(11, 14));
		set("floor_ash_3", Random.IntRange(16, 19));
		set("floor_hunter_1", Random.IntRange(3, 4));
		set("floor_hunter_2", Random.IntRange(7, 8));
		set("floor_hunter_3", Random.IntRange(12, 13));
		set("floor_hunter_4", Random.IntRange(17, 18));
		set("floor_hunter_5", Random.IntRange(22, 23));
		int p;
		do { p = Random.IntRange(3, 19); } while (p % 5 == 0);
		set("floor_prisoner", p);
		do { p = Random.IntRange(11, 19); } while (p % 5 == 0);
		set("floor_adventurer", p);
		do { p = Random.IntRange(7, 18); } while (p % 5 == 0);
		set("floor_alchemist", p);
		set("floor_chronicler", Random.IntRange(6, 8));
		set("floor_volcanic", Random.IntRange(11, 13));
		Random.popGenerator();
	}

	//NPCs and zones added later get their own pick, so runs saved before them still get them
	private static void pickExtra(){
		if (progress.containsKey("picked_extra")) return;
		progress.put("picked_extra", 1);
		Random.pushGenerator(Dungeon.seed + 9137);
		//the Gambler always comes when switched on (he is off by default); the others most runs
		present[Npc.GAMBLER.ordinal()] = true;
		present[Npc.CARTOGRAPHER.ordinal()] = Random.Float() < 0.7f;
		present[Npc.TAMER.ordinal()] = true;
		present[Npc.BARD.ordinal()] = Random.Float() < 0.7f;
		present[Npc.RELIC_TRADER.ordinal()] = Random.Float() < 0.7f;
		int p;
		do { p = Random.IntRange(3, 19); } while (p % 5 == 0);
		set("floor_gambler", p);
		do { p = Random.IntRange(2, 18); } while (p % 5 == 0);
		set("floor_cartographer", p);
		set("floor_tamer", Random.IntRange(2, 4));
		do { p = Random.IntRange(6, 23); } while (p % 5 == 0);
		set("floor_bard", p);
		do { p = Random.IntRange(8, 22); } while (p % 5 == 0);
		set("floor_relic_trader", p);
		//the zone entrances: one floor in each region
		set("floor_cisterns", Random.IntRange(2, 3));
		set("floor_quarantine", Random.IntRange(6, 8));
		set("floor_cold", Random.IntRange(16, 18));
		set("floor_veil", Random.IntRange(21, 23));
		Random.popGenerator();
	}

	//same again for the twin altars, for runs saved before them
	private static void pickLiving(){
		if (progress.containsKey("picked_living")) return;
		progress.put("picked_living", 1);
		Random.pushGenerator(Dungeon.seed + 11279);
		present[Npc.TWINS.ordinal()] = true;
		int p;
		//in a run already past the usual floors, a bit further down
		int from = Math.min(18, Math.max(6, Statistics.deepestFloor + 1));
		do { p = Random.IntRange(from, 19); } while (p % 5 == 0);
		set("floor_twins", p);
		Random.popGenerator();
	}

	//and for the trinket forge, on one of the last floors
	private static void pickForge(){
		if (progress.containsKey("picked_forge")) return;
		progress.put("picked_forge", 1);
		Random.pushGenerator(Dungeon.seed + 13499);
		present[Npc.FORGE.ordinal()] = true;
		int p;
		int from = Math.min(24, Math.max(16, Statistics.deepestFloor + 1));
		do { p = Random.IntRange(from, 24); } while (p % 5 == 0);
		set("floor_forge", p);
		Random.popGenerator();
	}

	public static boolean present( Npc npc ){
		if (!ForkSettings.on(Feature.QUESTS)) return false;
		pick();
		pickExtra();
		pickLiving();
		pickForge();
		return present[npc.ordinal()] && ForkSettings.on(feature(npc));
	}

	public static Feature feature( Npc npc ){
		return npc.feature;
	}

	public static int get( String key ){
		pick();
		pickExtra();
		pickLiving();
		pickForge();
		Integer v = progress.get(key);
		return v == null ? 0 : v;
	}

	//get() for when the run may not be ready yet: chooses no floors
	public static int noted( String key ){
		Integer v = progress.get(key);
		return v == null ? 0 : v;
	}

	public static void set( String key, int value ){
		progress.put(key, value);
	}

	public static void add( String key, int amount ){
		set(key, get(key) + amount);
	}

	//everything kept under names that start like this
	public static java.util.ArrayList<String> keys( String start ){
		java.util.ArrayList<String> found = new java.util.ArrayList<>();
		for (String k : progress.keySet()) if (k.startsWith(start)) found.add(k);
		return found;
	}

	private static final String NODE = "fork_quests";

	public static void store( Bundle quests ){
		Bundle b = new Bundle();
		String[] keys = progress.keySet().toArray(new String[0]);
		int[] vals = new int[keys.length];
		for (int i = 0; i < keys.length; i++) vals[i] = progress.get(keys[i]);
		b.put("keys", keys);
		b.put("vals", vals);
		b.put("picked", picked);
		b.put("present", present);
		b.put("ash_free", ashFreeBlessings);
		b.put("ret_depth", returnDepth);
		b.put("ret_branch", returnBranch);
		b.put("ret_pos", returnPos);
		quests.put(NODE, b);
		com.shatteredpixel.shatteredpixeldungeon.fork.allies.PetFlight.store(quests);
		PendingUse.store(quests);
		com.shatteredpixel.shatteredpixeldungeon.fork.report.RunLog.store(quests);
	}

	public static void restore( Bundle quests ){
		reset();
		com.shatteredpixel.shatteredpixeldungeon.fork.allies.PetFlight.restore(quests);
		PendingUse.restore(quests);
		com.shatteredpixel.shatteredpixeldungeon.fork.report.RunLog.restore(quests);
		if (quests == null || !quests.contains(NODE)) return;
		Bundle b = quests.getBundle(NODE);
		String[] keys = b.getStringArray("keys");
		int[] vals = b.getIntArray("vals");
		if (keys != null && vals != null){
			for (int i = 0; i < keys.length && i < vals.length; i++) progress.put(keys[i], vals[i]);
		}
		picked = b.getBoolean("picked");
		boolean[] p = b.getBooleanArray("present");
		//saves from before the newer NPCs have a shorter list; keep what they have
		if (p != null) System.arraycopy(p, 0, present, 0, Math.min(p.length, present.length));
		ashFreeBlessings = b.getInt("ash_free");
		returnDepth = b.getInt("ret_depth");
		returnBranch = b.getInt("ret_branch");
		returnPos = b.getInt("ret_pos");
	}

	//one value out of a saved game that isn't loaded
	public static int peek( Bundle quests, String key ){
		if (quests == null || !quests.contains(NODE)) return 0;
		Bundle b = quests.getBundle(NODE);
		String[] keys = b.getStringArray("keys");
		int[] vals = b.getIntArray("vals");
		if (keys == null || vals == null) return 0;
		for (int i = 0; i < keys.length && i < vals.length; i++) if (keys[i].equals(key)) return vals[i];
		return 0;
	}

	//journal: one entry per quest that has started; state 1 = active, 2+ = done
	public static class Entry {
		public final String key;
		public final Image icon;
		public final boolean done;
		public final int floor;

		public Entry( String key, Image icon, boolean done, int floor ){
			this.key = key; this.icon = icon; this.done = done; this.floor = floor;
		}
	}

	//quests call this when they start, so the journal knows about them
	public static void log( String questKey, int floor ){
		if (get("log_" + questKey) == 0){
			set("log_" + questKey, floor);
		}
	}

	public static void finish( String questKey ){
		if (!finished(questKey)) com.shatteredpixel.shatteredpixeldungeon.fork.fate.Fame.questDone(questKey);
		set("done_" + questKey, 1);
	}

	public static boolean finished( String questKey ){
		return get("done_" + questKey) > 0;
	}

	//WndJournal notes tab: a "Quests" section listing every quest the hero has started
	public static void addToJournal( ScrollingGridPane grid ){
		if (!ForkSettings.on(Feature.QUESTS)) return;
		java.util.ArrayList<String> active = new java.util.ArrayList<>();
		java.util.ArrayList<String> done = new java.util.ArrayList<>();
		java.util.ArrayList<String> met = new java.util.ArrayList<>();
		for (String k : progress.keySet()){
			if (k.startsWith("log_")){
				String q = k.substring(4);
				if (isTrader(q)) met.add(q);
				else if (finished(q) || q.startsWith("oath") && Oaths.over(oathRegion(q))) done.add(q); else active.add(q);
			}
		}
		if (!active.isEmpty() || !done.isEmpty()){
			grid.addHeader("_" + Messages.get(ForkQuests.class, "journal_title") + "_");
			for (String q : active) addEntry(grid, q, false);
			for (String q : done) addEntry(grid, q, true);
		}
		if (!met.isEmpty()){
			grid.addHeader("_" + Messages.get(ForkQuests.class, "journal_met") + "_");
			for (String q : met) addEntry(grid, q, false);
		}
	}

	//started quests that are finished by going back to the floor where they began, for the route map
	public static java.util.ArrayList<String> open(){
		java.util.ArrayList<String> open = new java.util.ArrayList<>();
		if (!ForkSettings.on(Feature.QUESTS)) return open;
		for (String k : keys("log_")){
			String q = k.substring(4);
			if (!isTrader(q) && !finished(q) && !q.startsWith("oath") && !q.startsWith("nod_")
					&& !q.equals("rival") && !q.equals("chronicler")) open.add(q);
		}
		return open;
	}

	public static String title( String q ){
		return Messages.titleCase(Messages.get(ForkQuests.class, "q_" + q.replaceAll("\\d+$", "")));
	}

	//people who sell or trade: there is nothing to complete, so they aren't listed as open quests
	private static boolean isTrader( String q ){
		for (Npc n : Npc.values()) if (n.trader && n.id.equals(q)) return true;
		return false;
	}

	private static int oathRegion( String q ){
		return q.charAt(q.length() - 1) - '0';
	}

	//how an open quest is going: what is left to do, or that it's time to go back
	private static String state( String q ){
		if (q.startsWith("oath")) return Oaths.journalText(oathRegion(q));
		if (q.startsWith("nod_")) return com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods.journal(q);
		if (finished(q)) return "";
		if (q.equals("chronicler")){
			EchoShard s = Dungeon.hero == null ? null : Dungeon.hero.belongings.getItem(EchoShard.class);
			return Messages.get(Chronicler.class, "progress", s == null ? 0 : s.quantity(), EchoShard.NEEDED);
		}
		if (q.startsWith("ash") || q.startsWith("hunter") || q.startsWith("zq_") || q.equals("echo")){
			return Messages.get(ForkQuests.class, get(q) >= 2 ? "state_return" : "state_alive");
		}
		return "";
	}

	private static void addEntry( ScrollingGridPane grid, final String q, final boolean done ){
		final Image icon = QuestIcons.icon(q);
		if (done) icon.alpha(0.5f);
		final String base = q.replaceAll("\\d+$", "");
		final String title = title(q);
		final String state = state(q);
		final String desc = Messages.get(ForkQuests.class, "q_" + base + "_desc")
				+ (state.isEmpty() ? "" : "\n\n" + state)
				+ "\n\n" + Messages.get(ForkQuests.class, isTrader(q) ? "floor_met" : "floor",
						com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions.displayDepth(get("log_" + q), 0))
				+ (done ? "\n" + Messages.get(ForkQuests.class, "done") : "");
		ScrollingGridPane.GridItem item = new ScrollingGridPane.GridItem(icon){
			@Override
			public boolean onClick( float x, float y ) {
				if (inside(x, y)){
					GameScene.show(new WndJournalItem(QuestIcons.icon(q), title, desc));
					return true;
				}
				return false;
			}
		};
		grid.addItem(item);
	}
}
