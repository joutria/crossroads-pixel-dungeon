package com.shatteredpixel.shatteredpixeldungeon.fork.story;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.Chronicler;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Rival;
import com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodProps;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Bard;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Cartographer;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.DwarfVault;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.FallenEcho;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Gambler;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Hunter;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Prisoner;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Recruiter;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.RelicTrader;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.SisterAsh;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Tamer;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.WanderingAlchemist;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.CapturedShopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush;
import com.shatteredpixel.shatteredpixeldungeon.fork.tutorial.Tutorial;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneQuestGiver;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;

/**
 * What people say when the hero carries the Amulet of Yendor. SPD's shopkeepers and imp already react on the way
 * up; this gives everyone else a line of their own while the Amulet is in the pack.
 *
 * - The fork's people: added to the first window of each talk (QuestNPC.opening, Rival).
 * - Shattered's people (ghost, wand maker, troll blacksmith): their talk is Shattered's code, which we leave as it is so
 *   that new Shattered versions merge cleanly. They say it once per run, in a window of their own that opens over
 *   their usual one, from the single hook in Hero.actInteract (ForkHooks.talkingTo -> spdTalk).
 *
 * All the lines are ours and live in messages/custom (Shattered never changes those files), never in Shattered's own
 * text files: that is the rule for anything we add to Shattered's people (docs/fork/LORE.md).
 * To add someone: a case in id() (and in SPD if they are Shattered's) and "fork.story.amulettalk.<id>" in both
 * languages; TextsTest goes through IDS.
 */
public class AmuletTalk {

	//every line there is, for the text checks
	public static final String[] IDS = {
			"ash", "hunter", "alchemist", "tamer", "cartographer", "trader", "bard", "recruiter", "gambler",
			"chronicler", "prisoner", "echo", "shopkeeper", "dwarf", "rival", "smith", "ghost", "wandmaker",
			"zone_cisterns", "zone_quarantine", "zone_volcanic", "zone_cold", "zone_veil",
			"guard", "goat", "suspect" };

	//the Amulet is in the hero's pack; the boss rush and the tutorial have no story
	public static boolean carried(){
		if (Dungeon.hero == null || Dungeon.hero.belongings == null) return false;
		if (Rush.in() || Tutorial.in()) return false;
		return Dungeon.hero.belongings.getItem(Amulet.class) != null;
	}

	//who is speaking, as the end of their text key; null for those with nothing to say about it
	public static String id( Object who ){
		if (who instanceof SisterAsh)           return "ash";
		if (who instanceof Hunter)              return "hunter";
		if (who instanceof WanderingAlchemist)  return "alchemist";
		if (who instanceof Tamer)               return "tamer";
		if (who instanceof Cartographer)        return "cartographer";
		if (who instanceof RelicTrader)         return "trader";
		if (who instanceof Bard)                return "bard";
		if (who instanceof Recruiter)           return "recruiter";
		if (who instanceof Gambler)             return "gambler";
		if (who instanceof Chronicler)          return "chronicler";
		if (who instanceof Prisoner)            return "prisoner";
		if (who instanceof FallenEcho)          return "echo";
		if (who instanceof CapturedShopkeeper)  return "shopkeeper";
		if (who instanceof DwarfVault)          return "dwarf";
		if (who instanceof Rival)               return "rival";
		if (who instanceof Blacksmith)          return "smith";
		if (who instanceof Ghost)               return "ghost";
		if (who instanceof Wandmaker)           return "wandmaker";
		if (who instanceof ZoneQuestGiver)      return "zone_" + ((ZoneQuestGiver) who).zoneId;
		if (who instanceof NodProps.RetiredGuard) return "guard";
		if (who instanceof NodProps.GoatLady)   return "goat";
		if (who instanceof NodProps.Suspect)    return "suspect";
		return null;
	}

	//what they say about it now, or null when the Amulet isn't carried or they have no line
	public static String line( Object who ){
		if (!carried()) return null;
		String id = id(who);
		return id == null ? null : Messages.get(AmuletTalk.class, id);
	}

	//a text with their line after it, if they have one now
	public static String after( Object who, String text ){
		String line = line(who);
		return line == null ? text : text + "\n\n" + line;
	}

	//Shattered's people whose talk we leave untouched
	public static boolean isSpd( Object who ){
		return who instanceof Ghost || who instanceof Wandmaker || who instanceof Blacksmith;
	}

	//ForkHooks.talkingTo: the first time in this run that the hero talks to one of Shattered's people while carrying the
	//Amulet, their line opens in a window of its own. It waits two render frames so it opens over the window their own
	//talk shows (which goes out on the next frame), and is read first.
	public static void spdTalk( Char ch ){
		if (!isSpd(ch)) return;
		final String line = line(ch);
		if (line == null) return;
		String heard = "amulet_heard_" + id(ch);
		if (ForkQuests.get(heard) > 0) return;
		ForkQuests.set(heard, 1);
		final NPC npc = (NPC) ch;
		Game.runOnRenderThread(() -> Game.runOnRenderThread(() -> GameScene.show(new WndQuest(npc, line))));
	}
}
