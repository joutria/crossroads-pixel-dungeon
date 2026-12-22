package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RatKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.Rival;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.LostAdventurer;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;

/**
 * A ring on the floor: blue under every creature on your side, so allies stand out in a fight, and
 * green under the characters you can talk to or trade with, so they aren't taken for enemies.
 * One image per color is shared by all of them: CharSprite.draw calls this right before drawing itself.
 */
public class AllyMark {

	private static final int WIDTH = 16, HEIGHT = 7;

	private static Image allyRing, npcRing;

	public static void draw( CharSprite sprite ){
		Char ch = sprite.ch;
		if (ch == null || ch == Dungeon.hero || !ch.isAlive()) return;

		if (ch.alignment == Char.Alignment.ALLY){
			if (ForkSettings.on(ForkSettings.Feature.ALLY_MARKS)){
				allyRing = draw(allyRing, "custom/ally_mark.png", sprite);
			}
		} else if (ch.alignment == Char.Alignment.NEUTRAL && isCharacter(ch)){
			if (ForkSettings.on(ForkSettings.Feature.NPC_MARKS)){
				npcRing = draw(npcRing, "custom/npc_mark.png", sprite);
			}
		}
	}

	//somebody to talk to or trade with, and not one of the things SPD and the fork also build as NPCs
	public static boolean isCharacter( Char ch ){
		if (ch instanceof QuestNPC) return !((QuestNPC) ch).isObject();
		return ch instanceof Shopkeeper || ch instanceof Ghost || ch instanceof Wandmaker
				|| ch instanceof Blacksmith || ch instanceof Imp || ch instanceof RatKing
				|| ch instanceof LostAdventurer || ch instanceof Rival;
	}

	private static Image draw( Image ring, String asset, CharSprite sprite ){
		//graphics buffers are thrown away between scenes, and each scene has its own camera
		Camera camera = sprite.camera();
		if (ring == null || ring.camera != camera){
			ring = new Image(asset);
			ring.camera = camera;
		}
		ring.x = sprite.x + (sprite.width() - WIDTH) / 2f;
		ring.y = sprite.y + sprite.height() - HEIGHT + 2;
		ring.alpha(0.85f * sprite.alpha());
		ring.draw();
		return ring;
	}
}
