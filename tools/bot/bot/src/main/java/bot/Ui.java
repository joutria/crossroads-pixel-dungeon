package bot;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTabbed;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/** Opens every screen and window the fork adds, takes its picture and checks its layout. */
class Ui {

	static final String P = "com.shatteredpixel.shatteredpixeldungeon.";
	static final String[] SCENES = {"scenes.TitleScene", "scenes.ChangesScene", "scenes.AboutScene", "scenes.HeroSelectScene",
			"scenes.StartScene", "scenes.RankingsScene", "scenes.JournalScene", "scenes.BadgesScene", "scenes.NewsScene",
			"fork.workshop.SkinsScene"};
	static final String[] WINDOWS = {"windows.WndHero", "windows.WndJournal", "windows.WndSettings", "windows.WndGame",
			"fork.skills.WndSkills", "fork.route.WndRouteMap", "fork.WndForkSettings", "fork.WndForkProfiles",
			"fork.WndCombatStyle", "fork.report.WndBugReport", "fork.report.WndRunLog", "fork.journal.WndMessageHistory", "history:full", "ally:orders", "ally:info", "ally:skills", "talents:replace", "spells:all",
			"chals:shattered", "chals:groups", "chals:ENEMIES", "chals:COMBAT", "chals:ITEMS", "chals:FLOORS", "times:none", "times:full", "item:big",
			"belly:empty", "belly:full", "belly:replace", "skills:powers", "graphics:page", "graphics:choices"};

	static int step = 0, wait = 0, sceneIdx = 0, wndIdx = 0, itemIdx = 0, tab = 0;
	static List<Item> items;
	static Window open;

	static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob ally;

	private static void setStatic( Class<?> c, String field, Object value ) throws Exception {
		java.lang.reflect.Field f = null;
		for (Class<?> k = c; f == null; k = k.getSuperclass()){
			try { f = k.getDeclaredField(field); } catch (NoSuchFieldException up) {}
		}
		f.setAccessible(true);
		f.set(null, value);
	}

	private static Window devourer(String n) throws Exception {
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero = Dungeon.hero;
		hero.heroClass = com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.DEVOURER;
		com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Belly belly = com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Belly.of(hero);
		if (!n.equals("belly:empty")){
			hero.subClass = com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.CHIMERA;
			@SuppressWarnings("unchecked") java.util.Map<com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Trait, Integer> meals =
					(java.util.Map<com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Trait, Integer>) Bot.get(belly, "meals");
			for (com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Trait t : com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Trait.values()){
				meals.put(t, 1 + t.ordinal() * 5 % 9);
				belly.take(t);
			}
		}
		if (n.equals("skills:powers")){
			for (com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.BossPower.Boss b : com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.BossPower.Boss.values())
				com.shatteredpixel.shatteredpixeldungeon.fork.skills.Skills.learn(hero, com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.BossPower.of(b));
			return new com.shatteredpixel.shatteredpixeldungeon.fork.skills.WndSkills();
		}
		if (n.equals("belly:replace")) return com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.WndBelly.choice(hero, com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.Trait.SPIDER);
		return new com.shatteredpixel.shatteredpixeldungeon.fork.classes.devour.WndBelly(hero);
	}

