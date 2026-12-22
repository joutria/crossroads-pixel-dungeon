package com.shatteredpixel.shatteredpixeldungeon.fork.oaths;

import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;

/**
 * The oath altar at the start of each region. Offers three oaths; take one or none.
 */
public class OathAltar extends QuestNPC {

	{
		spriteClass = NpcSprites.Altar.class;
	}

	@Override
	public boolean isObject(){
		return true;
	}

	@Override
	protected void talk() {
		Oaths.Oath current = Oaths.active();
		if (current != null){
			String state;
			if (ForkQuests.get("oath_done_" + Oaths.region()) > 0) state = txt("state_done");
			else if (Oaths.broken()) state = txt("state_broken");
			else if (current == Oaths.Oath.ELEMENTAL)
				state = txt("state_hits", ForkQuests.get("oath_hits_" + Oaths.region()), Oaths.ELEMENTAL_HITS);
			else state = txt("state_kept");
			say("current", Oaths.name(current), Oaths.desc(current), state);
			return;
		}
		if (Oaths.perkCount() >= Oaths.MAX_PERKS){
			say("full");
			return;
		}
		final Oaths.Oath[] offer = Oaths.offered();
		StringBuilder text = new StringBuilder(txt("intro"));
		for (Oaths.Oath o : offer){
			text.append("\n\n_").append(Oaths.name(o)).append(":_ ").append(Oaths.desc(o));
		}
		ask(text.toString(), new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index >= 0 && index < offer.length){
					Oaths.take(offer[index]);
				}
			}
		}, Oaths.name(offer[0]), Oaths.name(offer[1]), Oaths.name(offer[2]), txt("opt_none"));
	}
}
