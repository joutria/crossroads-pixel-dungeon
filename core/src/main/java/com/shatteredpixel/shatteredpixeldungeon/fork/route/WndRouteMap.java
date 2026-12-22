package com.shatteredpixel.shatteredpixeldungeon.fork.route;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.fork.abyss.Abyss;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteMap.State;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/**
 * The route map: the normal path down the middle, the alternate paths beside it, with the stairs taken in gold.
 * Tap a floor for its details, or to travel back to it (MapTravel).
 */
public class WndRouteMap extends Window {

	private static final int WIDTH_P = 126, HEIGHT_P = 180;
	private static final int WIDTH_L = 160, HEIGHT_L = 130;

	private static final int ROW = 18, HEADER = 16;
	private static final int NODE_W = 22, NODE_H = 12;

	private static final int GOLD    = 0xFFFFD24A; //the stairs taken, and where the hero is
	private static final int PENDING = 0xFFFF9A3C;
	private static final int DIM     = 0xFF7B8073;
	private static final int DONE    = 0xFF3F7D5A;
	private static final int DARK    = 0xFF24262B;

	private static final String[] SPD_REGIONS = {"Sewers", "Prison", "Caves", "City", "Halls"};

	private final ArrayList<Node> nodes = new ArrayList<>();
	private Component content;
	private float hereY = 0;
	private float mainX, altX, sideX;

	//the game menu's way in
	public static RedButton menuButton( final Window menu ){
		RedButton btn = new RedButton( Messages.get(RouteMap.class, "title") ){
			@Override
			protected void onClick() {
				menu.hide();
				GameScene.show(new WndRouteMap());
			}
		};
		btn.icon(Icons.get(Icons.STAIRS));
		return btn;
	}

	public WndRouteMap(){
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		int height = PixelScene.landscape() ? HEIGHT_L : HEIGHT_P;
		resize(width, height);

		IconTitle title = new IconTitle(Icons.get(Icons.STAIRS), Messages.get(RouteMap.class, "title"));
		title.setRect(0, 0, width, 0);
		add(title);

		mainX = Math.round(width * 0.36f);
		altX = Math.round(width * 0.78f);
		sideX = 14;

		content = new Component();
		float bottom = build(width);
		content.setSize(width, bottom);

		float legendTop = legend(width, height);

		ScrollPane pane = new ScrollPane(content){
			@Override
			public void onClick( float x, float y ) {
				for (Node n : nodes){
					if (n.hit(x, y)){
						Sample.INSTANCE.play(Assets.Sounds.CLICK);
						details(n.floor);
						return;
					}
				}
			}
		};
		add(pane);
		float top = title.bottom() + 2;
		pane.setRect(0, top, width, legendTop - 2 - top);
		pane.scrollTo(0, hereY - pane.height() / 2);
	}

	//--- the map ---

	private float build( int width ){
		float y = 0;
		for (int r = 1; r <= 5; r++){
			y = mainRegion(r, y, width);
			if (ForkRegions.on()) y = newRegion(r, y, width);
		}
		int amulet = RouteMap.code(26, 0);
		if (RouteMap.visited(amulet)){
			y = header(text("last"), null, 0, y, width);
			linkUp(amulet, mainX, y);
			node(amulet, mainX, y);
			y += ROW;
		}
		return abyss(y, width);
	}

	//one of SPD's regions, with its alternate path and any quest areas visited from it
	private float mainRegion( int r, float y, int width ){
		int top = 5*r - 4;
		Zone zone = null;
		for (Zone z : Zone.values()) if (z.bossDepth() == 5*r && RouteMap.inRun(z)) zone = z;
		boolean seen = false;
		for (int d = top; d < top + 5; d++) if (RouteMap.visited(RouteMap.code(d, 0))) seen = true;
		if (zone != null && RouteMap.visited(RouteMap.code(RouteMap.first(zone), zone.branch))) seen = true;
		if (!seen) return y;

		boolean zoneKnown = zone != null
				&& RouteMap.state(RouteMap.code(RouteMap.first(zone), zone.branch)) != State.AHEAD;
		y = header(Document.INTROS.pageTitle(SPD_REGIONS[r - 1]),
				zoneKnown ? Messages.get(ForkZones.class, "name_" + zone.id) : null, 0, y, width);

		if (zone != null) zoneLinks(zone, top, y);
		for (int i = 0; i < 5; i++){
			int main = RouteMap.code(top + i, 0);
			float rowY = y + i*ROW;
			linkUp(main, mainX, rowY);
			float x = sideX;
			for (int b : new int[]{1, EchoLevel.BRANCH, com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel.BRANCH}){
				int side = RouteMap.code(top + i, b);
				if (RouteMap.visited(side)){
					line(x, rowY + NODE_H/2f, mainX, rowY + NODE_H/2f, true);
					node(side, x, rowY);
					x += 6; //two side places on the same floor
				}
			}
			node(main, mainX, rowY);
		}
		if (zone != null){
			int row = RouteMap.first(zone) - top;
			node(RouteMap.code(RouteMap.first(zone), zone.branch), altX, y + row*ROW);
			node(RouteMap.code(RouteMap.first(zone) + 1, zone.branch), altX, y + (row + 1)*ROW);
		}
		return y + 5*ROW;
	}

