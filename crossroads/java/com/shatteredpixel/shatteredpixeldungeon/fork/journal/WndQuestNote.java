package com.shatteredpixel.shatteredpixeldungeon.fork.journal;

import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNote;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteMap;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.WndRouteMap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.Image;

/**
 * One quest of the journal: what it is about, all its steps with the current one marked, and where to go.
 */
public class WndQuestNote extends Window {

	private static final int WIDTH_P = 120, WIDTH_L = 160, GAP = 4;

	private final int width;
	private float top;

	public WndQuestNote( final QuestNote note ){
		super();
		width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(note.icon(), note.title);
		title.setRect(0, 0, width, 0);
		add(title);
		top = title.bottom() + GAP;

		if (!note.giver.isEmpty()) line(Messages.get(NotesView.class, "giver", note.giver), NotesView.DIM);
		if (!note.about.isEmpty()) line(note.about, 0xFFFFFF);

		if (!note.steps.isEmpty() && note.kind != QuestNote.Kind.SERVICE){
			top += 2;
			line(NotesView.text("steps"), TITLE_COLOR);
			for (int i = 0; i < note.steps.size(); i++) step(note, i);
			top += 2;
		}

		if (note.state == QuestNote.State.DONE) line(NotesView.text("done"), NotesView.HERE);
		//what it gives, and once won, where it went: a prize can have another name than its quest
		if (!note.prize.isEmpty() && note.state != QuestNote.State.FAILED){
			line(note.prize, note.state == QuestNote.State.DONE ? 0xFFFFFF : NotesView.DIM);
		}
		if (note.state == QuestNote.State.FAILED) line(NotesView.text("failed"), 0xFF8866);

		String where = NotesView.where(note);
		if (!where.isEmpty()) line(Messages.get(NotesView.class, "go_to", where), note.floor == RouteMap.here() ? NotesView.HERE : NotesView.GO);
		if (note.began != QuestNote.ANYWHERE && (note.over() || note.began != note.floor)){
			line(Messages.get(NotesView.class, "began", NotesView.floorName(note.began)), NotesView.DIM);
		}

		if (!note.over() && note.floor != QuestNote.ANYWHERE && RouteMap.on()){
			RedButton map = new RedButton(NotesView.text("see_map")){
				@Override
				protected void onClick() {
					hide();
					WndRouteMap.show(note.floor);
				}
			};
			map.icon(Icons.get(Icons.STAIRS));
			map.setRect(0, top, width, 18);
			add(map);
			top = map.bottom() + GAP;
		}
		resize(width, (int) Math.ceil(top - GAP));
	}

	private void line( String text, int color ){
		RenderedTextBlock t = PixelScene.renderTextBlock(text, 6);
		t.maxWidth(width);
		if (color != 0xFFFFFF) t.hardlight(color);
		t.setPos(0, top);
		add(t);
		top = t.bottom() + GAP;
	}

	//a ticked box for the ones done, an empty one for the rest, and the current one in white
	private void step( QuestNote note, int i ){
		boolean done = note.state == QuestNote.State.DONE || i < note.step;
		boolean now = !note.over() && i == note.step;
		Image box = Icons.get(done ? Icons.CHECKED : Icons.UNCHECKED);
		box.scale.set(0.5f);
		box.x = 1;
		box.y = top;
		PixelScene.align(box);
		if (!now) box.alpha(0.6f);
		add(box);
		RenderedTextBlock t = PixelScene.renderTextBlock(note.steps.get(i), 6);
		t.maxWidth(width - 10);
		if (!now) t.hardlight(NotesView.DIM);
		t.setPos(10, top);
		add(t);
		top = Math.max(t.bottom(), box.y + box.height()) + 3;
	}
}
