package com.shatteredpixel.shatteredpixeldungeon.fork.badges;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.effects.BadgeBanner;
import com.shatteredpixel.shatteredpixeldungeon.fork.badges.SkyMap.Constellation;
import com.shatteredpixel.shatteredpixeldungeon.fork.badges.SkyMap.Star;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBadge;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.input.ScrollEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ScrollArea;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.GameMath;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Signal;

import java.util.ArrayList;

/**
 * Every badge as a star of a big sky, joined in constellations (see {@link SkyMap}). Drag to move, pinch or use the
 * wheel to zoom, tap a star to read it. The arrows on top go from one constellation to the next, and the magnifier
 * shows the whole sky, where tapping a constellation goes to it.
 *
 * The lines, the names' background and the faraway stars are drawn once into a single texture, so moving
 * around only costs the badges in sight.
 */
public class BadgeSky extends Component {

	private static final int BAR = 16;
	private static final float TOUCH = 12;
	private static final int SKY = 0x0B1026;
	private static final int W = SkyMap.COLS * SkyMap.CELL_W, H = SkyMap.ROWS * SkyMap.CELL_H;

	//the badge to open the sky at: the last one earned. Without it, where the player left it
	private static Badges.Badge last;
	private static Constellation at = Constellation.THRESHOLD;

	//Badges.displayBadge
	public static void earned( Badges.Badge badge ){
		last = badge;
	}

	private IconButton prev, next, whole;
	private RenderedTextBlock name;
	private ColorBlock back;
	private Component sky;
	private Camera cam;
	private Mover mover;
	private Signal.Listener<KeyEvent> keys;

	private String texture;
	private final ArrayList<Image> icons = new ArrayList<>();
	private final ArrayList<Star> iconStars = new ArrayList<>();
	private final ArrayList<RenderedTextBlock> labels = new ArrayList<>();
	private boolean built = false;

	//where the view is heading, or null
	private PointF goal;

	@Override
	protected void createChildren(){
		back = new ColorBlock(1, 1, 0xFF000000 | SKY);
		add(back);

		mover = new Mover();
		add(mover);

		sky = new Component();
		add(sky);
		cam = new Camera(0, 0, 1, 1, PixelScene.defaultZoom);
		Camera.add(cam);
		sky.camera = cam;

		prev = new IconButton(arrow(-90)){
			@Override
			protected void onClick(){
				step(-1);
			}
			@Override
			protected String hoverText(){
				return txt("prev");
			}
		};
		add(prev);
		next = new IconButton(arrow(90)){
			@Override
			protected void onClick(){
				step(1);
			}
			@Override
			protected String hoverText(){
				return txt("next");
			}
		};
		add(next);
		whole = new IconButton(Icons.MAGNIFY.get()){
			@Override
			protected void onClick(){
				if (far()) near(at);
				else {
					zoom(minZoom());
					goal = null;
					lookAt(W / 2f, at.centerY());
				}
			}
			@Override
			protected String hoverText(){
				return txt("whole");
			}
		};
		add(whole);

		name = PixelScene.renderTextBlock(7);
		add(name);

		KeyEvent.addKeyListener(keys = new Signal.Listener<KeyEvent>(){
			@Override
			public boolean onSignal( KeyEvent event ){
				if (!isActive() || !isVisible() || !built) return false;
				GameAction action = KeyBindings.getActionForKey(event);
				if (action != SPDAction.ZOOM_IN && action != SPDAction.ZOOM_OUT) return false;
				if (event.pressed) zoom(cam.zoom * (action == SPDAction.ZOOM_IN ? 1.25f : 0.8f));
				return true;
			}
		});
	}

	//the menu's chevron points down
	private static Image arrow( float angle ){
		Image icon = Icons.CHEVRON.get();
		icon.origin.set(icon.width / 2, icon.height / 2);
		icon.angle = angle;
		return icon;
	}

	private static String txt( String key, Object... args ){
		return Messages.get(BadgeSky.class, key, args);
	}

	@Override
	protected void layout(){
		prev.setRect(x, y, BAR, BAR);
		next.setRect(right() - 2 * BAR - 2, y, BAR, BAR);
		whole.setRect(right() - BAR, y, BAR, BAR);

		back.x = mover.x = x;
		back.y = mover.y = y + BAR;
		mover.width = width;
		mover.height = height - BAR;
		back.size(width, height - BAR);

		Point p = camera().cameraToScreen(x, y + BAR);
		cam.x = p.x;
		cam.y = p.y;
		//the view keeps its size on screen whatever its zoom is
		float zoom = cam.zoom;
		cam.zoom = PixelScene.defaultZoom;
		cam.resize((int) width, (int) (height - BAR));
		if (zoom != cam.zoom) cam.zoom(zoom);
		if (built) lookAt(viewX(), viewY());
		showName();
	}

