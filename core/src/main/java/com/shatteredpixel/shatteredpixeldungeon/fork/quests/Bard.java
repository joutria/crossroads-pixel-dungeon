package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

/**
 * The Bard plays a song that boosts you for a while: courage (better aim and dodging),
 * wind (faster steps), stone (bark-like skin) or rest (healing over time).
 * The first song is free, the next ones cost gold, and he only knows 3 songs a run.
 */
public class Bard extends QuestNPC {

	{
		spriteClass = NpcSprites.Bard.class;
	}

	public static final int MAX_SONGS = 3;

	public static int price(){
		return ForkQuests.get("bard_songs") == 0 ? 0 : 40 + 8 * Dungeon.depth;
	}

	@Override
	protected void talk() {
		if (ForkQuests.get("bard") == 0){
			ForkQuests.set("bard", 1);
			ForkQuests.log("bard", Dungeon.depth);
		}
		int played = ForkQuests.get("bard_songs");
		if (played >= MAX_SONGS){
			say("tired");
			return;
		}
		String priceText = price() == 0 ? txt("free") : txt("price", price());
		boolean paid = Dungeon.gold >= price();
		onlyIf(paid, paid, paid, paid);
		ask(txt("hello", MAX_SONGS - played) + "\n\n" + priceText, new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index <= 3) play(index);
			}
		}, txt("opt_courage"), txt("opt_wind"), txt("opt_stone"), txt("opt_rest"), txt("opt_bye"));
	}

	private void play( int song ){
		int price = price();
		if (Dungeon.gold < price){
			GLog.w(Messages.get(Bard.class, "no_gold"));
			return;
		}
		Dungeon.gold -= price;
		ForkQuests.add("bard_songs", 1);
		Hero hero = Dungeon.hero;
		switch (song){
			case 0: Buff.prolong(hero, Bless.class, 120f); break;
			case 1: Buff.prolong(hero, Stamina.class, 150f); break;
			case 2: Buff.affect(hero, Barkskin.class).set(2 + hero.lvl / 3, 30); break;
			default: Buff.affect(hero, Healing.class).setHeal(hero.HT / 2, 0f, 1); break;
		}
		Sample.INSTANCE.play(Assets.Sounds.LULLABY);
		sprite.emitter().burst(Speck.factory(Speck.NOTE), 10);
		hero.sprite.emitter().burst(Speck.factory(Speck.NOTE), 6);
		GLog.p(Messages.get(Bard.class, "song_" + song));
		if (ForkQuests.get("bard_songs") >= MAX_SONGS) ForkQuests.finish("bard");
	}
}