	//the alternate path's stairs: in from its door, down its two floors, out to the boss floor,
	//and across from its first floor to the next normal one
	private void zoneLinks( Zone zone, int top, float y ){
		int door = RouteMap.code(RouteMap.door(zone), 0);
		int first = RouteMap.code(RouteMap.first(zone), zone.branch), second = first + 1;
		int next = RouteMap.code(RouteMap.first(zone) + 1, 0), out = next + 1;
		float half = NODE_H/2f;
		float yDoor = y + (RouteMap.depth(door) - top)*ROW + half;
		float yFirst = y + (RouteMap.depth(first) - top)*ROW + half;
		float yNext = yFirst + ROW, yOut = yNext + ROW;
		float midX = Math.round((mainX + altX) / 2);

		//the ones not taken go first, so the gold is always on top
		for (int pass = 0; pass < 2; pass++){
			boolean gold = pass == 1;
			if (RouteMap.taken(first, next) == gold){
				line(altX, yFirst + 3, midX, yFirst + 3, gold);
				line(midX, yFirst + 3, midX, yNext, gold);
				line(midX, yNext, mainX, yNext, gold);
			}
			if (RouteMap.taken(door, first) == gold){
				line(mainX, yDoor, altX, yDoor, gold);
				line(altX, yDoor, altX, yFirst, gold);
			}
			if (RouteMap.taken(first, second) == gold) line(altX, yFirst, altX, yNext, gold);
			if (RouteMap.taken(second, out) == gold){
				line(altX, yNext, altX, yOut, gold);
				line(altX, yOut, mainX, yOut, gold);
			}
		}
	}

	private float newRegion( int k, float y, int width ){
		int top = RouteMap.code(ForkRegions.firstDepth(k), ForkRegions.branchOf(k));
		boolean seen = false;
		for (int i = 0; i < 5; i++) if (RouteMap.visited(top + i)) seen = true;
		if (!seen) return y;
		y = header(text("region_" + k), null, 0, y, width);
		for (int i = 0; i < 5; i++){
			linkUp(top + i, mainX, y);
			node(top + i, mainX, y);
			y += ROW;
		}
		return y;
	}

	//five floors to a row, as it has no end
	private float abyss( float y, int width ){
		int n = 0;
		for (int g : Dungeon.generatedLevels) if (Abyss.is(RouteMap.branch(g))) n = Math.max(n, Abyss.floor(RouteMap.depth(g)));
		if (n == 0) return y;
		y = header(text("abyss"), null, 0, y, width);
		float gap = (width - 2*sideX) / 4f;
		for (int i = 0; i < n; i++){
			int floor = RouteMap.code(27 + i, Abyss.BRANCH);
			float x = Math.round(sideX + (i % 5) * gap);
			float rowY = y + (i / 5)*ROW;
			if (i % 5 > 0) line(x - gap + NODE_W/2f + 1, rowY + NODE_H/2f, x - NODE_W/2f - 1, rowY + NODE_H/2f, RouteMap.taken(floor, floor - 1));
			node(floor, x, rowY);
		}
		return y + ((n + 4) / 5)*ROW;
	}

	//the straight line to the floor above in the same column
	private void linkUp( int floor, float x, float y ){
		for (int up : RouteMap.above(floor)){
			if (ForkZones.ofBranch(RouteMap.branch(up)) != null || !shown(up)) continue;
			boolean title = RouteMap.branch(up) != RouteMap.branch(floor);
			boolean gold = RouteMap.taken(up, floor);
			if (title){
				//broken where the title goes
				line(x, y - HEADER - ROW + NODE_H, x, y - HEADER, gold);
				line(x, y - 4, x, y, gold);
			} else {
				line(x, y - ROW + NODE_H, x, y, gold);
			}
		}
	}

	private boolean shown( int floor ){
		for (Node n : nodes) if (n.floor == floor) return true;
		return false;
	}