	@Override
	public synchronized void destroy(){
		super.destroy();
		Camera.remove(cam);
		KeyEvent.removeKeyListener(keys);
		if (texture != null) TextureCache.remove(texture);
	}

	//--- drawing ---

	private static int count = 0;

	//only when it is first seen: the journal makes all its tabs when it opens
	private void build(){
		built = true;
		texture = "badge_sky_" + (count++);
		SmartTexture tx = TextureCache.create(texture, W, H);
		tx.filter(SmartTexture.NEAREST, SmartTexture.NEAREST);
		draw(tx.bitmap);
		tx.bitmap(tx.bitmap);
		sky.add(new Image(tx));

		for (Constellation c : Constellation.values()){
			for (Star s : c.stars){
				if (!s.revealed()) continue;
				Image icon = BadgeBanner.image(s.badge.image);
				icon.x = s.x - 8;
				icon.y = s.y - 8;
				if (!Badges.isUnlocked(s.badge)) icon.brightness(0.5f);
				sky.add(icon);
				icons.add(icon);
				iconStars.add(s);
			}
			RenderedTextBlock label = PixelScene.renderTextBlock(c.stars.isEmpty() ? "" : c.title(), 6);
			label.hardlight(c.unlocked() == c.stars.size() ? Window.TITLE_COLOR : c.color);
			sky.add(label);
			labels.add(label);
		}

		if (last != null && SkyMap.of(last) != null){
			Star s = SkyMap.of(last);
			at = s.in;
			lookAt(s.x, s.y);
		} else {
			lookAt(at.centerX(), at.centerY());
		}
		last = null;
		placeLabels();
		showName();
	}

	private static void draw( Pixmap map ){
		map.setBlending(Pixmap.Blending.None);
		map.setColor((SKY << 8) | 0xFF);
		map.fill();
		map.setBlending(Pixmap.Blending.SourceOver);

		//the same sky every time
		Random.pushGenerator(4096);
		for (int i = 0; i < 26; i++){
			//soft clouds: many thin circles, one inside the other
			map.setColor(rgba(Random.Int(2) == 0 ? 0x6A50C0 : 0x2A6AC0, 0.012f));
			int cx = Random.Int(W), cy = Random.Int(H);
			for (int r = Random.IntRange(35, 70); r > 6; r -= 7) map.fillCircle(cx, cy, r);
		}
		for (int i = 0; i < 900; i++){
			map.setColor(rgba(0xDDE6FF, Random.Float(0.08f, 0.45f)));
			map.drawPixel(Random.Int(W), Random.Int(H));
		}
		Random.popGenerator();

		for (Star[] p : SkyMap.PATHS) line(map, p[0], p[1], 0x8090C0, 0.3f, 5);

		for (Constellation c : Constellation.values()){
			for (Star a : c.stars) for (Star b : a.links){
				if (b.badge.ordinal() < a.badge.ordinal()) continue; //once per pair
				boolean lit = Badges.isUnlocked(a.badge), too = Badges.isUnlocked(b.badge);
				if (lit && too){
					for (int d = -1; d <= 1; d += 2){
						glow(map, a, b, c.color, d, 0);
						glow(map, a, b, c.color, 0, d);
					}
					line(map, a, b, c.color, 1f, 1);
				} else {
					line(map, a, b, lit || too ? c.color : 0x8090B8, lit || too ? 0.65f : 0.45f, 2);
				}
			}
		}
		for (Constellation c : Constellation.values()){
			for (Star s : c.stars){
				int sx = (int) s.x, sy = (int) s.y;
				if (Badges.isUnlocked(s.badge)){
					for (int r = 14; r >= 10; r -= 2){
						map.setColor(rgba(c.color, 0.13f));
						map.fillCircle(sx, sy, r);
					}
				} else if (!s.revealed()){
					//just a star, until one next to it shines
					map.setBlending(Pixmap.Blending.None);
					map.setColor((SKY << 8) | 0xFF);
					map.fillCircle(sx, sy, 4);
					map.setBlending(Pixmap.Blending.SourceOver);
					map.setColor(rgba(0xAAB4D8, 0.55f));
					map.drawLine(sx - 3, sy, sx + 3, sy);
					map.drawLine(sx, sy - 3, sx, sy + 3);
					map.setColor(rgba(0xFFFFFF, 0.8f));
					map.fillRectangle(sx - 1, sy - 1, 3, 3);
				}
			}
		}
	}

