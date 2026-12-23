package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.Visual;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.GameMath;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Plays a {@link Script} over the whole screen: a small stage between black bars, acted by the game's own
 * sprites, and a box with what they say. A tap goes on, the button (or going back) skips the rest.
 * It is a window, so the game waits behind it and nothing in the run changes while it plays.
 * Rewards must be given before it starts: the app may be closed halfway through.
 */
public class Cutscene extends Window {

	/** Called once when it is over; skipped is true if the player didn't see all of it. */
	public interface Ending {
		void over( boolean skipped );
	}

	private static final int SIZE = DungeonTilemap.SIZE;
	//how much of the stage must fit on the screen, in tiles
	private static final int TILES_WIDE = 11, TILES_HIGH = 6;
	private static final int BOX_WIDTH = 220, BOX_HEIGHT = 66, MARGIN = 4, BUTTON_HEIGHT = 16;
	private static final float OPEN_TIME = 0.5f, EMOTE_TIME = 1.1f;

	private final Script script;
	private final Ending ending;
	private int next = 0;
	private Script.Step current;
	private boolean closing = false, skipped = false;

	private final Camera view;
	private final ColorBlock bars;
	private final Layer ground = new Layer(), lights = new Layer(), cast = new Layer(), above = new Layer(), effects = new Layer();
	private final Layer[] layers = { ground, lights, cast, above, effects };
	private final HashMap<String, Role> actors = new HashMap<>();
	private final HashMap<String, Candle> candles = new HashMap<>();
	final Veil tint, cover;
	private final SpeechBox box;
	private final StyledButton skip;

	private PointF panFrom, panTo;
	private float panTime, panLength;

	/** Shows it over the scene, or goes straight to the ending if cutscenes are switched off. */
	public static void play( PixelScene scene, Script script, Ending ending ){
		play( scene, script, ending, false );
	}

	//asked: the player chose to see it, whatever the settings say
	static void play( PixelScene scene, Script script, Ending ending, boolean asked ){
		if (!asked && !ForkSettings.on( ForkSettings.Feature.CUTSCENES )){
			ending.over( true );
			return;
		}
		Cutscene c = new Cutscene( script, ending );
		if (scene instanceof GameScene) GameScene.show( c );
		else scene.addToFront( c );
	}

	private Cutscene( Script script, Ending ending ){
		super( 0, 0, new NinePatch( Chrome.get( Chrome.Type.WINDOW ).texture, 0 ) );
		this.script = script;
		this.ending = ending;
		chrome.visible = false;
		shadow.visible = false;
		//a tap anywhere goes on with the scene instead of closing it
		blocker.killAndErase();
		blocker.destroy();

		Camera ui = PixelScene.uiCamera;
		PointerArea taps = new PointerArea( 0, 0, ui.width, ui.height ){
			@Override
			protected void onClick( PointerEvent event ) {
				tap();
			}
		};
		taps.camera = ui;
		add( taps );

		bars = new ColorBlock( ui.width + 1, ui.height + 1, 0xFF000000 );
		bars.camera = ui;
		bars.alpha( 0 );
		add( bars );

		RectF insets = Game.platform.getSafeInsets( PlatformSupport.INSET_BLK ).scale( 1f / ui.zoom );
		float boxWidth = Math.min( BOX_WIDTH, ui.width - insets.left - insets.right - 2 * MARGIN );
		float boxTop = ui.height - insets.bottom - MARGIN - BOX_HEIGHT;
		float top = insets.top + 2 * MARGIN + BUTTON_HEIGHT;
		//on tall screens the bars grow, so that the stage is never taller than it is wide
		float stageHeight = Math.min( boxTop - MARGIN - top, ui.width );
		top += (boxTop - MARGIN - top - stageHeight) / 2f;

		int zoom = (int)Math.max( 1, Math.min( Game.width / (float)(TILES_WIDE * SIZE), stageHeight * ui.zoom / (TILES_HIGH * SIZE) ) );
		view = new Camera( 0, (int)(top * ui.zoom), (int)Math.ceil( Game.width / (float)zoom ), (int)(stageHeight * ui.zoom / zoom), zoom );
		Camera.add( view );
		Group stage = new Group();
		stage.camera = view;
		for (Layer layer : layers) stage.add( layer );
		add( stage );

		tint = new Veil();
		cover = new Veil();
		for (Veil veil : new Veil[]{ tint, cover }){
			veil.camera = veil == cover ? ui : view;
			add( veil );
		}
		cover.piece( 0, 0, ui.width + 1, ui.height + 1, false );
		//the bars go over the veils, which would color them too
		addBar( ui, 0, top );
		addBar( ui, top + stageHeight, ui.height - top - stageHeight + 1 );

		box = new SpeechBox();
		box.camera = ui;
		box.setRect( insets.left + (ui.width - insets.left - insets.right - boxWidth) / 2f, boxTop, boxWidth, BOX_HEIGHT );
		box.visible = box.active = false;
		add( box );

		skip = new StyledButton( Chrome.Type.GREY_BUTTON_TR, Messages.get( Cutscene.class, "skip" ), 7 ){
			@Override
			protected void onClick() {
				onBackPressed();
			}
		};
		skip.camera = ui;
		add( skip );
		float w = Math.max( 34, skip.reqWidth() + 6 );
		skip.setRect( ui.width - insets.right - MARGIN - w, insets.top + MARGIN, w, BUTTON_HEIGHT );
		barsAlpha( 0 );
	}

