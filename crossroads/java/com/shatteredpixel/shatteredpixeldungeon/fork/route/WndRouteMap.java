package com.shatteredpixel.shatteredpixeldungeon.fork.route;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.abyss.Abyss;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoLevel;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestLog;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNote;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.route.RouteMap.State;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.EelMother;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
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
import java.util.Collections;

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
	private static final int DONE    = 0xFF6F7A74; //the legend's box: each region fills its floors with its own color
	private static final int DARK    = 0xFF24262B;

	private static final String[] SPD_REGIONS = {"Sewers", "Prison", "Caves", "City", "Halls"};

	private final ArrayList<Node> nodes = new ArrayList<>();
	private final ArrayList<QuestNote> quests = QuestLog.all();
	private Component content;
	private float hereY = 0;
	private float mainX, altX, sideX;
	private int width;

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

	//the journal's way in: the map with one floor's details open, from where the hero can travel to it
	public static void show( int floor ){
		WndRouteMap map = new WndRouteMap();
		GameScene.show(map);
		for (Node n : map.nodes) if (n.floor == floor) map.pane.scrollTo(0, n.top() - map.pane.height() / 2);
		map.details(floor);
	}

	private ScrollPane pane;

	public WndRouteMap(){
		super();

		width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		int height = PixelScene.landscape() ? HEIGHT_L : HEIGHT_P;
		resize(width, height);

		IconTitle title = new IconTitle(Icons.get(Icons.STAIRS), Messages.get(RouteMap.class, "title"));
		title.setRect(0, 0, width, 0);
		add(title);

		mainX = Math.round(width * 0.5f);
		altX = Math.round(width * 0.79f);
		sideX = 14;

		content = new Component();
		float bottom = build(width);
		content.setSize(width, bottom);

		float legendTop = legend(width, height);

		pane = new ScrollPane(content){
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
			y = header(text("last"), null, amulet, y, width);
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
				zoneKnown ? Messages.get(ForkZones.class, "name_" + zone.id) : null, RouteMap.code(top, 0), y, width);
		if (zoneKnown) altTitle.hardlight(light(color(RouteMap.code(top, zone.branch))));

		if (zone != null) zoneLinks(zone, top, y);
		for (int i = 0; i < 5; i++){
			int main = RouteMap.code(top + i, 0);
			float rowY = y + i*ROW;
			linkUp(main, mainX, rowY);
			float x = sideX;
			ArrayList<Integer> here = new ArrayList<>();
			here.add(main);
			for (int b : new int[]{1, EchoLevel.BRANCH, com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel.BRANCH}){
				int side = RouteMap.code(top + i, b);
				if (RouteMap.visited(side)){
					line(x, rowY + NODE_H/2f, mainX, rowY + NODE_H/2f, true);
					node(side, x, rowY);
					here.add(side);
					x += 6; //two side places on the same floor
				}
			}
			node(main, mainX, rowY);
			beside(here, mainX, rowY, false, x == sideX ? 0 : x - 6 + NODE_W/2f);
		}
		if (zone != null){
			int row = RouteMap.first(zone) - top;
			for (int i = 0; i < 2; i++){
				int alt = RouteMap.code(RouteMap.first(zone) + i, zone.branch);
				node(alt, altX, y + (row + i)*ROW);
				beside(alt, altX, y + (row + i)*ROW, true, width);
			}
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
		y = header(text("region_" + k), null, top, y, width);
		for (int i = 0; i < 5; i++){
			linkUp(top + i, mainX, y);
			node(top + i, mainX, y);
			beside(top + i, mainX, y, false, 0);
			y += ROW;
		}
		return y;
	}

	//five floors to a row, as it has no end
	private float abyss( float y, int width ){
		int n = 0;
		for (int g : Dungeon.generatedLevels) if (Abyss.is(RouteMap.branch(g))) n = Math.max(n, Abyss.floor(RouteMap.depth(g)));
		if (n == 0) return y;
		y = header(text("abyss"), null, RouteMap.code(27, Abyss.BRANCH), y, width);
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

	private RenderedTextBlock altTitle;

	private float header( String left, String right, int floor, float y, int width ){
		RenderedTextBlock name = PixelScene.renderTextBlock(left, 6);
		name.hardlight(light(color(floor)));
		//beside the path, never over it
		name.setPos(1, y + 2);
		content.add(name);
		if (right != null){
			RenderedTextBlock alt = altTitle = PixelScene.renderTextBlock(right, 6);
			alt.setPos(width - alt.width() - 4, y + 2);
			content.add(alt);
		}
		return y + HEADER;
	}

	private void node( int floor, float cx, float y ){
		Node n = new Node(floor, cx, y, quests);
		nodes.add(n);
		content.add(n);
		if (n.here) hereY = y;
	}

	private void beside( int floor, float cx, float y, boolean right, float limit ){
		ArrayList<Integer> one = new ArrayList<>();
		one.add(floor);
		beside(one, cx, y, right, limit);
	}

	//the hero, bosses, people and alchemy pot of a floor, in a row on its outer side, clear of the lines between
	//both paths. When they don't all fit there is a "+2", and tapping the floor names everyone
	private void beside( ArrayList<Integer> floors, float cx, float y, boolean right, float limit ){
		ArrayList<Image> row = new ArrayList<>();
		for (int floor : floors) if (floor == RouteMap.here()) row.add(HeroSprite.avatar(Dungeon.hero));
		int fixed = row.size();
		for (int floor : floors){
			for (Mob boss : RouteLog.beaten(floor)) row.add(small(picture(boss)));
			Mob left = RouteLog.left(floor);
			if (left != null){
				Image shape = picture(left);
				shape.tint(0x80867C, 1f); //still alive: only its shape, in a grey that no boss has
				row.add(small(shape));
			}
		}
		for (int floor : floors) for (Mob who : RouteLog.people(floor)) row.add(small(picture(who)));
		for (int floor : floors) if (RouteLog.pot(floor)) row.add(small(Icons.get(Icons.ALCHEMY)));

		float x = right ? cx + NODE_W/2f + 2 : cx - NODE_W/2f - 2;
		for (int i = 0; i < row.size(); i++){
			Image img = row.get(i);
			float room = right ? limit - x : x - limit;
			//the last one can use the room that the count would need
			if (i >= fixed && room < img.width() + (i < row.size() - 1 ? 9 : 0)){
				RenderedTextBlock more = PixelScene.renderTextBlock("+" + (row.size() - i), 5);
				more.hardlight(0xB8BDB0);
				more.setPos(right ? x : x - more.width(), y + (NODE_H - more.height())/2f);
				PixelScene.align(more);
				content.add(more);
				return;
			}
			img.x = right ? x : x - img.width();
			img.y = y + (NODE_H - img.height())/2f;
			PixelScene.align(img);
			content.add(img);
			x += (img.width() + 1) * (right ? 1 : -1);
		}
	}

	public static Image picture( Mob mob ){
		CharSprite s = mob.sprite();
		s.idle();
		if (s instanceof EelMother.Sprite) ((EelMother.Sprite) s).surface();
		return new Image(s);
	}

	//about as tall as a floor's box, at a size where the art's pixels stay whole on the screen
	private static Image small( Image img ){
		float zoom = PixelScene.defaultZoom;
		float fit = Math.min(1f, Math.min((ROW - 4) / img.height, (ROW - 2) / img.width));
		fit = Math.min(fit, 0.75f);
		img.scale.set(Math.max(1, (int)Math.floor(fit * zoom)) / zoom);
		return img;
	}

	//--- the color of each region ---

	private static final int[] MAIN    = {0x5FA85A, 0x7F93B0, 0xA9794A, 0xC76B8A, 0xC43C32};
	private static final int[] REGIONS = {0xA39A62, 0x8A6250, 0x7CC4DC, 0x7FA08A, 0xD0605A};

	static int color( int floor ){
		int d = RouteMap.depth(floor), b = RouteMap.branch(floor);
		Zone z = ForkZones.ofBranch(b);
		if (z != null){
			switch (z){
				case CISTERNS:   return 0x3E9FC4;
				case QUARANTINE: return 0x9CB23A;
				case VOLCANIC:   return 0xE0653A;
				case COLD:       return 0xA8DCEC;
				case VEIL:       return 0x9A6BD0;
			}
		}
		if (Abyss.is(b)) return 0x7650B8;
		if (ForkRegions.isRegionBranch(b)) return REGIONS[ForkRegions.regionOf(b) - 1];
		if (b == EchoLevel.BRANCH || b == com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel.BRANCH) return 0x8C7FB8;
		return d >= 26 ? 0xE8E0C0 : MAIN[(d - 1) / 5];
	}

	private static int mix( int a, int b, float part ){
		int c = 0;
		for (int shift = 0; shift <= 16; shift += 8){
			c |= Math.round(((a >> shift) & 0xFF) * (1 - part) + ((b >> shift) & 0xFF) * part) << shift;
		}
		return c;
	}

	private static int light( int color ){
		return mix(color, 0xFFFFFF, 0.35f);
	}

	private static int dark( int color, float part ){
		return 0xFF000000 | mix(color, DARK & 0xFFFFFF, part);
	}

	//a floor on the map, edged in its region's color. Its state shows in more than its color: visited ones are
	//filled in, the ones left to explore have a question mark, and the ones further down are dim.
	//A gold mark on the corner means there is something left to do there
	private static class Node extends Component {

		final int floor;
		final boolean here;

		Node( int floor, float cx, float y, ArrayList<QuestNote> quests ){
			super();
			this.floor = floor;
			here = floor == RouteMap.here();
			State state = RouteMap.state(floor);

			int region = color(floor);
			int edge = here ? GOLD : state == State.AHEAD ? dark(region, 0.5f) : 0xFF000000 | region;
			this.x = Math.round(cx - NODE_W/2f);
			this.y = y;
			this.width = NODE_W;
			this.height = NODE_H;

			block(0, NODE_W, NODE_H, edge);
			block(here ? 2 : 1, NODE_W, NODE_H, state == State.VISITED ? dark(region, 0.55f) : DARK);

			BitmapText number = new BitmapText(RouteMap.shown(floor) + (state == State.PENDING ? "?" : ""), PixelScene.pixelFont);
			number.measure();
			number.hardlight(state == State.VISITED ? 0xFFFFFF : (state == State.PENDING ? PENDING : DIM) & 0xFFFFFF);
			number.x = this.x + (NODE_W - number.width())/2f;
			number.y = this.y + (NODE_H - number.baseLine())/2f;
			PixelScene.align(number);
			add(number);

			if (!RouteLog.unfinished(floor, quests).isEmpty()){
				block(NODE_W - 4, -2, 6, 6, DARK);
				block(NODE_W - 3, -1, 4, 4, GOLD);
			}
		}

		private void block( float left, float top, float w, float h, int color ){
			ColorBlock b = new ColorBlock(w, h, color);
			b.x = x + left;
			b.y = y + top;
			add(b);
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
		x = legendEntry(PENDING, pending, x + 5, y);
		legendEntry(GOLD, text("legend_todo"), x + 5, y);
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

	//the name of a floor's region or side area, also for the journal
	public static String place( int floor ){
		int d = RouteMap.depth(floor), b = RouteMap.branch(floor);
		Zone z = ForkZones.ofBranch(b);
		if (z != null) return RouteMap.state(floor) == State.AHEAD ? text("alternate") : Messages.get(ForkZones.class, "name_" + z.id);
		if (Abyss.is(b)) return text("abyss");
		if (b == EchoLevel.BRANCH) return text("echo");
		if (b == com.shatteredpixel.shatteredpixeldungeon.fork.temple.TempleLevel.BRANCH) return text(d % 5 == 0 ? "rival" : "temple");
		if (b == com.shatteredpixel.shatteredpixeldungeon.fork.rush.Rush.BRANCH) return text("rush");
		if (b == com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Workshop.BRANCH) return text("workshop");
		if (b == com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternNight.BRANCH) return text("lantern");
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

		list(s, "boss_beaten", names(RouteLog.beaten(floor)));
		Mob left = RouteLog.left(floor);
		if (left != null) list(s, "boss_left", names(new ArrayList<>(Collections.singletonList(left))));
		list(s, "met", names(RouteLog.people(floor)));
		list(s, "unfinished", RouteLog.unfinished(floor));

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

	private static ArrayList<String> names( ArrayList<Mob> mobs ){
		ArrayList<String> all = new ArrayList<>();
		for (Mob m : mobs) all.add(Messages.titleCase(m.name()));
		return all;
	}

	private static void list( StringBuilder s, String title, ArrayList<String> names ){
		if (names.isEmpty()) return;
		s.append("\n\n").append(text(title)).append(" ");
		for (int i = 0; i < names.size(); i++) s.append(i > 0 ? ", " : "").append("_").append(names.get(i)).append("_");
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
			protected String lockedReason( int index ) {
				return com.shatteredpixel.shatteredpixeldungeon.fork.ui.Locks.first(blocked, MapTravel.blocked(items.get(index)));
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
