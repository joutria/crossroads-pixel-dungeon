package bot;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** What a player would see as broken in a window: cut off, off the screen, overlapping, too small to tap. */
class Layout {

	static final Set<String> seen = new HashSet<>();

	static boolean lastReported;

	static void report(String wnd, String what){
		String line = wnd + ": " + what;
		lastReported = true;
		if (!seen.add(line)) return;
		try (PrintWriter p = new PrintWriter(new FileWriter(new File(Bot.out, "layout.txt"), true))){
			p.println(Messages.lang().code() + " " + (int) PixelScene.uiCamera.width + "x" + (int) PixelScene.uiCamera.height + " " + line);
		} catch (Exception ignored) {}
	}

	static void checkScene(com.watabou.noosa.Scene s, String name){
		try {
			lastReported = false;
			walk(s, name, PixelScene.uiCamera.width, PixelScene.uiCamera.height, 0, 0, new ArrayList<>(), 0);
		} catch (Throwable t){ Bot.error("layout check of " + name, t); }
	}

	static void check(Window w, String name){
		lastReported = false;
		try {
			int ww = (Integer) Bot.get(w, "width"), wh = (Integer) Bot.get(w, "height");
			if (ww <= 0 || wh <= 0) return; //drawn on its own, not as a framed window
			float cw = PixelScene.uiCamera.width, ch = PixelScene.uiCamera.height;
			Object scroll = null;
			try { scroll = Bot.get(w, "scroll"); } catch (NoSuchFieldException old) {}
			if (ww + 6 > cw) report(name, "window is " + ww + " wide on a screen " + (int) cw + " wide");
			if (wh + 6 > ch && scroll == null) report(name, "window is " + wh + " tall on a screen " + (int) ch + " tall, and doesn't scroll");
			List<Button> bs = new ArrayList<>();
			walk(w, name, ww, scroll != null ? Float.MAX_VALUE : wh, 0, 0, bs, 0);
			for (int i = 0; i < bs.size(); i++){
				Button a = bs.get(i);
				if (a.height() < 11 && a.width() > 0) report(name, "button '" + label(a) + "' is " + (int) a.width() + "x" + (int) a.height() + ", hard to tap");
				for (int j = i + 1; j < bs.size(); j++){
					Button b = bs.get(j);
					if (overlap(a, b) > 2) report(name, "buttons '" + label(a) + "' and '" + label(b) + "' overlap");
				}
			}
		} catch (Throwable t){
			Bot.error("layout check of " + name, t);
		}
	}

	static float overlap(Component a, Component b){
		float x = Math.min(a.right(), b.right()) - Math.max(a.left(), b.left());
		float y = Math.min(a.bottom(), b.bottom()) - Math.max(a.top(), b.top());
		return x > 0 && y > 0 ? Math.min(x, y) : 0;
	}

	static void walk(Object g, String name, float maxX, float maxY, float ox, float oy, List<Button> buttons, int depth) throws Exception {
		if (depth > 30) return;
		for (Gizmo c : Bot.members(g)){
			if (c == null || !c.visible || !c.exists) continue;
			//a part with its own camera scrolls or pans on its own (a map, a sky): its insides are not cut by the window
			if (c.camera != null && g instanceof Gizmo && ((Gizmo) g).camera != null && c.camera != ((Gizmo) g).camera) continue;
			if (c instanceof RenderedTextBlock){
				RenderedTextBlock t = (RenderedTextBlock) c;
				String txt = t.text();
				if (txt != null && !txt.trim().isEmpty()){
					if (t.right() > maxX + 1.5f) report(name, "text cut off at the right (" + (int) t.right() + " > " + (int) maxX + "): \"" + clip(txt) + "\"");
					if (t.left() < -1.5f) report(name, "text cut off at the left: \"" + clip(txt) + "\"");
					if (t.bottom() > maxY + 1.5f) report(name, "text below the window's end (" + (int) t.bottom() + " > " + (int) maxY + "): \"" + clip(txt) + "\"");
					if (txt.contains("%s") || txt.contains("%d") || txt.contains("!!!") || txt.matches(".*\\b[a-z]+(\\.[a-z_]+){2,}\\b.*"))
						report(name, "text looks unfinished or is a missing key: \"" + clip(txt) + "\"");
				}
				continue;
			}
			if (c instanceof Button){
				Button b = (Button) c;
				if (b.active && b.width() > 0) buttons.add(b);
				boolean tab = b.top() >= maxY - 1; //tabs hang under a window on purpose
				if (b.width() > 0 && !tab && (b.right() > maxX + 2.5f || b.bottom() > maxY + 2.5f))
					report(name, "button '" + label(b) + "' sticks out of the window (" + (int) b.right() + "," + (int) b.bottom() + " in " + (int) maxX + "x" + (int) (maxY > 1e6 ? -1 : maxY) + ")");
			}
			if (c instanceof ScrollPane){
				ScrollPane sp = (ScrollPane) c;
				walk(sp.content(), name, sp.width(), Float.MAX_VALUE, 0, 0, new ArrayList<>(), depth + 1);
				continue;
			}
			if (c instanceof com.watabou.noosa.Group) walk(c, name, maxX, maxY, ox, oy, buttons, depth + 1);
		}
	}

	static void buttons(Object g, List<Button> out) throws Exception {
		for (Gizmo c : Bot.members(g)){
			if (c == null || !c.visible || !c.exists || !c.active) continue;
			if (c instanceof Button && ((Button) c).width() > 0) out.add((Button) c);
			if (c instanceof com.watabou.noosa.Group) buttons(c, out);
		}
	}

	static String label(Object b){
		try {
			List<Object> texts = new ArrayList<>();
			find(b, texts, 0);
			for (Object t : texts){ String s = ((RenderedTextBlock) t).text(); if (s != null && !s.isEmpty()) return clip(s); }
		} catch (Exception ignored) {}
		return b.getClass().getSimpleName();
	}
	static void find(Object g, List<Object> out, int d) throws Exception {
		if (d > 6) return;
		for (Gizmo c : Bot.members(g)){
			if (c instanceof RenderedTextBlock) out.add(c);
			else if (c instanceof com.watabou.noosa.Group) find(c, out, d + 1);
		}
	}

	static String clip(String s){
		s = s.replace("\n", " ").replace("_", "");
		return s.length() > 70 ? s.substring(0, 70) + "..." : s;
	}
}
