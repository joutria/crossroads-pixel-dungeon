package com.shatteredpixel.shatteredpixeldungeon.fork.story;

import com.shatteredpixel.shatteredpixeldungeon.fork.lore.Expedition;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Cartographer;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Hunter;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.RelicTrader;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.SisterAsh;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Tamer;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.WanderingAlchemist;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.ArrayList;

/**
 * What the people of the dungeon have heard about you: the last boss you beat (told once, by whoever you
 * talk to first), somebody they know that you helped, or the old expedition once you have found a page of its
 * log. At most one line each time they greet you.
 */
public class Rumors {

	//the bosses of the way down, deepest last; the names are their classes'
	private static final String[] BOSSES = {"Goo", "SpiderQueen", "Tengu", "PrimalGolem", "DM300",
			"IceGuardian", "DwarfKing", "Lich", "YogDzewa", "YogsHeart"};

	//the greeting with the news at the end, if there is any
	public static String after( QuestNPC who, String greeting ){
		String news = news(who);
		return news == null ? greeting : greeting + "\n\n" + news;
	}

	private static String news( QuestNPC who ){
		String speaker = speaker(who);
		if (speaker == null) return null;

		ArrayList<String> slain = ForkQuests.keys("slain_");
		for (int i = BOSSES.length; i > ForkQuests.get("rumor_boss"); i--){
			for (String key : slain){
				if (key.endsWith("." + BOSSES[i - 1])){
					//news of the bosses before it is old by now
					ForkQuests.set("rumor_boss", i);
					return Messages.get(Rumors.class, "boss_" + BOSSES[i - 1].toLowerCase(java.util.Locale.ENGLISH));
				}
			}
		}

		if (AmuletVoice.helped().contains(friend(speaker)) && ForkQuests.get("rumor_" + speaker) == 0){
			ForkQuests.set("rumor_" + speaker, 1);
			return Messages.get(Rumors.class, "friend_" + speaker);
		}

		//a page of the old expedition found in this run: once per run each, and the Cartographer has her own talk
		if (Expedition.foundThisRun() > 0 && !speaker.equals("cartographer") && ForkQuests.get("rumor_log_" + speaker) == 0){
			ForkQuests.set("rumor_log_" + speaker, 1);
			return Messages.get(Rumors.class, "log_" + speaker);
		}
		return null;
	}

	private static String speaker( QuestNPC who ){
		if (who instanceof SisterAsh) return "ash";
		if (who instanceof Hunter) return "hunter";
		if (who instanceof Tamer) return "tamer";
		if (who instanceof WanderingAlchemist) return "alchemist";
		if (who instanceof RelicTrader) return "trader";
		if (who instanceof Cartographer) return "cartographer";
		return null;
	}

	//whom each of them knows, as named by AmuletVoice.helped()
	private static String friend( String speaker ){
		switch (speaker){
			case "ash":       return "prisoner";
			case "hunter":    return "alchemist";
			case "tamer":     return "adventurer";
			case "alchemist": return "hunter";
			case "trader":    return "ash";
			default:          return "chronicler";
		}
	}
}
