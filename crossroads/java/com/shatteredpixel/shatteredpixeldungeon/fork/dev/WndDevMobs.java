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


package com.shatteredpixel.shatteredpixeldungeon.fork.dev;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Acidic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredBrute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bandit;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CausticSlime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM201;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollExile;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HermitCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Senior;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.SpectralNecromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ExplosiveBarrel;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.AbyssWarrior;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.GlowWorm;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.WandGuard;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.utils.Reflection;

/**
 * Dev menu: pick an enemy, then tap a tile to spawn it there, awake and heading for you.
 * "Force cunning" makes it avoid hazards and flee smartly, like the fork's cunning enemies.
 */
public class WndDevMobs extends Window {

	private static final int WIDTH = 120;

	//remembered while the game runs, so repeated spawns keep the same choice
	private static boolean forceCunning = false;

	@SuppressWarnings("unchecked")
	static final Class<? extends Mob>[][] GROUPS = new Class[][]{
			//sewers
			{ Rat.class, Albino.class, Snake.class, Gnoll.class, GnollExile.class, Swarm.class,
					Crab.class, HermitCrab.class, Slime.class, CausticSlime.class },
			//prison
			{ Skeleton.class, Thief.class, Bandit.class, DM100.class, Guard.class,
					Necromancer.class, SpectralNecromancer.class },
			//caves
			{ Bat.class, Brute.class, ArmoredBrute.class, Shaman.RedShaman.class, Shaman.BlueShaman.class,
					Shaman.PurpleShaman.class, Spinner.class, DM200.class, DM201.class },
			//city
			{ Ghoul.class, Elemental.FireElemental.class, Elemental.FrostElemental.class,
					Elemental.ShockElemental.class, Elemental.ChaosElemental.class, Warlock.class,
					Monk.class, Senior.class, Golem.class },
			//halls
			{ Succubus.class, Eye.class, Scorpio.class, Acidic.class, RipperDemon.class },
			//other
			{ Piranha.class, Wraith.class, ExplosiveBarrel.class },
			//fork enemies and allies
			{ WandGuard.class, GlowWorm.class, AbyssWarrior.class, AbyssWarrior.Hostile.class },
			//small variants with a ranged shot
			{ com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants.GnollSlinger.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants.SkeletonArcher.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants.BruteThrower.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants.MonkShuriken.class },
			//new enemies on the normal path
			{ com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MudSlug.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Leech.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MadAlchemist.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.mobs.GuardDog.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MinerMole.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Gargoyle.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.mobs.CourtMage.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Shade.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.mobs.SoulEater.class },
			//the newer zones and their mini bosses
			{ com.shatteredpixel.shatteredpixeldungeon.fork.zones.ElectricEel.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.zones.EelMother.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.zones.InfectedPatient.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.zones.PlagueDoctor.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.zones.GasKeeper.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.zones.FrostWraith.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.zones.FrostGuardian.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.zones.VeilStalker.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.zones.ShadowLord.class },
			//volcanic rifts and the old bosses of the echoes
			{ com.shatteredpixel.shatteredpixeldungeon.fork.zones.Salamander.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.zones.AshBat.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.zones.MagmaColossus.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoGoo.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoTengu.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoDM300.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoKing.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoYog.class },
			//the Abyss and its guardian
			{ com.shatteredpixel.shatteredpixeldungeon.fork.abyss.AbyssMobs.SpectralRat.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.abyss.AbyssMobs.Phantom.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.abyss.AbyssMobs.DarkElf.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.abyss.AbyssMobs.Blinker.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.abyss.AbyssMobs.Drake.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.abyss.AbyssSpawner.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.abyss.AbyssNightmare.class },
			//the challenges of the nods to famous games
			{ com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.HollowKnight.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.Sleeper.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.Vampire.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.HatMage.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.DragonPig.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.ExSoldier.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.StoneGuard.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.Impostor.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.Watchman.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.LabBeast.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.Fizzler.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.MazeGhost.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.SmallBat.class },
			//quest NPCs
			{ com.shatteredpixel.shatteredpixeldungeon.fork.quests.SisterAsh.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.quests.Hunter.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.quests.Prisoner.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.quests.LostAdventurer.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.quests.WanderingAlchemist.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.quests.FallenEcho.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.echoes.Chronicler.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.oaths.OathAltar.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.quests.Gambler.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.quests.Cartographer.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.quests.Tamer.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.quests.Bard.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.quests.RelicTrader.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.quests.Recruiter.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.fate.Mercenary.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.fate.Pet.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.allies.Captive.DevSample.class },
			//the rivals
			{ com.shatteredpixel.shatteredpixeldungeon.fork.rivals.CrivusFruit.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.rivals.DiamondKnight.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.rivals.DwarfGeneral.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.rivals.Cerberus.class },
			//Santa's workshop
			{ com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopMobs.Snowman.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopMobs.Wolf.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopMobs.Biter.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopMobs.PaperBird.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopMobs.TinSoldier.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopMobs.WindUp.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopMobs.CoalImp.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopMobs.Helper.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopMobs.Grumbler.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Krampus.class },
			//Lantern Night
			{ com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.LionHead.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.ColdWisp.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.SteamSpirit.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.Dumpling.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.SparkImp.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.StoneGuardian.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.Cub.class,
					com.shatteredpixel.shatteredpixeldungeon.fork.lantern.Nian.class }
	};

