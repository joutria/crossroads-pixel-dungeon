package com.shatteredpixel.shatteredpixeldungeon.fork.journal;

import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.StoryScene;
import com.shatteredpixel.shatteredpixeldungeon.fork.lore.Expedition;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestLog;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNote;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNote.Kind;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNote.State;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteLog;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteMap;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.WndRouteMap;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CustomNoteButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournalItem;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.TreeSet;

/**
 * The adventuring notes, in three lists: quests (what to do and where to go), floors (what is on each) and
 * the player's own notes. Only the list on show is built.
 */
public class NotesView extends Component {

	private enum Page { QUESTS, FLOORS, OWN, SCENES }

	//groups of quests, in the order they are shown
	private enum Group {
		HERE     ( 0x66DD66 ),
		PERSONAL ( Window.TITLE_COLOR ),
		READY    ( Window.TITLE_COLOR ),
		ACTIVE   ( Window.TITLE_COLOR ),
		OFFERED  ( Window.TITLE_COLOR ),
		CHALLENGE( 0xB8BDB0 ),
		SERVICE  ( 0xB8BDB0 ),
		OVER     ( 0xB8BDB0 );

		final int color;

		Group( int color ){
			this.color = color;
		}

		//long lists that aren't urgent start closed
		boolean folds(){
			return ordinal() >= CHALLENGE.ordinal();
		}
	}

	private static final int BAR = 15;
	static final int GO = 0x7FC8FF, HERE = 0x66DD66, DIM = 0x9A9F94;

	//kept while the game runs, so the journal opens as it was left
	private static Page page = Page.QUESTS;
	private static final EnumSet<Group> open = EnumSet.noneOf(Group.class);

	private final String titleText;
	private RenderedTextBlock title;
	private RedButton[] tabs;
	private ScrollPane pane;
	private Component content;
	private CustomNoteButton add;
	private final ArrayList<Row> rows = new ArrayList<>();

	public NotesView( String title ){
		super();
		titleText = title;
		build();
	}

	private void build(){
		title = PixelScene.renderTextBlock(titleText, 9);
		title.hardlight(Window.TITLE_COLOR);
		add(title);

		tabs = new RedButton[Page.values().length];
		for (final Page p : Page.values()){
			tabs[p.ordinal()] = new RedButton(text("page_" + p.name().toLowerCase(java.util.Locale.ROOT)), 7){
				@Override
				protected void onClick() {
					page = p;
					updateList();
				}
			};
			add(tabs[p.ordinal()]);
		}

		content = new Component();
		pane = new ScrollPane(content){
			@Override
			public void onClick( float x, float y ) {
				for (Row r : rows){
					if (r.inside(x, y) && r.tap()){
						Sample.INSTANCE.play(Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f);
						return;
					}
				}
			}
		};
		add(pane);

		add = new CustomNoteButton();
		add(add);
	}

	@Override
	public void layout() {
		super.layout();
		if (pane == null) return;
		title.setPos(x + (width - title.width()) / 2f, y + 1);
		PixelScene.align(title);
		add.setPos(right() - add.width() - 1, y);
		float top = y + 12;
		float w = (width - (tabs.length - 1)) / tabs.length;
		for (int i = 0; i < tabs.length; i++) tabs[i].setRect(x + i * (w + 1), top, w, BAR);
		pane.setRect(x, top + BAR + 2, width, y + height - top - BAR - 2);
		place();
	}

	//--- filling the list ---

	public void updateList(){
		float scroll = pane.content().camera.scroll.y;
		fill();
		place();
		pane.scrollTo(0, 0);
		//opening or closing a group keeps the player where they were
		if (last == page) pane.scrollTo(0, scroll);
		last = page;
	}

	private Page last;

	private void fill(){
		for (Row r : rows) r.destroy();
		content.clear();
		rows.clear();
		for (int i = 0; i < tabs.length; i++) tabs[i].textColor(i == page.ordinal() ? Window.TITLE_COLOR : 0xFFFFFF);
		add.visible = add.active = page == Page.OWN;
		switch (page){
			case QUESTS: quests(); break;
			case FLOORS: floors(); break;
			case OWN:    own(); break;
			case SCENES: scenes(); break;
		}
	}

	private void row( Row r ){
		content.add(r);
		rows.add(r);
	}

