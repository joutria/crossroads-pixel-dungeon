package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.sprites.BruteSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.NecromancerSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SeniorSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ThiefSprite;

/**
 * Recoloured SPD sprites for the fork's NPCs, until they get drawn properly.
 * Each one re-applies its tint whenever SPD resets the sprite's colour.
 */
public class NpcSprites {

	//Sister Ash: a pale robed priestess
	public static class Ash extends NecromancerSprite {
		public Ash(){ super(); paint(); }
		@Override public void resetColor(){ super.resetColor(); paint(); }
		private void paint(){ tint(0.95f, 0.9f, 0.85f, 0.55f); }
	}

	//the Chronicler: an old monk in blue
	public static class Chronicler extends SeniorSprite {
		public Chronicler(){ super(); paint(); }
		@Override public void resetColor(){ super.resetColor(); paint(); }
		private void paint(){ tint(0.3f, 0.45f, 1f, 0.45f); }
	}

	//chained prisoner and the freed captive
	public static class Prisoner extends BruteSprite {
		public Prisoner(){ super(); paint(); }
		@Override public void resetColor(){ super.resetColor(); paint(); }
		private void paint(){ tint(0.5f, 0.45f, 0.4f, 0.4f); }
	}

	//lost adventurer
	public static class Adventurer extends ThiefSprite {
		public Adventurer(){ super(); paint(); }
		@Override public void resetColor(){ super.resetColor(); paint(); }
		private void paint(){ tint(0.2f, 0.6f, 0.3f, 0.45f); }
	}

	//echo of the fallen hero
	public static class Echo extends GhostSprite {
		public Echo(){ super(); paint(); }
		@Override public void resetColor(){ super.resetColor(); paint(); }
		private void paint(){ tint(1f, 0.8f, 0.3f, 0.5f); }
	}

	//oath altar: a golden statue
	public static class Altar extends StatueSprite {
		public Altar(){ super(); paint(); }
		@Override public void resetColor(){ super.resetColor(); paint(); }
		private void paint(){ tint(1f, 0.8f, 0.2f, 0.5f); }
	}
}
