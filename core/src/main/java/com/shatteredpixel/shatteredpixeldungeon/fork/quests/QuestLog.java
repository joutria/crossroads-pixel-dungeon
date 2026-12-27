package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.Chronicler;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods;
import com.shatteredpixel.shatteredpixeldungeon.fork.oaths.Oaths;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNote.Kind;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNote.State;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteLog;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteMap;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneGates;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneQuestGiver;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CeremonialCandle;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DarkGold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DwarfToken;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Embers;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ImpSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WandmakerSprite;
import com.watabou.noosa.Image;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * Every quest of the run as a QuestNote: SPD's own, the fork's, oaths and challenges. All of it is worked out
 * from progress that was already being saved, so it needs nothing new in old saves.
 * A new quest only needs ForkQuests.log/finish and a case in start(), or a line in all() if it makes its own notes.
 */
public class QuestLog {

	private static final int GOLD_WANTED = 40, CANDLES = 4;

	public static ArrayList<QuestNote> all(){
		ArrayList<QuestNote> all = new ArrayList<>();
		addSpd(all);
		if (!ForkSettings.on(Feature.QUESTS)) return all;
		for (String k : ForkQuests.keys("log_")){
			String q = k.substring(4);
			//these make their own notes
			if (q.equals("personal") || q.startsWith("errand_")) continue;
			//the echoes are the steps of the Chronicler's quest
			if (q.startsWith("echo_") && ForkQuests.get("log_chronicler") > 0) continue;
			all.add(started(q));
		}
		all.addAll(com.shatteredpixel.shatteredpixeldungeon.fork.personal.Missions.notes());
		com.shatteredpixel.shatteredpixeldungeon.fork.classes.time.Timekeeper.addNote(all);
		addOffers(all);
		return all;
	}

	//what is left to do on a floor, for the route map
	public static ArrayList<QuestNote> at( int floor, ArrayList<QuestNote> quests ){
		ArrayList<QuestNote> here = new ArrayList<>();
		for (QuestNote n : quests){
			if (n.floor != floor || n.over()) continue;
			if (n.kind == Kind.OATH || n.kind == Kind.CHALLENGE || n.kind == Kind.SERVICE) continue;
			if (n.kind == Kind.PATH && n.state == State.OFFERED) continue; //the map draws its way in already
			here.add(n);
		}
		return here;
	}

	//------------------------------------------------------------------
	// Shattered's quests

	private static void addSpd( ArrayList<QuestNote> all ){
		int floor = spdFloor(Notes.Landmark.GHOST, Ghost.class);
		if (floor > 0){
			int type = Ghost.Quest.accepted();
			String foe = type == 2 ? "gnoll" : type == 3 ? "crab" : "rat";
			boolean done = Ghost.Quest.completed();
			QuestNote n = spd("ghost", Ghost.class, GhostSprite.class, floor);
			talk(n);
			n.step(text(type == 0 ? "ghost_unknown" : "ghost_" + foe)).step(text("ghost_back"));
			set(n, type == 0 ? 0 : Ghost.Quest.processed() ? 2 : 1, done);
			all.add(n);
		}

		floor = spdFloor(Notes.Landmark.WANDMAKER, Wandmaker.class);
		if (floor > 0){
			int type = Wandmaker.Quest.accepted();
			boolean have = type == 1 ? has(CorpseDust.class) : type == 2 ? has(Embers.class) : type == 3 && has(Rotberry.Seed.class);
			QuestNote n = spd("wandmaker", Wandmaker.class, WandmakerSprite.class, floor);
			talk(n);
			n.step(type == 0 ? text("wandmaker_unknown") : type == 1 ? text("wandmaker_dust")
					: type == 2 ? text("wandmaker_ember", Math.min(CANDLES, count(CeremonialCandle.class)), CANDLES) : text("wandmaker_berry"));
			n.step(text("wandmaker_back"));
			set(n, type == 0 ? 0 : have ? 2 : 1, Wandmaker.Quest.completed());
			all.add(n);
		}

		floor = spdFloor(Notes.Landmark.TROLL, Blacksmith.class);
		if (floor > 0){
			boolean given = Blacksmith.Quest.given(), started = given && Blacksmith.Quest.started();
			boolean delivered = Blacksmith.Quest.completed();
			int mine = RouteMap.code(RouteMap.depth(floor), 1);
			boolean inside = RouteMap.here() == mine;
			QuestNote n = spd("blacksmith", Blacksmith.class, BlacksmithSprite.class, floor);
			talk(n);
			n.step(text("blacksmith_mine"));
			n.step(text("blacksmith_gold", count(DarkGold.class), GOLD_WANTED));
			n.step(text("blacksmith_back")).step(text("blacksmith_favor"));
			set(n, !given ? 0 : delivered ? 4 : inside ? 2 : started ? 3 : 1, delivered && !Blacksmith.Quest.rewardsAvailable());
			if (inside && !delivered) n.at(mine);
			if (given && !delivered) n.about(n.about + "\n\n" + Messages.get(Blacksmith.class,
					Blacksmith.Quest.Type() == Blacksmith.Quest.GNOLL ? "reminder_gnoll" : "reminder_crystal"));
			all.add(n);
		}

		floor = spdFloor(Notes.Landmark.IMP, Imp.class);
		if (floor > 0){
			boolean given = Imp.Quest.given();
			QuestNote n = spd("imp", Imp.class, ImpSprite.class, floor);
			talk(n);
			if (Imp.Quest.isOld()){
				//runs from before 4.0: tokens dropped by monks or golems
				int need = Imp.Quest.oldMonks() ? 5 : 4, have = count(DwarfToken.class);
				n.about(text("imp_old_about"));
				n.step(!given ? text("imp_unknown") : text(Imp.Quest.oldMonks() ? "imp_monks" : "imp_golems", have, need));
				n.step(text("imp_back"));
				set(n, !given ? 0 : have >= need ? 2 : 1, Imp.Quest.isCompleted());
				//any floor of the city drops them
				if (given && have < need && !n.over()) n.at(QuestNote.ANYWHERE).hint(text("imp_city"));
			} else {
				int vault = RouteMap.code(RouteMap.depth(floor), 1);
				boolean inside = RouteMap.here() == vault;
				n.step(text("imp_enter")).step(text("imp_vault"));
				set(n, !given ? 0 : inside ? 2 : 1, Imp.Quest.isCompleted());
				if (n.state == State.READY) n.state(State.ACTIVE); //inside the vault the work only begins
				if (inside && !n.over()) n.at(vault);
			}
			all.add(n);
		}
	}