	static final String[] GROUP_KEYS = new String[]{
			"mobs_sewers", "mobs_prison", "mobs_caves", "mobs_city", "mobs_halls", "mobs_other", "mobs_fork", "mobs_variants", "mobs_regional", "mobs_new_zones", "mobs_zones", "mobs_abyss", "mobs_nods", "mobs_npcs", "mobs_rivals", "mobs_workshop", "mobs_lantern"
	};

	public WndDevMobs(){
		super();

		int height = (int)Math.min(200, PixelScene.uiCamera.height * 0.8f);

		CheckBox cunning = new CheckBox( Messages.get(DevMenu.class, "force_cunning") ){
			@Override
			protected void onClick() {
				super.onClick();
				forceCunning = checked();
			}
		};
		cunning.checked(forceCunning);
		cunning.setRect(0, 0, WIDTH, 16);
		add(cunning);

		ScrollingListPane list = new ScrollingListPane();
		add(list);

		list.addTitle(Messages.get(DevMenu.class, "mobs_hint"));

		for (int g = 0; g < GROUPS.length; g++){
			list.addTitle(Messages.get(DevMenu.class, GROUP_KEYS[g]));
			for (final Class<? extends Mob> cls : GROUPS[g]){
				Mob sample = Reflection.newInstance(cls);
				if (sample == null) continue;
				final Mob shown = sample;
				list.addItem(new ScrollingListPane.ListItem(sample.sprite(), null,
						Messages.titleCase(sample.name())){
					private final DevHover hover = new DevHover(firstSentence(shown.description()));
					{ add(hover); }

					@Override
					protected void layout() {
						super.layout();
						hover.setRect(x, y, width, height);
					}

					@Override
					public boolean onClick( float x, float y ) {
						if (inside(x, y)) {
							pick(shown, new Runnable() {
								@Override
								public void run() {
									hide();
								}
							});
							return true;
						}
						return false;
					}
				});
			}
		}

		resize(WIDTH, height);
		list.setRect(0, cunning.bottom() + 2, WIDTH, height - cunning.bottom() - 2);
	}

	private static String firstSentence( String s ){
		int dot = s.indexOf(". ");
		return dot > 0 && dot < 140 ? s.substring(0, dot + 1) : (s.length() > 140 ? s.substring(0, 140) + "..." : s);
	}

	//describes it first; placing it (and picking the tile) can still be cancelled
	static void pick( final Mob shown, final Runnable closeList ){
		WndDevPick.show(shown.sprite(), shown.name(), shown.description(),
				Messages.get(DevMenu.class, "place"), new Runnable() {
					@Override
					public void run() {
						closeList.run();
						pickCell(shown.getClass());
					}
				}, null);
	}

	static void pickCell( final Class<? extends Mob> cls ){
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect( Integer cell ) {
				if (cell != null) DevMenu.spawnMob(cls, cell, forceCunning);
			}
			@Override
			public String prompt() {
				return Messages.get(DevMenu.class, "spawn_prompt");
			}
		});
	}
}
