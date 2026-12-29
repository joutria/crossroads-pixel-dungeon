package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

/**
 * What matters first about an item, between the title and the description (hook in WndInfoItem):
 * how it grows and how it compares with what the hero wears.
 */
public class ItemPanel extends Component {

	private static final int DIM = 0xBBBBBB;

	//null if there is nothing to say
	public static ItemPanel of( Item item, int width ){
		ItemGrowth growth = ItemGrowth.of(item);
		ItemCompare compare = ItemCompare.of(item);
		return growth == null && compare == null ? null : new ItemPanel(growth, compare, width);
	}

	private ItemPanel( ItemGrowth g, ItemCompare c, int width ){
		super();
		float pos = 0;
		if (c != null){
			pos = line(c.text, c.color, pos, width) + 3;
		}
		if (g != null){
			RenderedTextBlock right = PixelScene.renderTextBlock(g.progress, 6);
			RenderedTextBlock left = PixelScene.renderTextBlock(g.level, 6);
			left.hardlight(Window.TITLE_COLOR);
			add(left);
			add(right);
			left.setPos(0, pos);
			//side by side if they fit
			boolean fits = left.width() + right.width() + 4 <= width;
			right.setPos(fits ? width - right.width() : 0, fits ? pos : left.bottom() + 2);
			PixelScene.align(right);
			pos = Math.max(left.bottom(), g.progress.isEmpty() ? 0 : right.bottom()) + 2;

			GrowthBar bar = new GrowthBar();
			bar.setRect(0, pos, width, 2);
			bar.value(g.fill);
			add(bar);
			pos = bar.bottom() + 2;
			if (g.how != null) pos = line(g.how, DIM, pos, width) + 3;
		}
		this.width = width;
		this.height = pos;
	}

	private float line( String s, int color, float pos, int width ){
		RenderedTextBlock t = PixelScene.renderTextBlock(6);
		t.setHightlighting(false);
		t.text(s, width);
		t.hardlight(color);
		t.setPos(0, pos);
		add(t);
		return t.bottom();
	}

	//everything inside is placed from 0, so the panel moves as a block
	public void moveTo( float y ){
		for (int i = 0; i < length; i++){
			com.watabou.noosa.Gizmo g = members.get(i);
			if (g instanceof Component) ((Component) g).setPos(((Component) g).left(), ((Component) g).top() + y - this.y);
		}
		this.y = y;
	}
}