	private void line( float x1, float y1, float x2, float y2, boolean gold ){
		float w = gold ? 2 : 1;
		float left = Math.min(x1, x2) - w/2, top = Math.min(y1, y2) - w/2;
		ColorBlock b = new ColorBlock(Math.abs(x1 - x2) + w, Math.abs(y1 - y2) + w, gold ? GOLD : DIM);
		b.x = left;
		b.y = top;
		content.add(b);
	}

	private float header( String left, String right, float x, float y, int width ){
		RenderedTextBlock name = PixelScene.renderTextBlock(left, 6);
		name.hardlight(TITLE_COLOR);
		//beside the path, never over it
		name.setPos(x + 1, y + 2);
		content.add(name);
		if (right != null){
			RenderedTextBlock alt = PixelScene.renderTextBlock(right, 6);
			alt.hardlight(0x9AC8FF);
			alt.setPos(width - alt.width() - 4, y + 2);
			content.add(alt);
		}
		return y + HEADER;
	}

	private void node( int floor, float cx, float y ){
		Node n = new Node(floor, cx, y);
		nodes.add(n);
		content.add(n);
		if (n.here){
			hereY = y;
			Image hero = HeroSprite.avatar(Dungeon.hero);
			//on the outer side, clear of the lines between both paths
			boolean right = cx != mainX;
			hero.x = right ? cx + NODE_W/2f + 1 : cx - NODE_W/2f - hero.width() - 1;
			hero.y = y + (NODE_H - hero.height())/2f;
			PixelScene.align(hero);
			content.add(hero);
		}
	}

	//a floor on the map. Its state shows in more than its color: visited ones are filled in,
	//the ones left to explore have a question mark, and the ones further down are dim
	private static class Node extends Component {

		final int floor;
		final boolean here;

		Node( int floor, float cx, float y ){
			super();
			this.floor = floor;
			here = floor == RouteMap.here();
			State state = RouteMap.state(floor);

			int edge = here ? GOLD : state == State.VISITED ? 0xFF8FD0A8 : state == State.PENDING ? PENDING : DIM;
			this.x = Math.round(cx - NODE_W/2f);
			this.y = y;
			this.width = NODE_W;
			this.height = NODE_H;

			block(0, NODE_W, NODE_H, edge);
			block(here ? 2 : 1, NODE_W, NODE_H, state == State.VISITED ? DONE : DARK);

			BitmapText number = new BitmapText(RouteMap.shown(floor) + (state == State.PENDING ? "?" : ""), PixelScene.pixelFont);
			number.measure();
			number.hardlight(state == State.VISITED ? 0xFFFFFF : edge & 0xFFFFFF);
			number.x = this.x + (NODE_W - number.width())/2f;
			number.y = this.y + (NODE_H - number.baseLine())/2f;
			PixelScene.align(number);
			add(number);
		}

		private void block( float inset, float w, float h, int color ){
			ColorBlock b = new ColorBlock(w - 2*inset, h - 2*inset, color);
			b.x = x + inset;
			b.y = y + inset;
			add(b);
		}

		//rows are a bit taller than the boxes, and so is what you can tap
		boolean hit( float px, float py ){
			return px >= x - 6 && px <= x + NODE_W + 6 && py >= y - 3 && py < y + ROW - 3;
		}
	}

	//--- what the colors mean ---

	private float legend( int width, int height ){
		RenderedTextBlock tip = PixelScene.renderTextBlock(text("tip"), 5);
		tip.maxWidth(width);
		tip.setPos(0, height - tip.height());
		add(tip);

		String visited = Messages.get(RouteMap.class, "legend_visited", RouteMap.count(State.VISITED));
		String pending = Messages.get(RouteMap.class, "legend_pending", RouteMap.count(State.PENDING));
		float y = tip.top() - 9;
		float x = legendEntry(DONE, visited, 0, y);
		legendEntry(PENDING, pending, x + 6, y);
		return y;
	}

	private float legendEntry( int color, String label, float x, float y ){
		ColorBlock box = new ColorBlock(5, 5, color);
		box.x = x;
		box.y = y;
		add(box);
		RenderedTextBlock t = PixelScene.renderTextBlock(label, 6);
		t.setPos(x + 7, y);
		add(t);
		return t.right();
	}

	//--- one floor ---

	private static String text( String key ){
		return Messages.get(RouteMap.class, key);
	}