	private final ArrayList<ColorBlock> edges = new ArrayList<>();

	private void addBar( Camera ui, float y, float height ){
		ColorBlock bar = new ColorBlock( ui.width + 1, height, 0xFF000000 );
		bar.camera = ui;
		bar.y = y;
		edges.add( bar );
		add( bar );
	}

	private void barsAlpha( float alpha ){
		bars.alpha( alpha );
		for (ColorBlock edge : edges) edge.alpha( alpha );
	}

	private void tap(){
		if (closing || !box.visible) return;
		if (box.typing()) box.finish();
		else box.visible = box.active = false;
	}

	@Override
	public void onBackPressed() {
		if (closing) return;
		skipped = true;
		close();
	}

	private void close(){
		closing = true;
		box.visible = box.active = false;
		skip.visible = skip.active = false;
		clearStage();
		tint.to( 0, 0, 0 );
		cover.to( 0, 0, 0 );
	}

	@Override
	public synchronized void update() {
		super.update();
		//the game fades to black, the scene plays, and the game comes back
		float alpha = GameMath.gate( 0, bars.alpha() + (closing ? -1 : 1) * Game.elapsed / OPEN_TIME, 1 );
		barsAlpha( alpha );
		if (closing){
			if (alpha <= 0){
				hide();
				ending.over( skipped );
			}
			return;
		}
		if (alpha < 1) return;

		for (Role a : actors.values()) a.update();
		cast.sort( (a, b) -> Float.compare( feet( (Gizmo)a ), feet( (Gizmo)b ) ) );
		updatePan();
		while (current == null || current.done( this )){
			if (next == script.steps.size()){
				close();
				return;
			}
			current = script.steps.get( next++ );
			current.start( this );
		}
	}

	private static float feet( Gizmo g ){
		return g instanceof Visual ? ((Visual)g).y + ((Visual)g).height() : 0;
	}

	@Override
	public void destroy() {
		super.destroy();
		Camera.remove( view );
	}

	//what the steps of a script use

	void clearStage(){
		for (Layer layer : layers) layer.empty();
		tint.empty();
		actors.clear();
		candles.clear();
	}

	void addPlace( String tex, String waterTex, int row, int[][] rows ){
		StageTiles low = StageTiles.ground( tex, rows ), high = StageTiles.above( tex, rows );
		SkinnedBlock water = StageTiles.water( waterTex, rows );
		if (water != null){
			water.y = row * SIZE;
			ground.add( water );
		}
		low.y = high.y = row * SIZE;
		ground.add( low );
		above.add( high );
		//row by row, in stretches; the inside of walls only gets darker, so that black stays black
		for (int y = 0; y < rows.length; y++){
			for (int x = 0, from = 0; x < rows[y].length; x++){
				boolean solid = StageTiles.solid( rows, x, y );
				if (x + 1 < rows[y].length && StageTiles.solid( rows, x + 1, y ) == solid) continue;
				tint.piece( from * SIZE, (row + y) * SIZE, (x + 1 - from) * SIZE, SIZE, solid );
				from = x + 1;
			}
		}
	}