	private void place(){
		float top = 0;
		//the scroll bar goes on the right edge
		float w = width - 3;
		for (int i = 0; i < rows.size(); i++){
			Row r = rows.get(i);
			if (r instanceof Entry){
				//two to a line when their names fit
				float half = (w - 2) / 2f;
				if (i + 1 < rows.size() && rows.get(i + 1) instanceof Entry
						&& ((Entry) r).needs() <= half && ((Entry) rows.get(i + 1)).needs() <= half){
					r.setRect(0, top, half, 0);
					rows.get(++i).setRect(half + 2, top, half, 0);
					top += Math.max(r.height(), rows.get(i).height());
					continue;
				}
			}
			r.setRect(0, top, w, 0);
			top += r.height();
		}
		content.setSize(width, top + 2);
		pane.setRect(pane.left(), pane.top(), pane.width(), pane.height());
	}

	private void quests(){
		ArrayList<ArrayList<QuestNote>> groups = new ArrayList<>();
		for (Group g : Group.values()) groups.add(new ArrayList<>());
		for (QuestNote n : QuestLog.all()) groups.get(groupOf(n).ordinal()).add(n);

		boolean any = false;
		for (Group g : Group.values()) if (!g.folds() && !groups.get(g.ordinal()).isEmpty()) any = true;
		if (!any) row(new Line(text("no_quests")));
		for (final Group g : Group.values()){
			ArrayList<QuestNote> list = groups.get(g.ordinal());
			if (list.isEmpty()) continue;
			//the closest floor first
			if (g != Group.OVER) Collections.sort(list, (a, b) -> away(a) - away(b));
			boolean closed = g.folds() && !open.contains(g);
			String name = text("group_" + g.name().toLowerCase(java.util.Locale.ROOT));
			row(new Header(name + " (" + list.size() + ")", g.color, g.folds() ? (closed ? "+" : "-") : ""){
				@Override
				boolean tap() {
					if (!g.folds()) return false;
					if (!open.remove(g)) open.add(g);
					updateList();
					return true;
				}
			});
			if (!closed) for (QuestNote n : list) row(new QuestRow(n));
		}
	}

	private static Group groupOf( QuestNote n ){
		if (n.over()) return Group.OVER;
		if (n.kind == Kind.SERVICE) return Group.SERVICE;
		if (n.floor == RouteMap.here()) return Group.HERE;
		if (n.kind == Kind.PERSONAL) return Group.PERSONAL;
		if (n.kind == Kind.CHALLENGE) return Group.CHALLENGE;
		if (n.state == State.READY) return Group.READY;
		return n.state == State.OFFERED ? Group.OFFERED : Group.ACTIVE;
	}

	private static int away( QuestNote n ){
		return n.floor == QuestNote.ANYWHERE ? 1000 : Math.abs(RouteMap.shown(n.floor) - RouteMap.shown(RouteMap.here()));
	}

	private void floors(){
		//notes use the same numbers as the route map: depth + 1000 * branch
		TreeSet<Integer> all = new TreeSet<>((a, b) -> {
			int byNumber = RouteMap.shown(b) - RouteMap.shown(a);
			return byNumber != 0 ? byNumber : a - b;
		});
		all.addAll(Dungeon.generatedLevels);
		all.add(RouteMap.here());
		for (Notes.LandmarkRecord r : Notes.getRecords(Notes.LandmarkRecord.class)) all.add(r.depth());

		//the floor the hero is on goes first
		floor(RouteMap.here(), true);
		for (int f : all) if (f != RouteMap.here()) floor(f, false);
	}

