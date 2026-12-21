package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;

import java.util.List;

/**
 * Small marks on an item slot (bottom left) that show a weapon or armor's sockets:
 * one square per socket, filled with the gem's color, dark when empty.
 * A flawless gem gets a white frame, a polished one a light grey frame.
 */
public class SocketMarks extends Group {

	private static final int SIZE = 3;   //colored square
	private static final int STEP = 4;   //square + 1px gap

	private int count = 0;

	public void item( Item item ){
		clear();
		count = 0;
		if (item == null || !Gem.on() || !Sockets.hasSockets(item)) return;
		int max = Sockets.max(item);
		List<Sockets.Slot> gems = Sockets.gems(item);
		//black backing so the marks read over any sprite
		add(new ColorBlock(STEP + 1, max * STEP + 1, 0xFF000000));
		for (int i = 0; i < max; i++){
			Sockets.Slot g = i < gems.size() ? gems.get(i) : null;
			int frame = g == null ? 0xFF6A6A6A : (g.grade >= 3 ? 0xFFFFFFFF : (g.grade == 2 ? 0xFFB8B8B8 : 0xFF000000));
			int fill = g == null ? 0xFF262626 : Sockets.color(g.kind);
			ColorBlock outer = new ColorBlock(SIZE, SIZE, frame);
			add(outer);
			ColorBlock inner = new ColorBlock(g == null || g.grade == 1 ? SIZE : 1, g == null || g.grade == 1 ? SIZE : 1, fill);
			add(inner);
		}
		count = max;
	}

	public float height(){
		return count == 0 ? 0 : count * STEP + 1;
	}

	//x, y: top left of the marks
	public void place( float x, float y ){
		if (count == 0) return;
		ColorBlock back = (ColorBlock) members.get(0);
		back.x = x; back.y = y;
		for (int i = 0; i < count; i++){
			ColorBlock outer = (ColorBlock) members.get(1 + 2 * i);
			ColorBlock inner = (ColorBlock) members.get(2 + 2 * i);
			// filled from the bottom up
			float sy = y + 1 + (count - 1 - i) * STEP;
			outer.x = x + 1; outer.y = sy;
			if (inner.width() < SIZE){
				inner.x = x + 2; inner.y = sy + 1;
			} else {
				inner.x = x + 1; inner.y = sy;
			}
		}
	}

	public void alpha( float a ){
		for (int i = 0; i < members.size(); i++){
			if (members.get(i) instanceof ColorBlock) ((ColorBlock) members.get(i)).alpha(a);
		}
	}
}
