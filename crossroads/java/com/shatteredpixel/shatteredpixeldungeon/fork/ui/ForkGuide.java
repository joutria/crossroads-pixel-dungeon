package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.skills.SkillsIndicator;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.hero.CombatStyle;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestIcons;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

/**
 * Guide pages for the fork's own systems, listed by theme beside the Adventurer's Guide in the journal.
 * They need no finding, so games already in progress have them too. They are not part of
 * Document, whose pages are saved and count towards badges. A page is hidden while its system is off.
 */
public class ForkGuide {

	//the buttons over the guide. BASICS is SPD's own guide
	private enum Section {
		BASICS, HERO, GEAR, WORLD;

		Image icon(){
			switch (this){
				case HERO:  return Icons.get(Icons.TALENT);
				case GEAR:  return new ItemSprite(ForkItemSprites.FORK_HALBERD);
				case WORLD: return Icons.get(Icons.STAIRS);
				case BASICS: default: return new ItemSprite(ItemSpriteSheet.MASTERY);
			}
		}
	}

	//in the order they are listed
	private enum Page {
		STYLES   ( Section.HERO, ForkSettings.Feature.COMBAT_STYLES ),
		ABILITIES( Section.HERO, null ),
		PRESSURE ( Section.HERO, ForkSettings.Feature.PRESSURE ),
		LOAD     ( Section.HERO, ForkSettings.Feature.BIG_BACKPACK ),
		TOKENS   ( Section.HERO, ForkSettings.Feature.TOKEN_POUCH ),
		OATHS    ( Section.HERO, ForkSettings.Feature.OATHS ),
		FAME     ( Section.HERO, ForkSettings.Feature.FAME ),
		MASTERY  ( Section.HERO, ForkSettings.Feature.MASTERIES ),
		ALLIES   ( Section.HERO, ForkSettings.Feature.ALLY_ORDERS ),
		DRAGONS  ( Section.HERO, ForkSettings.Feature.DRAGONS ),
		GEMS     ( Section.GEAR, ForkSettings.Feature.GEMS ),
		RELICS   ( Section.GEAR, ForkSettings.Feature.RELICS_BLESSING ),
		GEAR     ( Section.GEAR, ForkSettings.Feature.GEAR_SLOTS ),
		PARRY    ( Section.GEAR, ForkSettings.Feature.PARRY ),
		BOOKS    ( Section.GEAR, ForkSettings.Feature.SPELL_BOOKS ),
		STAFFS   ( Section.GEAR, ForkSettings.Feature.SUMMON_STAFFS ),
		ALCHEMY  ( Section.GEAR, ForkSettings.Feature.ALCHEMY ),
		NODS     ( Section.GEAR, ForkSettings.Feature.NODS ),
		NIGHT    ( Section.WORLD, ForkSettings.Feature.DAY_NIGHT ),
		ELEMENTS ( Section.WORLD, ForkSettings.Feature.ELEMENT_COMBOS ),
		LIVING   ( Section.WORLD, null ),
		PATHS    ( Section.WORLD, null ),
		TEMPLE   ( Section.WORLD, ForkSettings.Feature.TEMPLE ),
		RIVALS   ( Section.WORLD, ForkSettings.Feature.RIVAL_BOSSES ),
		ABYSS    ( Section.WORLD, ForkSettings.Feature.ABYSS ),
		SEASONS  ( Section.WORLD, ForkSettings.Feature.SEASONS ),
		WORKSHOP ( Section.WORLD, ForkSettings.Feature.WORKSHOP ),
		LANTERN  ( Section.WORLD, ForkSettings.Feature.LANTERN_NIGHT );

		final Section section;
		final ForkSettings.Feature feature;
		Page( Section section, ForkSettings.Feature feature ){
			this.section = section;
			this.feature = feature;
		}

		boolean shown(){
			return feature == null || ForkSettings.on(feature);
		}

