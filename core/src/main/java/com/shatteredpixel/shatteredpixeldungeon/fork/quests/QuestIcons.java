package com.shatteredpixel.shatteredpixeldungeon.fork.quests;

import com.shatteredpixel.shatteredpixeldungeon.fork.zones.MagmaColossus;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnollExileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShamanSprite;
import com.watabou.noosa.Image;

/**
 * Journal icons for the fork's quests, picked from the quest key.
 */
public class QuestIcons {

	public static Image icon( String questKey ){
		CharSprite s;
		if (questKey.startsWith("ash"))             s = new NpcSprites.Ash();
		else if (questKey.startsWith("hunter"))     s = new GnollExileSprite();
		else if (questKey.startsWith("prisoner"))   s = new NpcSprites.Prisoner();
		else if (questKey.startsWith("adventurer")) s = new NpcSprites.Adventurer();
		else if (questKey.startsWith("alchemist"))  s = new ShamanSprite.Purple();
		else if (questKey.startsWith("echo_"))      s = new NpcSprites.Chronicler();
		else if (questKey.startsWith("echo"))       s = new NpcSprites.Echo();
		else if (questKey.startsWith("chronicler")) s = new NpcSprites.Chronicler();
		else if (questKey.startsWith("oath"))       s = new NpcSprites.Altar();
		else if (questKey.startsWith("volcanic"))   s = new MagmaColossus.Sprite();
		else                                         s = new NpcSprites.Echo();
		s.idle();
		return new Image(s);
	}
}