	private void floor( final int floor, boolean here ){
		ArrayList<Entry> found = new ArrayList<>();
		for (final Notes.LandmarkRecord r : Notes.getRecords(Notes.LandmarkRecord.class)){
			if (r.depth() == floor) found.add(new Entry(r.icon(), Messages.titleCase(r.title())){
				@Override
				boolean tap() {
					GameScene.show(new WndJournalItem(r.icon(), name, r.desc()));
					return true;
				}
			});
		}
		for (final Mob m : RouteLog.people(floor)){
			if (m.landmark() != null) continue; //has a note of its own
			found.add(new Entry(WndRouteMap.picture(m), Messages.titleCase(m.name())){
				@Override
				boolean tap() {
					GameScene.show(new WndJournalItem(WndRouteMap.picture(m), name, m.description()));
					return true;
				}
			});
		}
		for (final Notes.KeyRecord r : Notes.getRecords(Notes.KeyRecord.class)){
			if (!r.isFor(RouteMap.depth(floor), RouteMap.branch(floor))) continue;
			String name = Messages.titleCase(r.title()) + (r.quantity() > 1 ? " x" + r.quantity() : "");
			found.add(new Entry(r.icon(), name){
				@Override
				boolean tap() {
					GameScene.show(new WndJournalItem(r.icon(), name, r.desc()));
					return true;
				}
			});
		}
		if (found.isEmpty() && !here) return;

		final boolean map = RouteMap.on();
		row(new Header(floorName(floor) + (here ? " " + text("you_are_here") : ""), here ? HERE : Window.TITLE_COLOR, map ? ">" : ""){
			@Override
			boolean tap() {
				if (!map) return false;
				WndRouteMap.show(floor);
				return true;
			}
		});
		if (found.isEmpty()) row(new Line(text("nothing_here")));
		for (Entry e : found) row(e);
	}

	private void own(){
		ArrayList<Notes.CustomRecord> all = Notes.getRecords(Notes.CustomRecord.class);
		row(new Line(Messages.get(NotesView.class, "own_desc", all.size(), Notes.customRecordLimit())));
		for (final Notes.CustomRecord r : all){
			String first = r.desc();
			row(new NoteRow(r.icon(), r.title(), first, "", 0){
				@Override
				boolean tap() {
					GameScene.show(new CustomNoteButton.CustomNoteWindow(r, (Window) NotesView.this.window()));
					return true;
				}
			});
		}
	}

	//what this run has been through, to watch it again
	private void scenes(){
		row(new Line(text("scenes_desc")));
		ArrayList<StoryScene> seen = StoryScene.seen();
		for (final StoryScene s : seen){
			row(new NoteRow(s.icon(), s.title(), s.about(), text("scene_watch"), GO){
				@Override
				boolean tap() {
					s.replay();
					return true;
				}
			});
		}
		int missing = StoryScene.values().length - seen.size();
		if (missing > 0) row(new Line(Messages.get(NotesView.class, "scenes_missing", missing)));
		expedition();
	}

	//the surveyor's log, kept across runs like SPD's lore pages
	private void expedition(){
		if (!Expedition.shown()) return;
		int total = Expedition.pages().size(), found = Expedition.foundCount();
		row(new Header(text("log_title") + " (" + found + "/" + total + ")", Window.TITLE_COLOR, ""));
		if (found == 0){
			row(new Line(text("log_none")));
			return;
		}
		TreeSet<String> have = Expedition.found();
		for (final String p : Expedition.pages()){
			if (!have.contains(p)) continue;
			final String name = Expedition.title(p);
			row(new Entry(new ItemSprite(Expedition.image(p)), name){
				@Override
				boolean tap() {
					GameScene.show(new WndJournalItem(new ItemSprite(Expedition.image(p)), name, Expedition.text(p)));
					return true;
				}
			});
		}
		if (found < total) row(new Line(Messages.get(NotesView.class, "log_missing", total - found)));
	}

	//the journal around this view, which the note's window goes back to
	private Object window(){
		com.watabou.noosa.Group g = parent;
		while (g != null && !(g instanceof Window)) g = g.parent;
		return g;
	}

	//--- texts shared with the quest's window ---

	static String text( String key ){
		return Messages.get(NotesView.class, key);
	}

	static String floorName( int floor ){
		return Messages.get(RouteMap.class, "floor", RouteMap.shown(floor), WndRouteMap.place(floor));
	}

	//where to go for the next step, from where the hero is
	static String where( QuestNote n ){
		if (n.over()) return "";
		if (n.floor == QuestNote.ANYWHERE) return n.hint;
		if (n.floor == RouteMap.here()) return text("where_here");
		int away = RouteMap.shown(n.floor) - RouteMap.shown(RouteMap.here());
		String side = away == 0 ? text("where_same") : Messages.get(NotesView.class,
				away > 0 ? (away == 1 ? "where_down_1" : "where_down") : (away == -1 ? "where_up_1" : "where_up"), Math.abs(away));
		return floorName(n.floor) + " (" + side + ")";
	}

	//--- rows ---

	private static class Row extends Component {
		boolean tap(){
			return false;
		}
	}

	private static class Header extends Row {

		private final RenderedTextBlock label, sign;
		private final ColorBlock line;

