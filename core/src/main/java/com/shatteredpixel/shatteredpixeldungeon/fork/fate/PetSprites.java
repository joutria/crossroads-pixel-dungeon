package com.shatteredpixel.shatteredpixeldungeon.fork.fate;

import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.ForkMobSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BatSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CrabSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SnakeSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SpinnerSprite;

/**
 * The pets wear clothes, so they are never mistaken for the wild animals: a neckerchief (rat), boots
 * and a headscarf (crab), a bandana with a bell (bat), a collar with a tag (salamander), a vest
 * (spider) and a scarf (snake). The sheets are the animals' own with a few pixels changed, so size and
 * frames are the same: custom/pet_*.png.
 */
public class PetSprites {

	public static Class<? extends CharSprite> of( Pet.Form form ){
		switch (form){
			case CRAB:          return Crab.class;
			case BAT:           return Bat.class;
			case SALAMANDER:    return Salamander.class;
			case SPIDER:        return Spider.class;
			case SNAKE:         return Snake.class;
			case RAT: default:  return Rat.class;
		}
	}

	//Darkest Pixel Dungeon's pet rat (GPL-3.0, by egoal)
	public static class Rat extends ForkMobSprite {
		public Rat(){
			super();
			setup("custom/pet_rat.png", 16, 16, f(0, 1, 2, 1), 3, f(3, 4, 5, 6), f(3, 4, 0), f(0));
		}
	}

	public static class Crab extends CrabSprite {
		public Crab(){
			super();
			texture("custom/pet_crab.png");
			play(idle, true);
		}
	}

	public static class Bat extends BatSprite {
		public Bat(){
			super();
			texture("custom/pet_bat.png");
			play(idle, true);
		}
	}

	public static class Salamander extends SnakeSprite {
		public Salamander(){
			super();
			texture("custom/pet_salamander.png");
			play(idle, true);
		}
	}

	public static class Spider extends SpinnerSprite {
		public Spider(){
			super();
			texture("custom/pet_spider.png");
			play(idle, true);
		}
	}

	public static class Snake extends SnakeSprite {
		public Snake(){
			super();
			texture("custom/pet_snake.png");
			play(idle, true);
		}
	}
}
