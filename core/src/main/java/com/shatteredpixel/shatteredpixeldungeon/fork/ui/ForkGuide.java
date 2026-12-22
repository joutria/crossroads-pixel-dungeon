package com.shatteredpixel.shatteredpixeldungeon.fork.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestIcons;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

/**
 * Guide pages for the fork's own systems, listed under the Adventurer's Guide in the journal.
 * They need no finding, so games already in progress have them too. They are not part of
 * Document, whose pages are saved and count towards badges. A page is hidden while its system is off.
 */
public class ForkGuide {

	private enum Page {
		PRESSURE ( ForkSettings.Feature.PRESSURE ),
		LOAD     ( ForkSettings.Feature.BIG_BACKPACK ),
		TOKENS   ( ForkSettings.Feature.TOKEN_POUCH ),
		NIGHT    ( ForkSettings.Feature.DAY_NIGHT ),
		ELEMENTS ( ForkSettings.Feature.ELEMENT_COMBOS ),
		GEMS     ( ForkSettings.Feature.GEMS ),
		ALCHEMY  ( ForkSettings.Feature.ALCHEMY ),
		RELICS   ( ForkSettings.Feature.RELICS_BLESSING ),
		OATHS    ( ForkSettings.Feature.OATHS ),
		ALLIES   ( ForkSettings.Feature.ALLY_ORDERS ),
		DRAGONS  ( ForkSettings.Feature.DRAGONS ),
		GEAR     ( ForkSettings.Feature.GEAR_SLOTS ),
		PARRY    ( ForkSettings.Feature.PARRY ),
		BOOKS    ( ForkSettings.Feature.SPELL_BOOKS ),
		STAFFS   ( ForkSettings.Feature.SUMMON_STAFFS ),
		FAME     ( ForkSettings.Feature.FAME ),
		LIVING   ( null ),
		MASTERY  ( ForkSettings.Feature.MASTERIES ),
		PATHS    ( null ),
		TEMPLE   ( ForkSettings.Feature.TEMPLE ),
		RIVALS   ( ForkSettings.Feature.RIVAL_BOSSES ),
		NODS     ( ForkSettings.Feature.NODS ),
		ABYSS    ( ForkSettings.Feature.ABYSS );

		final ForkSettings.Feature feature;
		Page( ForkSettings.Feature feature ){ this.feature = feature; }

		boolean shown(){
			return feature == null || ForkSettings.on(feature);
		}

		Image icon(){
			switch (this){
				case PRESSURE:      return Icons.get(Icons.WARNING);
				case LOAD:          return new ItemSprite(ItemSpriteSheet.BACKPACK);
				case TOKENS:        return new ItemSprite(ItemSpriteSheet.FORK_TOKEN_POUCH);
				case NIGHT:         return new ItemSprite(ItemSpriteSheet.TORCH);
				case ELEMENTS:      return new ItemSprite(ItemSpriteSheet.POTION_CRIMSON);
				case GEMS:          return new ItemSprite(ItemSpriteSheet.FORK_GEM_RUBY);
				case ALCHEMY:       return new ItemSprite(ItemSpriteSheet.FORK_FISHER_STEW);
				case RELICS:        return new ItemSprite(ItemSpriteSheet.FORK_RELIC);
				case OATHS:         return QuestIcons.icon("oath");
				case ALLIES:        return new ItemSprite(ItemSpriteSheet.FORK_WHISTLE);
				case GEAR:          return new ItemSprite(ItemSpriteSheet.FORK_SHIELD_ROYAL);
				case DRAGONS:       return new ItemSprite(ItemSpriteSheet.FORK_PENDANT_FIRE);
				case PARRY:         return new ItemSprite(ItemSpriteSheet.FORK_PARRYING_DAGGER);
				case BOOKS:         return new ItemSprite(ItemSpriteSheet.FORK_BOOK_FIRE);
				case TEMPLE:        return Icons.get(Icons.STAIRS_GRASS);
				case RIVALS:        return Icons.get(Icons.SKULL);
				case NODS:          return new ItemSprite(ItemSpriteSheet.NOD_ROPE + 2);
				case STAFFS:        return new ItemSprite(ItemSpriteSheet.FORK_STAFF_SKELETON);
				case FAME:          return new ItemSprite(ItemSpriteSheet.GOLD);
				case ABYSS:         return Icons.get(Icons.STAIRS_CHASM);
				case LIVING:        return Icons.get(Icons.COMPASS);
				case MASTERY:       return new ItemSprite(ItemSpriteSheet.FORK_HALBERD);
				case PATHS: default: return Icons.get(Icons.STAIRS);
			}
		}

		String text( String part ){
			return Messages.get(ForkGuide.class, name().toLowerCase(java.util.Locale.ENGLISH) + part);
		}
	}

	//WndJournal.GuideTab, after SPD's own pages
	public static void addTo( ScrollingListPane list ){
		list.addTitle(Messages.get(ForkGuide.class, "title"));
		for (final Page p : Page.values()){
			if (!p.shown()) continue;
			final String title = p.text("_title");
			list.addItem(new ScrollingListPane.ListItem(p.icon(), null, title){
				@Override
				public boolean onClick( float x, float y ) {
					if (!inside(x, y)) return false;
					Sample.INSTANCE.play(Assets.Sounds.CLICK);
					ShatteredPixelDungeon.scene().addToFront(new WndStory(p.icon(), title, p.text("_body")));
					return true;
				}
			});
		}
	}
}
