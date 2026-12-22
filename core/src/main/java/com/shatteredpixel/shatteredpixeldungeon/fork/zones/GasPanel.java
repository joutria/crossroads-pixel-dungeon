package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/**
 * The control panel that shuts a floor's vents for good, once its keeper is beaten. See GasControl.
 */
public class GasPanel extends QuestNPC {

	{
		spriteClass = Sprite.class;
	}

	@Override
	public boolean isObject(){
		return true;
	}

	public boolean shut = false;
	public boolean told = false;

	private static GasKeeper keeper(){
		for (Mob m : Dungeon.level.mobs){
			if (m instanceof GasKeeper && m.isAlive() && m.alignment == Char.Alignment.ENEMY) return (GasKeeper) m;
		}
		return null;
	}

	@Override
	protected void talk() {
		if (shut){
			say("done");
			return;
		}
		GasKeeper keeper = keeper();
		if (keeper != null){
			say("guarded");
			keeper.beckon(pos);
			return;
		}
		ask(txt("intro"), new OptionHandler() {
			@Override
			public void onPick( int index ) {
				if (index == 0) pull();
			}
		}, txt("opt_shut"), txt("opt_leave"));
	}

	private void pull(){
		if (shut) return;
		shut = true;
		GasControl.shut(Dungeon.level);
		if (sprite instanceof Sprite) ((Sprite) sprite).show(true);
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		com.watabou.noosa.Camera.main.shake(1, 0.5f);
		GLog.p(txt("shut"));
	}

	@Override
	public String description() {
		return txt(shut ? "desc_shut" : "desc");
	}

	private static final String SHUT = "shut";
	private static final String TOLD = "told";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(SHUT, shut);
		bundle.put(TOLD, told);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		shut = bundle.getBoolean(SHUT);
		told = bundle.getBoolean(TOLD);
	}

	//SPD's power pylon from the caves: lit while the vents are open, dark once they are shut
	public static class Sprite extends MobSprite {
		private final TextureFilm frames;

		public Sprite(){
			super();
			perspectiveRaise = 5/16f;
			renderShadow = false;
			texture(Assets.Sprites.PYLON);
			frames = new TextureFilm(texture, 10, 20);
			show(false);
		}

		void show( boolean shut ){
			idle = new Animation(1, true);
			idle.frames(frames, shut ? 0 : 1);
			run = idle.clone();
			attack = idle.clone();
			die = idle.clone();
			play(idle, true);
		}

		@Override
		public void link( Char ch ) {
			super.link(ch);
			renderShadow = false;
			if (ch instanceof GasPanel) show(((GasPanel) ch).shut);
		}

		//a machine doesn't turn around to look at you
		@Override
		public void turnTo( int from, int to ) {
		}
	}
}
