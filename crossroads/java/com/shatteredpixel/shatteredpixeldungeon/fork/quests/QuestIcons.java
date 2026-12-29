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
		if (questKey.startsWith("nod_")) return com.shatteredpixel.shatteredpixeldungeon.fork.nods.Nods.icon(questKey);
		CharSprite s;
		if (questKey.startsWith("zq_"))             s = com.watabou.utils.Reflection.newInstance(
				com.shatteredpixel.shatteredpixeldungeon.fork.zones.ZoneQuestGiver.spriteFor(questKey.substring(3)));
		else if (questKey.startsWith("ash"))        s = new NpcSprites.Ash();
		else if (questKey.startsWith("hunter"))     s = new GnollExileSprite();
		else if (questKey.startsWith("prisoner"))   s = new NpcSprites.Prisoner();
		else if (questKey.startsWith("adventurer")) s = new NpcSprites.Adventurer();
		else if (questKey.startsWith("alchemist"))  s = new ShamanSprite.Purple();
		else if (questKey.startsWith("echo_"))      s = new NpcSprites.Chronicler();
		else if (questKey.startsWith("echo"))       s = new NpcSprites.Echo();
		else if (questKey.startsWith("chronicler")) s = new NpcSprites.Chronicler();
		else if (questKey.startsWith("twins"))      s = new com.shatteredpixel.shatteredpixeldungeon.fork.living.TwinAltar.Sprite();
		else if (questKey.startsWith("forge"))      s = new com.shatteredpixel.shatteredpixeldungeon.fork.living.TrinketForge.Sprite();
		else if (questKey.startsWith("rival"))      s = new com.shatteredpixel.shatteredpixeldungeon.fork.living.Rival.Sprite();
		else if (questKey.startsWith("oath"))       s = new NpcSprites.Altar();
		else if (questKey.startsWith("volcanic"))   s = new MagmaColossus.Sprite();
		else if (questKey.startsWith("cisterns"))   s = new com.shatteredpixel.shatteredpixeldungeon.fork.zones.EelMother.Sprite();
		else if (questKey.startsWith("quarantine")) s = new com.shatteredpixel.shatteredpixeldungeon.fork.zones.PlagueDoctor.Sprite();
		else if (questKey.startsWith("cold"))       s = new com.shatteredpixel.shatteredpixeldungeon.fork.zones.FrostGuardian.Sprite();
		else if (questKey.startsWith("veil"))       s = new com.shatteredpixel.shatteredpixeldungeon.fork.zones.ShadowLord.Sprite();
		else if (questKey.startsWith("gambler"))    s = new NpcSprites.Gambler();
		else if (questKey.startsWith("cartographer")) s = new NpcSprites.Cartographer();
		else if (questKey.startsWith("tamer"))      s = new NpcSprites.Tamer();
		else if (questKey.startsWith("bard"))       s = new NpcSprites.Bard();
		else if (questKey.startsWith("relic_trader")) s = new NpcSprites.RelicTrader();
		else                                         s = new NpcSprites.Echo();
		s.idle();
		if (s instanceof com.shatteredpixel.shatteredpixeldungeon.fork.zones.EelMother.Sprite) ((com.shatteredpixel.shatteredpixeldungeon.fork.zones.EelMother.Sprite) s).surface();
		return new Image(s);
	}
}