		Header( String text, int color, String mark ){
			super();
			line = new ColorBlock(1, 1, 0xFF000000 | color);
			line.alpha(0.5f);
			add(line);
			label = PixelScene.renderTextBlock(text, 7);
			label.hardlight(color);
			add(label);
			sign = PixelScene.renderTextBlock(mark, 7);
			sign.hardlight(color);
			add(sign);
		}

		@Override
		protected void layout() {
			label.maxWidth((int)(width - 12));
			label.setPos(x + 1, y + 5);
			PixelScene.align(label);
			sign.setPos(x + width - sign.width() - 3, y + 5);
			PixelScene.align(sign);
			height = label.height() + 9;
			line.size(width, 1);
			line.x = x;
			line.y = y + height - 2;
			PixelScene.align(line);
		}
	}

	private static class Line extends Row {

		private final RenderedTextBlock label;

		Line( String text ){
			super();
			label = PixelScene.renderTextBlock(text, 6);
			label.hardlight(DIM);
			add(label);
		}

		@Override
		protected void layout() {
			label.maxWidth((int) width - 2);
			label.setPos(x + 1, y + 3);
			PixelScene.align(label);
			height = label.height() + 6;
		}
	}

	private static final int ICON = 16;

	//at most as big as its box, without enlarging anything
	private static void fit( Image icon ){
		float scale = Math.min(1f, Math.min(ICON / icon.width(), ICON / icon.height()));
		if (scale < 1f) icon.scale.set(scale);
	}

	//an icon with its name, for the floors
	private static class Entry extends Row {

		final String name;
		private final Image icon;
		private final RenderedTextBlock label;
		private final float full;

		Entry( Image icon, String name ){
			super();
			this.name = name;
			this.icon = icon;
			fit(icon);
			add(icon);
			label = PixelScene.renderTextBlock(name, 6);
			full = label.width();
			add(label);
		}

		float needs(){
			return ICON + 4 + full;
		}

		@Override
		protected void layout() {
			height = ICON + 2;
			icon.x = x + (ICON - icon.width()) / 2f + 1;
			icon.y = y + (height - icon.height()) / 2f;
			PixelScene.align(icon);
			label.maxWidth((int)(width - ICON - 4));
			label.setPos(x + ICON + 4, y + (height - label.height()) / 2f);
			PixelScene.align(label);
		}
	}

	//an icon, a title, what it says and where to go
	private static class NoteRow extends Row {

		private final Image icon;
		private final RenderedTextBlock title, body, where;
		private final ColorBlock line;

		NoteRow( Image icon, String titleText, String bodyText, String whereText, int whereColor ){
			super();
			this.icon = icon;
			fit(icon);
			add(icon);
			title = PixelScene.renderTextBlock(titleText, 7);
			add(title);
			body = PixelScene.renderTextBlock(bodyText, 6);
			add(body);
			where = PixelScene.renderTextBlock(whereText, 6);
			if (!whereText.isEmpty()) where.hardlight(whereColor);
			add(where);
			line = new ColorBlock(1, 1, 0xFF3A3D38);
			add(line);
		}

		void dim(){
			icon.alpha(0.5f);
			title.hardlight(DIM);
		}

		@Override
		protected void layout() {
			float left = x + ICON + 4;
			float top = y + 3;
			icon.x = x + (ICON - icon.width()) / 2f + 1;
			icon.y = top;
			PixelScene.align(icon);
			for (RenderedTextBlock t : new RenderedTextBlock[]{title, body, where}){
				if (t.text().isEmpty()) continue;
				t.maxWidth((int)(x + width - left));
				t.setPos(left, top);
				PixelScene.align(t);
				top = t.bottom() + 2;
			}
			height = Math.max(top - y + 1, ICON + 5);
			line.size(width, 1);
			line.x = x;
			line.y = y + height - 1;
			PixelScene.align(line);
		}
	}

	private static class QuestRow extends NoteRow {

		private final QuestNote note;

		QuestRow( QuestNote note ){
			super(note.icon(), note.title, body(note), where(note), note.floor == RouteMap.here() ? HERE : GO);
			this.note = note;
			if (note.over()) dim();
		}

		private static String body( QuestNote n ){
			if (n.state == State.FAILED) return text("failed");
			return n.kind == Kind.SERVICE ? n.about : n.todo();
		}

		@Override
		boolean tap() {
			GameScene.show(new WndQuestNote(note));
			return true;
		}
	}
}