	private static int rgba( int rgb, float alpha ){
		return (rgb << 8) | Math.round(alpha * 255);
	}

	private static void glow( Pixmap map, Star a, Star b, int color, int dx, int dy ){
		map.setColor(rgba(color, 0.18f));
		map.drawLine((int) a.x + dx, (int) a.y + dy, (int) b.x + dx, (int) b.y + dy);
	}

	//one pixel of every so many
	private static void line( Pixmap map, Star a, Star b, int color, float alpha, int every ){
		map.setColor(rgba(color, alpha));
		int steps = (int) Math.max(Math.abs(b.x - a.x), Math.abs(b.y - a.y));
		for (int i = 0; i <= steps; i += every){
			map.drawPixel(Math.round(a.x + (b.x - a.x) * i / steps), Math.round(a.y + (b.y - a.y) * i / steps));
		}
	}

	//names keep a size that can be read however far the sky is
	private void placeLabels(){
		float scale = Math.max(1f, PixelScene.defaultZoom / cam.zoom);
		for (int i = 0; i < labels.size(); i++){
			Constellation c = Constellation.values()[i];
			RenderedTextBlock label = labels.get(i);
			label.zoom(scale / PixelScene.defaultZoom);
			label.setPos(c.centerX() - label.width() / 2, c.nameY() - (scale - 1) * 2);
		}
	}

	private void showName(){
		if (!built) return;
		Constellation c = at;
		if (far()){
			int all = 0, done = 0;
			for (Constellation k : Constellation.values()){
				all += k.stars.size();
				done += k.unlocked();
			}
			name.text(txt("title", done, all));
			name.hardlight(Window.TITLE_COLOR);
		} else {
			name.text(txt("name", c.title(), c.unlocked(), c.stars.size()));
			name.hardlight(c.color);
		}
		float left = prev.right(), room = next.left() - left;
		name.setPos(left + (room - name.width()) / 2, y + (BAR - name.height()) / 2);
		PixelScene.align(name);
	}

	//--- moving ---

	private float viewX(){ return cam.scroll.x + cam.width / 2f; }
	private float viewY(){ return cam.scroll.y + cam.height / 2f; }

	//the whole width of the sky, without getting so small that its lines are lost
	private float minZoom(){
		return Math.min(PixelScene.defaultZoom, Math.max(1f, width * PixelScene.defaultZoom / W));
	}

	private float maxZoom(){
		return PixelScene.defaultZoom * 1.6f;
	}

	//too far to tell the badges apart: a tap picks a constellation
	private boolean far(){
		return cam.zoom < PixelScene.defaultZoom * 0.6f;
	}

	private void lookAt( float cx, float cy ){
		float sx = cx - cam.width / 2f, sy = cy - cam.height / 2f;
		cam.scroll.x = cam.width >= W ? (W - cam.width) / 2f : GameMath.gate(0, sx, W - cam.width);
		cam.scroll.y = cam.height >= H ? (H - cam.height) / 2f : GameMath.gate(0, sy, H - cam.height);
		//on whole pixels, or the badges show a line of the ones next to them in their sheet
		cam.scroll.x = Math.round(cam.scroll.x * cam.zoom) / cam.zoom;
		cam.scroll.y = Math.round(cam.scroll.y * cam.zoom) / cam.zoom;
	}

	private void zoom( float value ){
		float cx = viewX(), cy = viewY();
		cam.zoom(GameMath.gate(minZoom(), value, maxZoom()));
		lookAt(cx, cy);
		placeLabels();
		showName();
	}

	private void near( Constellation c ){
		at = c;
		zoom(PixelScene.defaultZoom);
		goal = new PointF(c.centerX(), c.centerY());
		showName();
	}

	private void step( int dir ){
		Constellation[] all = Constellation.values();
		int i = at.ordinal();
		do {
			i = (i + dir + all.length) % all.length;
		} while (all[i].stars.isEmpty());
		near(all[i]);
	}

	//the name on top follows the view
	private void follow(){
		if (far()) return;
		Constellation c = around(viewX(), viewY());
		if (c != at){
			at = c;
			showName();
		}
	}

