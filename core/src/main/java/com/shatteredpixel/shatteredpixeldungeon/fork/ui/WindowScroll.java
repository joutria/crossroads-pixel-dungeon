package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.input.ScrollEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.GameMath;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;
import com.watabou.utils.Signal;

/**
 * Lets a window that is taller than the screen scroll (drag or mouse wheel) instead of being cut off.
 * Window.resize calls fit(): windows that fit the screen are left exactly as SPD makes them.
 *
 * The window's camera is cut down to the screen's height and moves over the window. Buttons take a
 * press as soon as it starts, so this listens in front of them: a press that turns into a drag is
 * changed into a cancelled one, and no button is clicked.
 */
public class WindowScroll {

	//light enough to see on the window's grey: players must know there is more, the buttons are often at the end
	private static final int THUMB_COLOR = 0xFFCFCFBF;

	private final Window window;
	private final ColorBlock thumb;
	private final Image more; //an arrow at the bottom while there is more below
	private final ColorBlock moreBand; //and a dark band under it, so it reads over text

	private float top;          //camera scroll when the window is at its start
	private float fullHeight;   //the whole window, frame included

	private PointerEvent press;
	private float lastY;
	private boolean dragging;
	private boolean toFront;

	private WindowScroll( Window window ){
		this.window = window;
		thumb = new ColorBlock(1, 1, THUMB_COLOR);
		thumb.camera = window.camera;
		more = Icons.get(Icons.CHEVRON);
		more.origin.set(more.width() / 2f, more.height() / 2f);
		more.angle = 180; //the icon points up
		more.hardlight(Window.TITLE_COLOR);
		more.camera = window.camera;
		moreBand = new ColorBlock(1, 1, 0xC0000000);
		moreBand.camera = window.camera;
	}

	//height that windows can use, in the window's own pixels
	private static int available( Camera c ){
		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		return (int)((Game.height - insets.top - insets.bottom) / c.zoom);
	}

	/**
	 * Window.resize, after the frame got its size and before the camera is centered.
	 * Returns the window's scroller, which is null while the window fits.
	 */
	public static WindowScroll fit( WindowScroll current, Window window, float top, float fullHeight ){
		Camera c = window.camera;
		int max = available(c);
		if (fullHeight <= max){
			if (current != null){
				current.destroy();
				c.scroll.y = top;
			}
			return null;
		}
		if (current == null){
			current = new WindowScroll(window);
			PointerEvent.addPointerListener(current.pointer);
			ScrollEvent.addScrollListener(current.wheel);
			window.add(current.thumb);
			window.add(current.moreBand);
			window.add(current.more);
		}
		c.resize(c.width, max);
		current.top = top;
		current.fullHeight = fullHeight;
		current.toFront = true;
		current.scrollTo(c.scroll.y);
		return current;
	}

	private void scrollTo( float y ){
		Camera c = window.camera;
		c.scroll.y = GameMath.gate(top, y, top + fullHeight - c.height);
		float size = c.height * c.height / fullHeight;
		thumb.size(2, size);
		thumb.x = c.scroll.x + c.width - 3;
		thumb.y = c.scroll.y + (c.height - size) * (c.scroll.y - top) / (fullHeight - c.height);
		more.x = c.scroll.x + (c.width - more.width()) / 2f;
		more.y = c.scroll.y + c.height - more.height() - 1;
		more.visible = c.scroll.y < top + fullHeight - c.height - 1;
		moreBand.size(c.width, more.height() + 2);
		moreBand.x = c.scroll.x;
		moreBand.y = c.scroll.y + c.height - moreBand.height();
		moreBand.visible = more.visible;
	}

	//Window.update: contents are added after the window is made, so go in front of them and stay on top
	public void update(){
		if (toFront){
			toFront = false;
			PointerEvent.removePointerListener(pointer);
			PointerEvent.addPointerListener(pointer);
			window.bringToFront(thumb);
			window.bringToFront(moreBand);
			window.bringToFront(more);
		}
	}

	public void destroy(){
		PointerEvent.removePointerListener(pointer);
		ScrollEvent.removeScrollListener(wheel);
		if (thumb.parent != null) thumb.killAndErase();
		if (more.parent != null) more.killAndErase();
		if (moreBand.parent != null) moreBand.killAndErase();
	}

	private boolean over( PointF p ){
		return window.isActive() && window.camera.hitTest(p.x, p.y);
	}

	private final Signal.Listener<PointerEvent> pointer = new Signal.Listener<PointerEvent>() {
		@Override
		public boolean onSignal( PointerEvent event ) {
			if (event == null){
				if (press == null) return false;
				if (!dragging && Math.abs(press.current.y - lastY) > PixelScene.defaultZoom * 8){
					dragging = true;
					lastY = press.current.y;
					Button.releasePressed();
				}
				if (!dragging) return false;
				scrollTo(window.camera.scroll.y + (lastY - press.current.y) / window.camera.zoom);
				lastY = press.current.y;
				return true;
			}
			if (event.type == PointerEvent.Type.DOWN){
				if (press == null && over(event.current)){
					press = event;
					lastY = event.current.y;
					dragging = false;
				}
			} else if (event == press){
				press = null;
				if (dragging){
					dragging = false;
					event.type = PointerEvent.Type.CANCEL;
				}
			}
			return false;
		}
	};

	private final Signal.Listener<ScrollEvent> wheel = new Signal.Listener<ScrollEvent>() {
		@Override
		public boolean onSignal( ScrollEvent event ) {
			if (!over(event.pos)) return false;
			scrollTo(window.camera.scroll.y + event.amount * 10);
			return true;
		}
	};
}
