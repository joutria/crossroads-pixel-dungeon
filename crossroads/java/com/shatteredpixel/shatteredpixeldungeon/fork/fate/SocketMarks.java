package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

import java.util.List;

/**
 * Small marks on an item slot (bottom left) that show a weapon or armor's sockets, one per socket.
 * Each gem has its own shape as well as its color: ruby a square, sapphire a cross, emerald two bars,
 * topaz an upturned T and amethyst an X. An empty socket is a grey ring. White dots beside the
 * shape are the grade: none for rough, one for polished, two for flawless.
 */
public class SocketMarks extends Group {

	private static final String SHEET = "custom/gem_marks.png";
	private static final int WIDTH = 5;  //3px shape, 1px gap, 1px of grade dots
	private static final int SIZE = 3;
	private static final int STEP = 4;   //shape + 1px gap

	private int count = 0;

	public void item( Item item ){
		clear();
		count = 0;
		if (item == null || !Gem.on() || !Sockets.hasSockets(item)) return;
		int max = Sockets.max(item);
		List<Sockets.Slot> gems = Sockets.gems(item);
		boolean graded = false;
		for (Sockets.Slot g : gems) if (g.grade > 1) graded = true;
		//black backing so the marks read over any sprite
		add(new ColorBlock(graded ? WIDTH + 2 : SIZE + 2, max * STEP + 1, 0xFF000000));
		for (int i = 0; i < max; i++){
			Sockets.Slot g = i < gems.size() ? gems.get(i) : null;
			int row = g == null ? Gem.Kind.values().length : g.kind.ordinal();
			int col = g == null ? 0 : g.grade - 1;
			add(new Image(SHEET, col * WIDTH, row * SIZE, WIDTH, SIZE));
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
			Image mark = (Image) members.get(1 + i);
			// filled from the bottom up
			mark.x = x + 1;
			mark.y = y + 1 + (count - 1 - i) * STEP;
		}
	}

	public void alpha( float a ){
		for (int i = 0; i < members.size(); i++){
			if (members.get(i) instanceof Image) ((Image) members.get(i)).alpha(a);
		}
	}
}