	private static Constellation around( float px, float py ){
		int col = (int) GameMath.gate(0, px / SkyMap.CELL_W, SkyMap.COLS - 1);
		int row = (int) GameMath.gate(0, py / SkyMap.CELL_H, SkyMap.ROWS - 1);
		for (Constellation c : Constellation.values()){
			if (c.col == col && c.row == row && !c.stars.isEmpty()) return c;
		}
		return at;
	}

	@Override
	public synchronized void update(){
		if (!built) build();
		super.update();

		if (goal != null){
			float ease = Math.min(1f, Game.elapsed * 8);
			float cx = viewX(), cy = viewY();
			lookAt(cx + (goal.x - cx) * ease, cy + (goal.y - cy) * ease);
			//stops when it gets there or when the edge of the sky does
			if (Math.abs(viewX() - cx) + Math.abs(viewY() - cy) < 0.05f){
				lookAt(goal.x, goal.y);
				goal = null;
			}
		}

		for (int i = 0; i < icons.size(); i++){
			Image icon = icons.get(i);
			icon.visible = icon.x + 16 > cam.scroll.x && icon.x < cam.scroll.x + cam.width
					&& icon.y + 16 > cam.scroll.y && icon.y < cam.scroll.y + cam.height;
			if (icon.visible && Badges.isUnlocked(iconStars.get(i).badge) && Random.Float() < Game.elapsed * 0.1f){
				BadgeBanner.highlight(icon, iconStars.get(i).badge.image);
			}
		}
	}

	private void tapped( PointF p ){
		if (far()){
			Sample.INSTANCE.play(Assets.Sounds.CLICK);
			near(around(p.x, p.y));
			return;
		}
		Star best = null;
		float dist = TOUCH;
		for (Star s : around(p.x, p.y).stars){
			float d = PointF.distance(p, new PointF(s.x, s.y));
			if (d < dist){
				dist = d;
				best = s;
			}
		}
		if (best == null) return;
		Sample.INSTANCE.play(Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f);
		if (best.revealed()) Game.scene().addToFront(new WndBadge(best.badge, Badges.isUnlocked(best.badge)));
		else                 Game.scene().addToFront(new WndSecretBadge(best.badge, hint(best)));
	}

	private static String hint( Star star ){
		StringBuilder names = new StringBuilder();
		for (Star s : star.links){
			//only the ones the player can already read about
			if (!s.revealed()) continue;
			if (names.length() > 0) names.append("\n");
			names.append("_").append(s.badge.title()).append("_");
		}
		return names.length() == 0 ? txt("hidden") : txt("hidden_next", names);
	}

	private class Mover extends ScrollArea {

		private final float threshold = PixelScene.defaultZoom * 6;
		private boolean dragging = false;
		private final PointF lastPos = new PointF();

		//the second finger
		private PointerEvent other;
		private float startSpan, startZoom;

		Mover(){
			super(0, 0, 0, 0);
		}

		@Override
		protected void onScroll( ScrollEvent event ){
			goal = null;
			zoom(cam.zoom * (float) Math.pow(0.85f, event.amount));
		}

		@Override
		protected void onPointerDown( PointerEvent event ){
			if (event == curEvent || curEvent == null || other != null) return;
			other = event;
			startSpan = Math.max(1f, PointF.distance(curEvent.current, other.current));
			startZoom = cam.zoom;
			dragging = false;
			goal = null;
		}

		@Override
		protected void onPointerUp( PointerEvent event ){
			if (other != null && (event == other || event == curEvent)){
				//the finger that stays goes on dragging
				if (event == curEvent) curEvent = other;
				other = null;
				dragging = true;
				lastPos.set(curEvent.current);
			} else if (event == curEvent && dragging){
				dragging = false;
				curEvent = null; //not a tap
			}
		}

		@Override
		protected void onClick( PointerEvent event ){
			tapped(cam.screenToCamera((int) event.current.x, (int) event.current.y));
		}

		@Override
		protected void onDrag( PointerEvent event ){
			if (other != null){
				float zoom = startZoom * PointF.distance(curEvent.current, other.current) / startSpan;
				if (Math.abs(zoom - cam.zoom) > 0.05f) zoom(zoom);
			} else if (dragging){
				PointF move = PointF.diff(lastPos, event.current).invScale(cam.zoom);
				lookAt(viewX() + move.x, viewY() + move.y);
				lastPos.set(event.current);
				follow();
			} else if (PointF.distance(event.current, event.start) > threshold){
				goal = null;
				dragging = true;
				lastPos.set(event.current);
			}
		}

		@Override
		public void reset(){
			super.reset();
			other = null;
			dragging = false;
		}
	}
}