	void addActor( String id, Role actor ){
		actors.put( id, actor );
		cast.add( actor.sprite );
	}

	Role role( String id ){
		return actors.get( id );
	}

	void addCandle( String id, Candle candle ){
		candles.put( id, candle );
		lights.add( candle );
	}

	Candle candle( String id ){
		return candles.get( id );
	}

	void look( float x, float y ){
		panTo = null;
		view.snapTo( (x + 0.5f) * SIZE, (y + 0.5f) * SIZE );
	}

	void pan( float x, float y, float seconds ){
		panFrom = new PointF( view.scroll.x + view.width / 2f, view.scroll.y + view.height / 2f );
		panTo = new PointF( (x + 0.5f) * SIZE, (y + 0.5f) * SIZE );
		panTime = 0;
		panLength = seconds;
	}

	boolean panning(){
		return panTo != null;
	}

	//starts and stops gently
	private void updatePan(){
		if (panTo == null) return;
		panTime += Game.elapsed;
		float p = Math.min( 1, panTime / panLength );
		view.snapTo( PointF.inter( panFrom, panTo, p * p * (3 - 2 * p) ) );
		if (p >= 1) panTo = null;
	}

	void speak( Image face, String name, String words ){
		box.visible = box.active = true;
		box.show( face, name, words );
	}

	ArrayList<String> pages( String words, boolean face, boolean named ){
		return box.pages( words, face, named );
	}

	boolean speaking(){
		return box.visible;
	}

	void emote( String id, Image icon ){
		final Role who = role( id );
		effects.add( new Emote( icon, who ) );
	}

	//a burst of particles where someone stands
	void sparkle( Emitter.Factory particles, float x, float y, int amount ){
		Emitter e = new Emitter();
		e.pos( (x + 0.2f) * SIZE, (y - 0.4f) * SIZE, SIZE * 0.6f, SIZE );
		effects.add( e );
		e.start( particles, 0.05f, amount );
	}

	static class Layer extends Group {
		void empty(){
			for (Gizmo g : members) if (g != null) g.destroy();
			clear();
		}
	}

	private static class Emote extends Image {
		private final Role who;
		private float time = 0;

		Emote( Image icon, Role who ){
			super( icon );
			this.who = who;
			follow();
		}

		private void follow(){
			x = who.sprite.x + (who.sprite.width() - width()) / 2f;
			//pops up and settles
			y = who.sprite.y - height() - 1 - 3 * (float)Math.sin( Math.min( 1, time * 5 ) * Math.PI );
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			follow();
			if (time > EMOTE_TIME) killAndErase();
		}
	}

	/** A color laid over the stage, which comes and goes gradually. */
	static class Veil extends Layer {
		private int color = 0xFFFFFF;
		private float alpha = 0, from, to, time, length;

		//dark: always black, whatever the color
		void piece( float x, float y, float width, float height, boolean dark ){
			ColorBlock piece = new ColorBlock( width, height, dark ? 0xFF000000 : 0xFFFFFFFF );
			piece.x = x;
			piece.y = y;
			add( piece );
			paint( alpha );
		}

		private void paint( float alpha ){
			this.alpha = alpha;
			for (Gizmo g : members){
				((ColorBlock)g).hardlight( color );
				((ColorBlock)g).alpha( alpha );
			}
		}

		void to( int color, float amount, float seconds ){
			//a veil that can't be seen changes color at once
			if (amount > 0) this.color = color;
			from = alpha;
			to = amount;
			time = 0;
			length = seconds;
			if (seconds <= 0) paint( to );
		}

		boolean done(){
			return time >= length;
		}

		@Override
		public void update() {
			super.update();
			if (done()) return;
			time += Game.elapsed;
			paint( from + (to - from) * Math.min( 1, time / length ) );
		}
	}
}
