package com.shatteredpixel.shatteredpixeldungeon.fork.cutscene;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.RenderedText;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/** The box where a cutscene is read: the speaker's face and name, and the words appearing letter by letter. */
class SpeechBox extends Component {

	static final int FACE_ROWS = 13;
	private static final int FACE_W = 34, FACE_H = 30;
	private static final int GAP = 3;
	private static final int ARROW = 2; //kept free under the text
	private static final int TEXT_SIZE = 8;
	private static final float LETTERS_PER_SECOND = 45;

	private final NinePatch chrome = Chrome.get( Chrome.Type.WINDOW );
	private final ColorBlock back = new ColorBlock( FACE_W, FACE_H, 0xFF1C1E18 );
	private final RenderedTextBlock name = PixelScene.renderTextBlock( TEXT_SIZE );
	private final Typed text = new Typed();
	private final ColorBlock[] arrow = new ColorBlock[3];
	private Image face;
	private float time;

	SpeechBox(){
		super();
		add( chrome );
		add( back );
		name.hardlight( Window.TITLE_COLOR );
		add( name );
		add( text );
		for (int i = 0; i < arrow.length; i++) add( arrow[i] = new ColorBlock( 5 - 2 * i, 1, 0xFFFFFF44 ) );
	}

	//speaker: null for the narrator, or someone who is heard but not seen if they have no face
	void show( Image face, String speaker, String words ){
		if (this.face != null) this.face.killAndErase();
		this.face = face;
		if (face != null){
			face.scale.set( 2 );
			add( face );
		}
		back.visible = face != null;
		name.visible = speaker != null;
		if (speaker != null) name.text( speaker );
		float x = innerX() + (face == null ? 0 : FACE_W + GAP);
		text.text( words, (int)(innerX() + innerWidth() - x) );
		layout();
		text.start(); //once everything is in place, as hidden words have no width
	}

	boolean typing(){
		return text.typing();
	}

	//splits a text so that each part fits the box: after a sentence if it can, or else between words
	ArrayList<String> pages( String words, boolean face, boolean named ){
		float room = height - chrome.marginVer() - (named ? TEXT_SIZE + GAP : 0) - ARROW;
		int width = (int)(innerWidth() - (face ? FACE_W + GAP : 0));
		ArrayList<String> pages = new ArrayList<>();
		String page = "";
		for (String sentence : words.trim().split( "(?<=[.!?…»”\"])\\s+(?=[\\p{Lu}¿¡«“\"_])|\\n+" )){
			if (fits( join( page, sentence ), width, room )){
				page = join( page, sentence );
				continue;
			}
			if (!page.isEmpty()) pages.add( page );
			page = "";
			for (String word : sentence.split( " " )){
				if (!page.isEmpty() && !fits( join( page, word ), width, room )){
					pages.add( page );
					page = "";
				}
				page = join( page, word );
			}
		}
		pages.add( page );
		//a highlight that was cut in two goes on in the next page
		for (int i = 0; i + 1 < pages.size(); i++){
			if (pages.get( i ).replaceAll( "[^_]", "" ).length() % 2 == 0) continue;
			pages.set( i, pages.get( i ) + "_" );
			pages.set( i + 1, "_" + pages.get( i + 1 ) );
		}
		return pages;
	}

	private static String join( String page, String more ){
		return page.isEmpty() ? more : page + " " + more;
	}

	private static boolean fits( String words, int width, float room ){
		RenderedTextBlock test = PixelScene.renderTextBlock( words, TEXT_SIZE );
		test.maxWidth( width );
		boolean fits = test.height() <= room;
		test.destroy();
		return fits;
	}

	void finish(){
		text.reveal( Integer.MAX_VALUE );
	}

	private float innerX(){
		return x + chrome.marginLeft();
	}

	private float innerWidth(){
		return width - chrome.marginHor();
	}

	@Override
	protected void layout() {
		if (text == null) return;
		chrome.x = x;
		chrome.y = y;
		chrome.size( width, height );
		float top = y + chrome.marginTop();
		float left = innerX();
		if (face != null){
			back.x = left;
			back.y = top;
			face.x = left + (FACE_W - face.width()) / 2f;
			face.y = top + FACE_H - face.height();
			left += FACE_W + GAP;
		}
		if (name.visible){
			name.setPos( left, top );
			top = name.bottom() + GAP;
		}
		//the narrator has the box to themselves
		if (!name.visible && face == null){
			left += (innerWidth() - text.width()) / 2f;
			top += Math.max( 0, (height - chrome.marginVer() - text.height()) / 2f );
		}
		text.setPos( left, top );
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		text.reveal( (int)(text.time * LETTERS_PER_SECOND) );
		//a little arrow asks for a tap once everything can be read
		float drop = time % 0.8f < 0.4f ? 0 : 1;
		for (int i = 0; i < arrow.length; i++){
			arrow[i].visible = !typing();
			arrow[i].x = x + width - chrome.marginRight() - 6 + i;
			arrow[i].y = y + height - chrome.marginBottom() - 4 + i + drop;
		}
	}

	/** Lays the whole text out first, so that words don't jump to another line halfway through. */
	private static class Typed extends RenderedTextBlock {

		private final ArrayList<String> full = new ArrayList<>();
		private int total, shown;
		private float time;

		Typed(){
			super( TEXT_SIZE * PixelScene.defaultZoom );
			zoom( 1 / (float)PixelScene.defaultZoom );
		}

		void start(){
			full.clear();
			total = 0;
			for (RenderedText word : this.words){
				full.add( word.text() );
				total += length( word.text() );
			}
			time = 0;
			shown = total;
			reveal( 0 );
		}

		private int length( String word ){
			return word == null ? 1 : word.length();
		}

		boolean typing(){
			return shown < total;
		}

		void reveal( int letters ){
			letters = Math.min( letters, total );
			if (letters == shown || (letters < shown && time > 0)) return;
			shown = letters;
			for (int i = 0; i < words.size(); i++){
				String word = full.get( i );
				if (word == null) {
					letters--;
					continue;
				}
				//letters that join or run right to left only make sense as whole words
				int part = rightToLeft ? (letters >= word.length() ? word.length() : 0)
						: Math.max( 0, Math.min( letters, word.length() ) );
				if (words.get( i ).text().length() != part) words.get( i ).text( word.substring( 0, part ) );
				letters -= word.length();
			}
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
		}
	}
}