	static Window special(String n) throws Exception {
		if (ally == null){
			ally = new com.shatteredpixel.shatteredpixeldungeon.fork.allies.Dragon();
			for (int o : com.watabou.utils.PathFinder.NEIGHBOURS8){
				int c = Dungeon.hero.pos + o;
				if (Dungeon.level.passable[c] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) == null){ ally.pos = c; break; }
			}
			ally.alignment = com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ALLY;
			GameScene.add(ally);
			com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllyProgress.data(ally).lvl = 6;
		}
		switch (n){
			case "ally:orders": return new com.shatteredpixel.shatteredpixeldungeon.fork.allies.WndAllyOrders(ally);
			case "ally:info": return new com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob(ally);
			case "ally:skills": return new com.shatteredpixel.shatteredpixeldungeon.fork.allies.AllySkills.WndAllySkills(ally);
			case "spells:all": //what a rat king knows: every spell of the cleric
				for (com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass sub : new com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass[]{
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.PRIEST, com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.PALADIN})
					com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.initSubclassTalents(sub, Dungeon.hero.talents);
				com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.initClassTalents(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.CLERIC, Dungeon.hero.talents);
				for (java.util.LinkedHashMap<com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent, Integer> tier : Dungeon.hero.talents)
					for (com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent t : new ArrayList<>(tier.keySet())) tier.put(t, t.maxPoints());
				return new com.shatteredpixel.shatteredpixeldungeon.windows.WndClericSpells(new com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome(), Dungeon.hero, false);
			//the challenges beyond Shattered's nine, all chosen, and the board of the fastest wins
			case "chals:shattered":
				for (com.shatteredpixel.shatteredpixeldungeon.fork.challenges.MoreChallenges.Chal c : com.shatteredpixel.shatteredpixeldungeon.fork.challenges.MoreChallenges.Chal.values())
					com.shatteredpixel.shatteredpixeldungeon.fork.challenges.MoreChallenges.choose(c, true);
				return new com.shatteredpixel.shatteredpixeldungeon.windows.WndChallenges(0, true);
			case "chals:groups": return new com.shatteredpixel.shatteredpixeldungeon.fork.challenges.WndMoreChallenges(true);
			case "chals:ENEMIES": case "chals:COMBAT": case "chals:ITEMS": case "chals:FLOORS":
				return new com.shatteredpixel.shatteredpixeldungeon.fork.challenges.WndMoreChallenges(true, com.shatteredpixel.shatteredpixeldungeon.fork.challenges.MoreChallenges.Group.valueOf(n.substring(6)));
			case "times:none":
				setStatic(com.shatteredpixel.shatteredpixeldungeon.fork.speedrun.Speedrun.class, "seconds", 37000f); //ten hours: the widest clock
				return new com.shatteredpixel.shatteredpixeldungeon.fork.speedrun.WndSpeedrunTimes();
			case "times:full":
				com.watabou.utils.Bundle board = new com.watabou.utils.Bundle();
				board.put("count", 20);
				for (int i = 0; i < 20; i++){
					com.watabou.utils.Bundle t = new com.watabou.utils.Bundle();
					t.put("seconds", 3000f + 700*i); t.put("hero", "TIME_SHIFTER"); t.put("date", 1800000000000L);
					t.put("challenges", 23); t.put("seeded", true); t.put("daily", false); t.put("mode", "dungeon");
					board.put("time" + i, t);
				}
				com.watabou.utils.FileUtils.bundleToFile("speedrun_times.dat", board);
				return new com.shatteredpixel.shatteredpixeldungeon.fork.speedrun.WndSpeedrunTimes();
			//the Devourer: nothing eaten, everything eaten as a Chimera, no room for a trait, and the power of every boss
			case "belly:empty": case "belly:full": case "belly:replace": case "skills:powers": return devourer(n);
			case "graphics:page": return new com.shatteredpixel.shatteredpixeldungeon.fork.WndForkSettings(com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Group.INTERFACE);
			case "graphics:choices": return com.shatteredpixel.shatteredpixeldungeon.fork.graphics.GraphicsSettings.window(com.shatteredpixel.shatteredpixeldungeon.fork.graphics.GraphicsSettings.button());
			case "history:full": //a long run's messages: pages, floors, colours, repeats and long lines
				for (int i = 0; i < 150; i++){
					if (i % 40 == 0) Dungeon.depth++;
					String t = "Message " + i + (i % 7 == 0 ? ": a long one that has to wrap over more than one line on a small phone screen" : "");
					switch (i % 5){
						case 0: com.shatteredpixel.shatteredpixeldungeon.utils.GLog.i(t); break;
						case 1: com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p(t); break;
						case 2: com.shatteredpixel.shatteredpixeldungeon.utils.GLog.n(t); break;
						case 3: com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(t); break;
						default: com.shatteredpixel.shatteredpixeldungeon.utils.GLog.h(t); com.shatteredpixel.shatteredpixeldungeon.utils.GLog.h(t);
					}
				}
				Dungeon.depth -= 4;
				return new com.shatteredpixel.shatteredpixeldungeon.fork.journal.WndMessageHistory();
			case "talents:replace": //every class offers a talent here
				Item scroll = new com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis();
				setStatic(Item.class, "curItem", scroll);
				setStatic(Item.class, "curUser", Dungeon.hero);
				setStatic(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis.class, "identifiedByUse", true); //it is in no bag to take it from
				return new com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis.WndMetamorphReplace(
						Dungeon.hero.talents.get(0).keySet().iterator().next(), 1);
			default:
				Item it = (Item) Class.forName(P + "fork.items.staffs.Staffs$Frost").getDeclaredConstructor().newInstance();
				it.identify();
				return new WndUseItem(null, it);
		}
	}

	static void tick(Bot bot, Scene s) throws Exception {
		wait++;
		switch (step){
			case 0: //scenes
				if (sceneIdx >= SCENES.length){ step = 1; bot.newGame(); wait = 0; return; }
				if (wait == 1){
					try { Game.switchScene((Class) Class.forName(P + SCENES[sceneIdx])); }
					catch (ClassNotFoundException e){ sceneIdx++; wait = 0; }
					return;
				}
				if (wait == 50){
					String n = s.getClass().getSimpleName();
					Bot.shot("scene-" + n);
					Layout.checkScene(s, n);
					sceneIdx++; wait = 0;
				}
				return;
			case 1: //into the game
				if (s instanceof GameScene && wait > 30 && wait % 20 == 0){
					Window w = bot.topWindow(s);
					if (w != null){ w.hide(); return; }
				}
				if (s instanceof GameScene && Dungeon.hero != null && Dungeon.hero.ready && wait > 120 && bot.topWindow(s) == null){
					Bot.shot("hud-empty");
					items = new ArrayList<>();
					for (Class<? extends Item> c : Items.pool()){
						if (!c.getName().contains(".fork.") && !c.getName().contains(".artifacts.")) continue;
						try { Item it = c.getDeclaredConstructor().newInstance(); it.identify(); items.add(it); } catch (Throwable t){ /* listed by the bot */ }
					}
					for (Item it : items) it.collect(Dungeon.hero.belongings.backpack);
					step = 2; wait = 0;
				}
				return;
			case 2: //the fork's windows, each tab
				if (wait == 1 && open == null){
					if (wndIdx >= WINDOWS.length){ step = 3; wait = 0; Bot.shot("hud-full"); return; }
					String n = WINDOWS[wndIdx];
					try {
						if (n.contains(":")){
							open = special(n);
							GameScene.show(open);
							tab = 0;
							return;
						}
						Class<?> c = Class.forName(P + n);
						open = (Window) c.getDeclaredConstructor().newInstance();
						GameScene.show(open);
						tab = 0;
					} catch (ClassNotFoundException e){
						wndIdx++; wait = 0;
					} catch (Throwable t){
						Bot.error("opening " + n, t);
						wndIdx++; wait = 0;
					}
					return;
				}
				if (wait == 8 && open != null){
					String n = WINDOWS[wndIdx] + (open instanceof WndTabbed ? " tab " + tab : "");
					Layout.check(open, n);
					Bot.shot("ui-" + n);
					if (open instanceof WndTabbed){
						@SuppressWarnings("unchecked") List<Object> tabs = (List<Object>) Bot.get(open, "tabs");
						if (tab + 1 < tabs.size()){
							tab++;
							Method sel = null;
							for (Method m : WndTabbed.class.getDeclaredMethods()) if (m.getName().equals("select") && m.getParameterTypes()[0] == int.class) sel = m;
							sel.setAccessible(true);
							sel.invoke(open, tab);
							wait = 2;
							return;
						}
					}
					open.hide(); open = null; wndIdx++; wait = 0;
				}
				return;
			case 3: //every fork item's window
				if (wait == 1){
					if (itemIdx >= items.size()){ bot.finish("ui done"); return; }
					try { open = new WndUseItem(null, items.get(itemIdx)); GameScene.show(open); }
					catch (Throwable t){ Bot.error("item window of " + items.get(itemIdx).getClass().getName(), t); open = null; itemIdx++; wait = 0; }
					return;
				}
				if (wait == 5){
					if (open != null){
						String n = "item " + items.get(itemIdx).getClass().getName().replace(P, "");
						Layout.check(open, n);
						if (itemIdx % 6 == 0 || Layout.lastReported) Bot.shot("ui-" + n);
						open.hide(); open = null;
					}
					itemIdx++; wait = 0;
				}
		}
	}
}