		Image icon(){
			switch (this){
				case STYLES:        return CombatStyle.Style.DOUBLE.icon();
				case ABILITIES:     return SkillsIndicator.icon();
				case PRESSURE:      return Icons.get(Icons.WARNING);
				case LOAD:          return new ItemSprite(ItemSpriteSheet.BACKPACK);
				case TOKENS:        return new ItemSprite(ForkItemSprites.FORK_TOKEN_POUCH);
				case NIGHT:         return new ItemSprite(ItemSpriteSheet.TORCH);
				case ELEMENTS:      return new ItemSprite(ItemSpriteSheet.POTION_CRIMSON);
				case GEMS:          return new ItemSprite(ForkItemSprites.FORK_GEM_RUBY);
				case ALCHEMY:       return new ItemSprite(ForkItemSprites.FORK_FISHER_STEW);
				case RELICS:        return new ItemSprite(ForkItemSprites.FORK_RELIC);
				case OATHS:         return QuestIcons.icon("oath");
				case ALLIES:        return new ItemSprite(ForkItemSprites.FORK_WHISTLE);
				case GEAR:          return new ItemSprite(ForkItemSprites.FORK_SHIELD_ROYAL);
				case DRAGONS:       return new ItemSprite(ForkItemSprites.FORK_PENDANT_FIRE);
				case PARRY:         return new ItemSprite(ForkItemSprites.FORK_PARRYING_DAGGER);
				case BOOKS:         return new ItemSprite(ForkItemSprites.FORK_BOOK_FIRE);
				case TEMPLE:        return Icons.get(Icons.STAIRS_GRASS);
				case SEASONS:       return new ItemSprite(ForkItemSprites.SEASON_CALENDAR);
				case WORKSHOP:      return new ItemSprite(ForkItemSprites.WORKSHOP_BELL);
				case RIVALS:        return Icons.get(Icons.SKULL);
				case NODS:          return new ItemSprite(ForkItemSprites.NOD_ROPE + 2);
				case STAFFS:        return new ItemSprite(ForkItemSprites.FORK_STAFF_SKELETON);
				case FAME:          return new ItemSprite(ItemSpriteSheet.GOLD);
				case ABYSS:         return Icons.get(Icons.STAIRS_CHASM);
				case LIVING:        return Icons.get(Icons.COMPASS);
				case MASTERY:       return new ItemSprite(ForkItemSprites.FORK_HALBERD);
				case PATHS: default: return Icons.get(Icons.STAIRS);
			}
		}

		String text( String part ){
			return Messages.get(ForkGuide.class, name().toLowerCase(java.util.Locale.ENGLISH) + part);
		}
	}

	//kept while the game is open, like the journal's other tabs
	private static Section current = Section.BASICS;

	/** WndJournal.GuideTab: one button for each part of the guide, instead of one very long list. */
	public static class Sections extends Component {

		private final Runnable onChange;
		private RedButton[] buttons;

		public Sections( Runnable onChange ){
			this.onChange = onChange;
		}

		@Override
		protected void createChildren() {
			buttons = new RedButton[Section.values().length];
			for (final Section s : Section.values()){
				buttons[s.ordinal()] = new RedButton(""){
					@Override
					protected void onClick() {
						current = s;
						onChange.run();
					}
					@Override
					protected String hoverText() {
						return title(s);
					}
				};
				buttons[s.ordinal()].icon(s.icon());
				add(buttons[s.ordinal()]);
			}
		}

		@Override
		protected void layout() {
			float w = width / buttons.length;
			for (int i = 0; i < buttons.length; i++){
				buttons[i].setRect(x + i*w, y, w, height);
				PixelScene.align(buttons[i]);
			}
		}

		//lists the pages of the chosen part. False for SPD's own guide, which the journal lists itself
		public boolean fill( ScrollingListPane list ){
			for (Section s : Section.values()){
				buttons[s.ordinal()].icon().alpha(s == current ? 1f : 0.4f);
			}
			if (current == Section.BASICS) return false;

			list.addTitle(title(current));
			for (Page p : Page.values()) if (p.section == current && p.shown()) list.addItem(item(p));
			list.scrollTo(0, 0);
			return true;
		}
	}

	private static String title( Section s ){
		return Messages.get(ForkGuide.class, "section_" + s.name().toLowerCase(java.util.Locale.ENGLISH));
	}

	private static ScrollingListPane.ListItem item( final Page p ){
		final String title = p.text("_title");
		return new ScrollingListPane.ListItem(p.icon(), null, title){
			@Override
			public boolean onClick( float x, float y ) {
				if (!inside(x, y)) return false;
				Sample.INSTANCE.play(Assets.Sounds.CLICK);
				ShatteredPixelDungeon.scene().addToFront(new WndStory(p.icon(), title, p.text("_body")));
				return true;
			}
		};
	}
}
