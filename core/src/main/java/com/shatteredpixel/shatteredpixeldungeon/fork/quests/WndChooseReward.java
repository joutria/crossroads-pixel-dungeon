package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.watabou.noosa.Image;

import java.util.List;

/**
 * "Pick 1 of 3" reward window shared by every fork quest, laid out like the Sad Ghost's.
 * Tapping an item shows its info with a button to take it.
 */
public class WndChooseReward extends Window {

	private static final int WIDTH    = 120;
	private static final int BTN_SIZE = 28;
	private static final int GAP      = 4;

	public interface Listener {
		void onChosen( Item item );
	}

	public WndChooseReward( Image icon, String title, String text, final List<Item> rewards, final Listener listener ){
		super();

		IconTitle titlebar = new IconTitle(icon, title);
		titlebar.setRect(0, 0, WIDTH, 0);
		add(titlebar);

		RenderedTextBlock message = PixelScene.renderTextBlock(text, 6);
		message.maxWidth(WIDTH);
		message.setPos(0, titlebar.bottom() + GAP);
		add(message);

		int n = rewards.size();
		float rowWidth = n*BTN_SIZE + (n-1)*GAP;
		float x = (WIDTH - rowWidth) / 2f;
		float y = message.bottom() + GAP*2;
		for (final Item reward : rewards){
			ItemButton btn = new ItemButton(){
				@Override
				protected void onClick() {
					GameScene.show(new WndInfoItem(reward){
						{
							RedButton take = new RedButton(Messages.get(WndChooseReward.class, "take")){
								@Override
								protected void onClick() {
									hide();
									WndChooseReward.this.hide();
									listener.onChosen(reward);
								}
							};
							take.setRect(0, height + 2, width, 16);
							add(take);
							resize(width, (int)take.bottom());
						}
					});
				}
			};
			btn.item(reward);
			btn.setRect(x, y, BTN_SIZE, BTN_SIZE);
			add(btn);
			x += BTN_SIZE + GAP;
		}

		resize(WIDTH, (int)(y + BTN_SIZE + GAP));
	}

	//helper: give the chosen item to the hero, identified
	public static void grant( Item item ){
		item.identify(false);
		if (item.doPickUp(Dungeon.hero)){
			GLog.i( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", item.name())) );
		} else {
			Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
		}
	}
}