	//where somebody was seen: their journal note, or the route map's once the note is gone. 0 if never
	private static int spdFloor( Notes.Landmark who, Class<? extends Mob> cls ){
		for (Notes.LandmarkRecord r : Notes.getRecords(Notes.LandmarkRecord.class)) if (r.landmark() == who) return r.depth();
		for (Met m : met()) if (m.cls.equals(cls.getName())) return m.floor;
		return 0;
	}

	private static QuestNote spd( String key, Class<? extends Mob> who, Class<? extends CharSprite> look, int floor ){
		QuestNote n = new QuestNote(key, Kind.QUEST, text(key + "_title")){
			@Override
			public Image icon() {
				CharSprite s = Reflection.newInstance(look);
				s.idle();
				return new Image(s);
			}
		};
		return n.about(text(key + "_about")).giver(Messages.get(who, "name")).at(floor).began(floor);
	}

	private static void talk( QuestNote n ){
		n.step(text("talk", n.giver));
	}

	//the first step is always to accept it and the last one to get the reward
	private static void set( QuestNote n, int step, boolean done ){
		n.now(step);
		n.state(done ? State.DONE : step == 0 ? State.OFFERED : step == n.steps.size() - 1 ? State.READY : State.ACTIVE);
	}

	//------------------------------------------------------------------
	// the fork's quests

	private static QuestNote started( final String q ){
		boolean over = ForkQuests.finished(q);
		int began = q.startsWith("nod_") ? ForkQuests.get("log_" + q) : RouteLog.floorOf(q);
		QuestNote n = note(q, kind(q));
		n.about(Messages.get(ForkQuests.class, "q_" + q.replaceAll("\\d+$", "") + "_desc"));
		n.began(began).at(began).state(over ? State.DONE : State.ACTIVE);

		if (n.kind == Kind.SERVICE){
			if (q.equals("rival")) n.at(QuestNote.ANYWHERE).hint(text("rival_where"));
			//"finished" only means that they have nothing more to give
			else n.state(State.ACTIVE);
		} else if (q.startsWith("nod_")){
			challenge(n);
		} else if (q.startsWith("oath")){
			oath(n, q.charAt(q.length() - 1) - '0');
		} else if (q.equals("chronicler")){
			chronicler(n);
		} else if (zone(q) != null){
			path(n, zone(q));
		} else if (q.startsWith("echo_")){
			int boss = Integer.parseInt(q.substring(5));
			n.step(echoStep(boss));
			if (RouteMap.here() == RouteMap.code(boss, EchoLevel.BRANCH)) n.at(RouteMap.here());
		} else if (hunted(q)){
			n.giver(giver(q)).step(target(q)).step(text("hunt_back", n.giver));
			if (!over && ForkQuests.get(q) >= 2) n.now(1).state(State.READY);
		} else if (q.equals("adventurer")){
			n.giver(giver(q)).step(text("escort"));
			if (ForkQuests.get(q) == 4) n.state(State.FAILED);
		} else if (q.equals("twins")){
			n.step(text("twins"));
			if (!over) n.state(State.OFFERED);
		}
		return n.prize(prize(q, over));
	}

