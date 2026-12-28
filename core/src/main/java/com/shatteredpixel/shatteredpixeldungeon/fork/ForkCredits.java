/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Pixel dungeon fork additions
 * Copyright (C) 2026 fork contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

/**
 * Who the fork's borrowed art and mechanics come from, for the About screen. The full list, with what comes from
 * each one and under which license, is CREDITS.md. All of these are GPL-3.0.
 */
public class ForkCredits {

	public static final String LICENSE = "https://www.gnu.org/licenses/gpl-3.0.html";
	public static final String DETAILS = ForkLinks.REPO + "/blob/master/CREDITS.md";

	//AboutScene's CreditsBlock constructor, which is private to that scene
	public interface Block {
		Component make( boolean large, int highlight, String title, Image avatar, String body, String linkText, String linkUrl );
	}

	//The fork's credits at the top of the About screen, which used to be written inside AboutScene.
	//Returns where SPD's own credits start, under them
	public static float addCredits( Component content, float left, float top, float colWidth, Block block ){
		Component fork = block.make(true, Window.TITLE_COLOR,
				"Crossroads Pixel Dungeon",
				new Image(ForkAssets.Custom.ICON_CROSSROADS),
				Messages.get(ForkLinks.class, "about"),
				Messages.get(ForkLinks.class, "code"),
				ForkLinks.REPO);
		fork.setRect(left, top, colWidth, 0);
		content.add(fork);

		Component license = block.make(true, Window.TITLE_COLOR,
				null,
				null,
				Messages.get(ForkCredits.class, "license"),
				"gnu.org/licenses/gpl-3.0",
				ForkCredits.LICENSE);
		license.setRect(fork.left(), fork.bottom() + 6, colWidth, 0);
		content.add(license);

		Component thanks = block.make(true, Window.TITLE_COLOR,
				Messages.get(ForkCredits.class, "thanks"),
				null,
				Messages.get(ForkCredits.class, "thanks_desc"),
				null,
				null);
		thanks.setRect(fork.left(), license.bottom() + 8, colWidth, 0);
		content.add(thanks);

		Component versions = block.make(true, Window.TITLE_COLOR,
				Messages.get(ForkCredits.class, "versions"),
				null,
				Messages.get(ForkCredits.class, "versions_desc"),
				Messages.get(ForkCredits.class, "details"),
				ForkCredits.DETAILS);
		versions.setRect(fork.left(), thanks.bottom() + 8, colWidth, 0);
		content.add(versions);

		//two in each row, and each row under the tallest of the one before
		float rowTop = versions.bottom() + 6, rowBottom = rowTop;
		for (int i = 0; i < ForkCredits.VERSIONS.length; i++){
			String[] v = ForkCredits.VERSIONS[i];
			if (i % 2 == 0) rowTop = i == 0 ? rowTop : rowBottom + 6;
			Component version = block.make(false, Window.TITLE_COLOR, v[0], null, v[1], v[2], v[3]);
			version.setRect(fork.left() + (i % 2)*(colWidth/2f + 2), rowTop, colWidth/2f - 2, 0);
			content.add(version);
			rowBottom = Math.max(i % 2 == 0 ? 0 : rowBottom, version.bottom());
		}

		Component nods = block.make(true, Window.TITLE_COLOR,
				null,
				null,
				Messages.get(ForkCredits.class, "nods"),
				null,
				null);
		nods.setRect(fork.left(), rowBottom + 8, colWidth, 0);
		content.add(nods);

		return nods.bottom() + 4;
	}

	//title, people, text of the link, address. Two in each row of the screen
	public static final String[][] VERSIONS = {
			{ "Darkest Pixel Dungeon", "Egoal, Dasffafa",
					"github.com/egoal", "https://github.com/egoal/darkest-pixel-dungeon" },
			{ "Remixed Dungeon", "NYRDS, ThEnigma314, Pavel Provotorov",
					"github.com/NYRDS", "https://github.com/NYRDS/remixed-dungeon" },
			{ "Re-ARranged Pixel Dungeon", "Cocoa",
					"github.com/Hoto-Mocha", "https://github.com/Hoto-Mocha/Re-ARranged-Pixel-Dungeon" },
			{ "Cursed Pixel Dungeon", "Samuel Braithwaite, Ømicrónrg9, krauzxe",
					"github.com/Smujb", "https://github.com/Smujb/cursed-pixel-dungeon" },
			{ "Magic Ling Pixel Dungeon", "JDSA Ling, Tianscar, Danicel Clan, Complexx, REN, Om9...",
					"github.com/LingASDJ", "https://github.com/LingASDJ/Magic_Ling_Pixel_Dungeon" },
			{ "Summoning Pixel Dungeon", "Trashbox Bobylev, krauzxe, MarshalldotEXE, RavenWolf",
					"github.com/Trashbox...", "https://github.com/TrashboxBobylev/Summoning-Pixel-Dungeon" },
			{ "Rat King Pixel Dungeon 2", "Zrp200",
					"github.com/Zrp200", "https://github.com/Zrp200/rkpd2" },
			{ "Rat King Splash Art", "Prolich Art",
					"artstation.com/prolichart", "https://www.artstation.com/prolichart" },
			{ "Renewed Pixel Dungeon", "RetroDevXP",
					"github.com/RetroDevXP", "https://github.com/RetroDevXP/renewed-pixel-dungeon" },
			{ "Yet Another Pixel Dungeon", "ConsideredHamster, Bgnu-Thun, JleHuBbluKoT",
					"github.com/Considered...", "https://github.com/ConsideredHamster/YetAnotherPixelDungeon" },
	};
}