	private static String place( int floor ){
		int d = RouteMap.depth(floor), b = RouteMap.branch(floor);
		Zone z = ForkZones.ofBranch(b);
		if (z != null) return RouteMap.state(floor) == State.AHEAD ? text("alternate") : Messages.get(ForkZones.class, "name_" + z.id);
		if (Abyss.is(b)) return text("abyss");
		if (b == EchoLevel.BRANCH) return text("echo");
		if (b == com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel.BRANCH) return text(d % 5 == 0 ? "rival" : "temple");
		if (b == com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush.BRANCH) return text("rush");
		if (b == 1) return text(d <= 15 ? "mine" : "vault");
		if (ForkRegions.isRegionBranch(b)) return text("region_" + ForkRegions.regionOf(b));
		if (d >= 26) return text("last");
		return Document.INTROS.pageTitle(SPD_REGIONS[(d - 1) / 5]);
	}

	private static String describe( int floor ){
		StringBuilder s = new StringBuilder();
		int d = RouteMap.depth(floor), b = RouteMap.branch(floor);
		Zone zone = ForkZones.ofBranch(b);
		boolean here = floor == RouteMap.here();

		switch (RouteMap.state(floor)){
			case VISITED:
				s.append(text(here ? "here" : "visited"));
				if (b == 0 && Statistics.floorsExplored.containsKey(d) && !here){
					s.append(" ").append(text(Statistics.floorsExplored.get(d) >= 1f ? "explored" : "unexplored"));
				}
				break;
			case PENDING:
				s.append(text("pending")).append("\n\n");
				if (zone == null){
					s.append(text("way_main"));
				} else if (zone.taken()){
					s.append(text("way_open"));
				} else {
					s.append(Messages.get(RouteMap.class, "way_alt", RouteMap.shown(RouteMap.code(RouteMap.door(zone), 0)))).append(" ")
							.append(Messages.get(ForkZones.class, "hint_" + zone.lock.name().toLowerCase(java.util.Locale.ROOT)));
				}
				break;
			default:
				s.append(text("ahead"));
		}

		if (here && Dungeon.level.feeling != Level.Feeling.NONE){
			s.append("\n\n_").append(Messages.titleCase(Dungeon.level.feeling.title())).append("_\n").append(Dungeon.level.feeling.desc());
		}

		//the alternate floors share their number with the normal ones, and so do their notes: only keys know their path
		if (RouteMap.visited(floor)){
			StringBuilder notes = new StringBuilder();
			for (Notes.Record rec : Notes.getRecords(ForkRegions.noteDepth(d, b))){
				if (zone != null || b == 1 || b == EchoLevel.BRANCH || b == com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel.BRANCH) break;
				if (rec instanceof Notes.KeyRecord) continue;
				notes.append("\n_-_ ").append(Messages.titleCase(rec.title()));
			}
			for (Notes.KeyRecord rec : Notes.getRecords(Notes.KeyRecord.class)){
				if (rec.isFor(d, b)) notes.append("\n_-_ ").append(Messages.titleCase(rec.title()));
			}
			if (notes.length() > 0) s.append("\n\n").append(text("notes")).append(notes);
		}
		return s.toString();
	}

	private void details( final int floor ){
		String body = describe(floor);
		final ArrayList<Item> items = new ArrayList<>();
		final String blocked = MapTravel.blocked();
		if (MapTravel.canArrive(floor)){
			items.addAll(MapTravel.items());
			if (items.isEmpty()){
				body += "\n\n" + text("travel_none");
			} else if (blocked != null){
				body += "\n\n" + blocked;
			} else {
				body += "\n\n" + text("travel");
				for (Item i : items) if (MapTravel.blocked(i) != null) body += "\n" + MapTravel.blocked(i);
			}
		}
		String[] options = new String[items.size()];
		for (int i = 0; i < options.length; i++){
			options[i] = Messages.get(RouteMap.class, "travel_with", Messages.titleCase(items.get(i).name()), items.get(i).quantity());
		}
		ShatteredPixelDungeon.scene().addToFront(new WndOptions(Icons.get(Icons.STAIRS),
				Messages.get(RouteMap.class, "floor", RouteMap.shown(floor), place(floor)), body, options){
			@Override
			protected boolean enabled( int index ) {
				return blocked == null && MapTravel.blocked(items.get(index)) == null;
			}

			@Override
			protected boolean hasIcon( int index ) {
				return true;
			}

			@Override
			protected Image getIcon( int index ) {
				return new ItemSprite(items.get(index));
			}

			@Override
			protected void onSelect( int index ) {
				if (MapTravel.go(floor, items.get(index))) WndRouteMap.this.hide();
			}
		});
	}
}