	//the quests whose note says what they give: the rest are people who sell or trade, and the twin altars,
	//whose swap is the whole quest. Zones share one line, except the Rifts, whose colossus has its own rewards
	public static final java.util.List<String> PRIZES = java.util.Arrays.asList(
			"ash", "hunter", "prisoner", "adventurer", "echo", "echo_", "chronicler", "oath", "tamer", "dwarf_exile",
			"zone", "volcanic", "zq_cisterns", "zq_quarantine", "zq_volcanic", "zq_cold", "zq_veil");

	//what a quest gives, and once it is done what was given: the note's title rarely names it
	public static String prize( String q, boolean over ){
		if (q.startsWith("nod_")) return Nods.prize(q, over);
		String base = q.replaceAll("\\d+$", "");
		Zone z = zone(q);
		if (z != null && !q.equals("volcanic")) base = "zone";
		if (!PRIZES.contains(base)) return "";
		return text(over ? "prize_got" : "prize", text("prize_" + base));
	}

	private static QuestNote note( final String q, Kind kind ){
		return new QuestNote(q, kind, ForkQuests.title(q)){
			@Override
			public Image icon() {
				return QuestIcons.icon(q);
			}
		};
	}

	private static Kind kind( String q ){
		if (q.startsWith("nod_")) return Kind.CHALLENGE;
		if (q.startsWith("oath")) return Kind.OATH;
		if (q.startsWith("echo_") || zone(q) != null) return Kind.PATH;
		if (ForkQuests.isTrader(q) || q.equals("rival")) return Kind.SERVICE;
		return Kind.QUEST;
	}

	private static Zone zone( String q ){
		for (Zone z : Zone.values()) if (z.id.equals(q)) return z;
		return null;
	}

	//quests where a marked enemy has to die
	private static boolean hunted( String q ){
		return q.startsWith("ash") || q.startsWith("hunter") || q.startsWith("zq_") || q.equals("echo");
	}

	//what to do on that floor: find things, beat a group or hunt one enemy
	private static String target( String q ){
		int left = QuestPiece.left(q);
		if (left > 0) return text(q.startsWith("hunter") ? "trail" : "pieces_" + q.substring(3), left);
		return text(ForkQuests.noted(q + "_group") > 0 ? "group" : "hunt");
	}

	private static String giver( String q ){
		if (q.startsWith("zq_")) return Messages.get(ZoneQuestGiver.class, "name_" + q.substring(3));
		if (q.startsWith("ash")) return Messages.get(SisterAsh.class, "name");
		if (q.startsWith("hunter")) return Messages.get(Hunter.class, "name");
		if (q.equals("echo")) return Messages.get(FallenEcho.class, "name");
		if (q.equals("adventurer")) return Messages.get(LostAdventurer.class, "name");
		if (q.equals("prisoner")) return Messages.get(Prisoner.class, "name");
		if (q.equals("chronicler")) return Messages.get(Chronicler.class, "name");
		return "";
	}

	//an alternate path: cross its first floor, then its boss
	private static void path( QuestNote n, Zone z ){
		int first = RouteMap.code(RouteMap.first(z), z.branch), second = first + 1;
		n.began(RouteMap.code(RouteMap.door(z), 0));
		n.step(text("path_cross", Messages.get(ForkZones.class, "name_" + z.id)));
		n.step(text("path_boss", bossName(second)));
		boolean crossed = RouteMap.visited(second);
		n.now(crossed ? 1 : 0).at(crossed ? second : first);
	}

	private static String bossName( int floor ){
		Mob boss = RouteLog.boss(floor);
		return boss == null ? "???" : boss.name();
	}

	private static String echoStep( int boss ){
		return text("echo_beat", bossName(RouteMap.code(boss, EchoLevel.BRANCH)));
	}

	//one step per echo: the beaten ones, the ones with an open mirror and those still to be found further down
	private static void chronicler( QuestNote n ){
		n.giver(giver(n.key));
		ArrayList<String> open = new ArrayList<>();
		int done = 0, unseen = 0, next = QuestNote.ANYWHERE;
		for (int boss = 5; boss <= 25; boss += 5){
			String q = "echo_" + boss;
			if (ForkQuests.get(q) >= 2){
				n.step(echoStep(boss));
				done++;
			} else if (ForkQuests.get("log_" + q) > 0){
				open.add(echoStep(boss));
				int inside = RouteMap.code(boss, EchoLevel.BRANCH);
				if (inside == RouteMap.here()){
					//the one being fought comes first
					open.add(0, open.remove(open.size() - 1));
					next = inside;
				} else if (next == QuestNote.ANYWHERE){
					next = RouteLog.floorOf(q);
				}
			} else {
				unseen++;
			}
		}
		for (String s : open) n.step(s);
		for (int i = 0; i < unseen; i++) n.step(text("echo_find"));
		n.step(text("echo_use"));
		if (n.over()) return;
		n.now(done).at(next);
		if (done == n.steps.size() - 1) n.state(State.READY).at(QuestNote.ANYWHERE).hint(text("echo_use_where"));
		else if (next == QuestNote.ANYWHERE) n.hint(text("echo_find_where"));
	}

