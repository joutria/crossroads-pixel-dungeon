package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/**
 * Sprites for the fork's quest NPCs. Most come from Darkest Pixel Dungeon (GPL-3.0, by egoal),
 * with the same frames its own sprite classes use. Textures are in assets/custom/dpd_*.png.
 */
public class NpcSprites {

	//an NPC sheet whose frames are w x h: the idle frames given, run and die reuse frame 0
	public static abstract class Npc extends MobSprite {
		protected void setup( String tex, int w, int h, int fps, Object... idleFrames ){
			texture(tex);
			TextureFilm frames = new TextureFilm(texture, w, h);
			idle = new Animation(fps, true);
			idle.frames(frames, idleFrames);
			run = new Animation(20, true);
			run.frames(frames, 0);
			attack = run.clone();
			die = new Animation(20, false);
			die.frames(frames, 0);
			play(idle);
		}
	}

	//Sister Ash: DPD's scholar, a robed woman
	public static class Ash extends Npc {
		public Ash(){ super(); setup("custom/dpd_scholar.png", 12, 15, 2, 0, 1, 2, 3); }
	}

	//the Chronicler: DPD's old alchemist in purple robes
	public static class Chronicler extends Npc {
		public Chronicler(){
			super();
			setup("custom/dpd_alchemist.png", 12, 14, 5,
					0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 2, 3, 4, 1, 2, 3, 4, 4, 4);
		}
	}

	//the wandering alchemist: DPD's potion seller
	public static class Alchemist extends Npc {
		public Alchemist(){ super(); setup("custom/dpd_potion_seller.png", 12, 16, 1, 0, 1); }
	}

	//lost adventurer: DPD's passerby
	public static class Adventurer extends Npc {
		public Adventurer(){ super(); setup("custom/dpd_passerby.png", 16, 16, 3, 0, 1, 2, 3); }
	}

	//chained prisoner and the freed captive: DPD's madman, with its full set of animations
	public static class Prisoner extends MobSprite {
		public Prisoner(){
			super();
			texture("custom/dpd_madman.png");
			TextureFilm frames = new TextureFilm(texture, 12, 14);
			idle = new Animation(8, true);
			idle.frames(frames, 0, 0, 0, 0, 0, 0, 1, 1, 2);
			run = new Animation(8, true);
			run.frames(frames, 3, 4, 5, 6);
			attack = new Animation(8, false);
			attack.frames(frames, 10, 11, 12);
			zap = attack.clone();
			die = new Animation(8, false);
			die.frames(frames, 7, 8, 9);
			play(idle);
		}
	}

	//oath altar: DPD's angel statue
	public static class Altar extends Npc {
		public Altar(){ super(); setup("custom/dpd_statuary.png", 14, 16, 10, 0); }
	}

	//the Gambler: DPD's seeker
	public static class Gambler extends Npc {
		public Gambler(){ super(); setup("custom/dpd_seeker.png", 16, 16, 2, 0, 1); }
	}

	//the Cartographer: DPD's scroll seller
	public static class Cartographer extends Npc {
		public Cartographer(){ super(); setup("custom/dpd_scroll_seller.png", 12, 15, 1, 0, 1); }
	}

	//the Tamer: DPD's Yvette, the huntress
	public static class Tamer extends Npc {
		public Tamer(){ super(); setup("custom/dpd_yvette.png", 10, 14, 2, 0, 1); }
	}

	//the Bard: DPD's minstrel
	public static class Bard extends Npc {
		public Bard(){ super(); setup("custom/dpd_minstrel.png", 12, 15, 1, 0, 1); }
	}

	//the Relic Trader: DPD's barter man
	public static class RelicTrader extends Npc {
		public RelicTrader(){ super(); setup("custom/dpd_barter_man.png", 16, 16, 1, 0, 1); }
	}

	//echo of the fallen hero: SPD's ghost in gold
	public static class Echo extends GhostSprite {
		public Echo(){ super(); paint(); }
		@Override public void resetColor(){ super.resetColor(); paint(); }
		private void paint(){ tint(1f, 0.8f, 0.3f, 0.5f); }
	}
}
