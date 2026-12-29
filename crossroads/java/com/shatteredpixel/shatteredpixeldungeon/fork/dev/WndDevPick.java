package com.shatteredpixel.shatteredpixeldungeon.fork.dev;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

/**
 * Dev menu: says what something is or does before you commit to it.
 * One button does it, the other goes back to the window you came from (or just closes).
 */
public class WndDevPick extends Window {

	private static final int WIDTH = 130;
	private static final int BTN_HEIGHT = 18;

	public WndDevPick( Image icon, String title, String text, String okLabel,
	                   final Runnable onOk, final Runnable onBack ){
		super();

		float pos = 0;
		Component head;
		if (icon != null){
			IconTitle t = new IconTitle(icon, Messages.titleCase(title));
			t.setRect(0, 0, WIDTH, 0);
			head = t;
		} else {
			RenderedTextBlock t = PixelScene.renderTextBlock(Messages.titleCase(title), 9);
			t.hardlight(TITLE_COLOR);
			t.setPos(0, 0);
			head = t;
		}
		add(head);
		pos = head.bottom() + 4;

		RenderedTextBlock body = PixelScene.renderTextBlock(text, 6);
		body.maxWidth(WIDTH);

		//long item descriptions scroll so the buttons always fit on screen
		float maxBody = PixelScene.uiCamera.height * 0.8f - pos - 2*BTN_HEIGHT - 8;
		float bodyH = Math.min(body.height(), maxBody);
		Component content = new Component();
		content.add(body);
		body.setPos(0, 0);
		content.setSize(WIDTH, body.height());
		ScrollPane sp = new ScrollPane(content);
		add(sp);
		float bodyTop = pos;
		pos += bodyH + 4;

		RedButton ok = new RedButton(okLabel, 8){
			@Override
			protected void onClick() {
				hide();
				onOk.run();
			}
		};
		ok.setRect(0, pos, WIDTH/2f - 1, BTN_HEIGHT);
		add(ok);

		RedButton back = new RedButton(Messages.get(DevMenu.class, onBack != null ? "back" : "cancel"), 8){
			@Override
			protected void onClick() {
				hide();
				if (onBack != null) onBack.run();
			}
		};
		back.setRect(WIDTH/2f + 1, pos, WIDTH/2f - 1, BTN_HEIGHT);
		add(back);

		resize(WIDTH, (int)(pos + BTN_HEIGHT));
		//the scroll pane's camera depends on where the window ends up, so place it after resizing
		sp.setRect(0, bodyTop, WIDTH, bodyH);
	}

	public static void show( Image icon, String title, String text, String okLabel, Runnable onOk, Runnable onBack ){
		GameScene.show(new WndDevPick(icon, title, text, okLabel, onOk, onBack));
	}
}