	private static void oath( QuestNote n, int region ){
		n.about(n.about + "\n\n" + Oaths.journalText(region));
		n.at(5*region + 5);
		Oaths.Oath o = Oaths.of(region);
		if (o != null) n.step("_" + Oaths.name(o) + ":_ " + Oaths.desc(o)
				+ (o == Oaths.Oath.ELEMENTAL ? " (" + Math.min(Oaths.ELEMENTAL_HITS, ForkQuests.get("oath_hits_" + region)) + "/" + Oaths.ELEMENTAL_HITS + ")" : ""));
		if (!n.over() && Oaths.over(region)) n.state(State.FAILED);
	}

	private static void challenge( QuestNote n ){
		//its description already says what to do
		n.step(n.about).about(Nods.journal(n.key));
		n.at(Nods.floor(n.key));
		if (n.floor == QuestNote.ANYWHERE){
			String where = "where_" + n.key.substring(4);
			n.hint(text(NOWHERE.contains(n.key.substring(4)) ? where : "where_deeper"));
		}
	}

	//challenges that never have a floor of their own
	private static final java.util.List<String> NOWHERE = java.util.Arrays.asList(
			"cola", "ball", "emerald", "cannon", "cube", "rope", "cacao", "ochre", "zenith");

	//------------------------------------------------------------------
	// met or seen, but not accepted yet

	private static void addOffers( ArrayList<QuestNote> all ){
		for (Met m : met()){
			String q = offer(m);
			if (q == null || ForkQuests.get("log_" + q) > 0 || ForkQuests.get(q) > 0) continue;
			QuestNote n = note(q, Kind.QUEST).giver(giver(q)).at(m.floor).began(m.floor).state(State.OFFERED);
			n.about(Messages.get(ForkQuests.class, "q_" + q.replaceAll("\\d+$", "") + "_desc"));
			talk(n);
			all.add(n);
		}
		for (Zone z : Zone.values()){
			int door = ForkQuests.get(z.id + "_door");
			if (!z.on() || z.taken() || door <= 0 || !RouteMap.visited(door)) continue;
			all.add(note(z.id, Kind.PATH).at(door).began(door).state(State.OFFERED)
					.about(Messages.get(ForkQuests.class, "q_" + z.id + "_desc"))
					.step(ZoneGates.hint(z)));
		}
	}

	//the quest of somebody met on a floor, or null if they have none
	private static String offer( Met m ){
		int region = (RouteMap.depth(m.floor) - 1) / 5;
		if (m.is(Hunter.class))         return "hunter" + (region + 1);
		if (m.is(SisterAsh.class))      return region >= 1 && region <= 3 ? "ash" + region : null;
		if (m.is(Chronicler.class))     return "chronicler";
		if (m.is(Prisoner.class))       return "prisoner";
		if (m.is(LostAdventurer.class)) return "adventurer";
		if (m.is(ZoneQuestGiver.class)){
			Zone z = ForkZones.ofBranch(RouteMap.branch(m.floor));
			return z == null ? null : ZoneQuestGiver.key(z);
		}
		return null;
	}

	private static class Met {
		final int floor;
		final String cls;

		Met( int floor, String cls ){
			this.floor = floor;
			this.cls = cls;
		}

		boolean is( Class<?> c ){
			return cls.equals(c.getName());
		}
	}

	//everyone met so far, from the route map's keys ("met_<floor>_<class>"), without making any of them
	private static ArrayList<Met> met(){
		ArrayList<Met> all = new ArrayList<>();
		String root = ShatteredPixelDungeon.class.getPackage().getName() + ".";
		for (String k : ForkQuests.keys("met_")){
			int cut = k.indexOf('_', 4);
			if (cut > 0) all.add(new Met(Integer.parseInt(k.substring(4, cut)), root + k.substring(cut + 1)));
		}
		return all;
	}

	//------------------------------------------------------------------

	private static int count( Class<? extends Item> cls ){
		int n = 0;
		if (Dungeon.hero != null) for (Item i : Dungeon.hero.belongings) if (cls.isInstance(i)) n += i.quantity();
		return n;
	}

	private static boolean has( Class<? extends Item> cls ){
		return count(cls) > 0;
	}

	private static String text( String key, Object... args ){
		return Messages.get(QuestLog.class, key, args);
	}
}
