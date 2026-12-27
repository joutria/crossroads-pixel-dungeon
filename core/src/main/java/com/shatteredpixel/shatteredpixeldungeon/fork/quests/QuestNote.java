package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.watabou.noosa.Image;

import java.util.ArrayList;

/**
 * A quest as the journal shows it: who gave it, its steps, which one is next and which floor to go to.
 * It is worked out from the quest's saved progress each time the journal opens, so nothing here is saved
 * and runs already started show it too. QuestLog.all() gathers them.
 */
public abstract class QuestNote {

	//where they go in the list, in this order
	public enum Kind {
		PERSONAL,  //the hero's own mission
		QUEST,     //somebody asked for it, errands from home included
		PATH,      //an alternate path or an echo of the past that was opened
		OATH,
		CHALLENGE, //optional finds (the nods)
		SERVICE    //somebody who sells or trades: nothing to complete
	}

	public enum State { OFFERED, ACTIVE, READY, DONE, FAILED } //OFFERED: known, but not accepted yet. READY: only the reward is left

	//no floor to point at: "hint" says where instead
	public static final int ANYWHERE = -1;

	public final String key;
	public final Kind kind;
	public final String title;

	public State state = State.ACTIVE;
	//what it is about, for the details window
	public String about = "";
	//who asked for it, or "" if nobody did
	public String giver = "";
	//every step from first to last, one short sentence each
	public final ArrayList<String> steps = new ArrayList<>();
	//the step to do now, from 0
	public int step = 0;
	//the floor of the step to do now, as RouteMap.code(depth, branch)
	public int floor = ANYWHERE;
	public String hint = "";
	//what it gives, and once it is done where that went; "" when there is nothing to say
	public String prize = "";
	//where it began, as RouteMap.code, or ANYWHERE
	public int began = ANYWHERE;

	public QuestNote( String key, Kind kind, String title ){
		this.key = key;
		this.kind = kind;
		this.title = title;
	}

	//a new one each time: an image can only be in one window
	public abstract Image icon();

	public QuestNote about( String text ){ about = text; return this; }
	public QuestNote giver( String name ){ giver = name; return this; }
	public QuestNote state( State s ){ state = s; return this; }
	public QuestNote step( String text ){ steps.add(text); return this; }
	public QuestNote now( int index ){ step = index; return this; }
	public QuestNote at( int floor ){ this.floor = floor; return this; }
	public QuestNote hint( String where ){ hint = where; return this; }
	public QuestNote began( int floor ){ began = floor; return this; }
	public QuestNote prize( String text ){ prize = text == null ? "" : text; return this; }

	public boolean over(){
		return state == State.DONE || state == State.FAILED;
	}

	//what to do now, or "" when it is over
	public String todo(){
		return over() || step < 0 || step >= steps.size() ? "" : steps.get(step);
	}
}
