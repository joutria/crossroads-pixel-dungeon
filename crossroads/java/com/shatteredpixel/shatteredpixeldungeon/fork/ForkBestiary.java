package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoDM300;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoGoo;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoKing;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoTengu;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.EchoYog;
import com.shatteredpixel.shatteredpixeldungeon.fork.elements.ElementWeakness;
import com.shatteredpixel.shatteredpixeldungeon.fork.items.relics.Relic;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.GlowWorm;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.WandGuard;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Hunter;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.LostAdventurer;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Prisoner;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.SisterAsh;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.WanderingAlchemist;
import com.shatteredpixel.shatteredpixeldungeon.fork.echoes.Chronicler;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.AshBat;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.MagmaColossus;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.Salamander;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants.BruteThrower;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants.GnollSlinger;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants.MonkShuriken;
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.variants.SkeletonArcher;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopMobs;
import com.watabou.noosa.Game;
import com.watabou.utils.Random;

/**
 * Bestiary additions: the fork's own creatures get entries, and every enemy entry shows
 * more as you kill more of them (5: stats, 15: weaknesses, 30: relic odds). It reveals
 * information only, never power, as Jose asked.
 */
public class ForkBestiary {

	public static final int STUDIED = 5, KNOWN = 15, MASTERED = 30;

	public static Class<?>[] regional(){
		return new Class<?>[]{ Salamander.class,
				GnollSlinger.class, SkeletonArcher.class, BruteThrower.class, MonkShuriken.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MudSlug.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Leech.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MadAlchemist.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.mobs.GuardDog.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.mobs.MinerMole.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Gargoyle.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.mobs.CourtMage.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.mobs.Shade.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.mobs.SoulEater.class };
	}

	public static Class<?>[] rare(){
		return new Class<?>[]{ WandGuard.class, GlowWorm.class };
	}

	public static Class<?>[] quest(){
		return new Class<?>[]{ AshBat.class, MagmaColossus.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.zones.ElectricEel.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.zones.EelMother.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.zones.InfectedPatient.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.zones.PlagueDoctor.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.zones.GasKeeper.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.zones.FrostWraith.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.zones.FrostGuardian.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.zones.VeilStalker.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.zones.ShadowLord.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.HollowKnight.class,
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
				com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodMobs.SmallBat.class,
				WorkshopMobs.Snowman.class, WorkshopMobs.Snowling.class, WorkshopMobs.Wolf.class, WorkshopMobs.Biter.class,
				WorkshopMobs.PaperBird.class, WorkshopMobs.TinSoldier.class, WorkshopMobs.WindUp.class,
				WorkshopMobs.CoalImp.class, WorkshopMobs.Helper.class, WorkshopMobs.Bell.class, WorkshopMobs.Grumbler.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.LionHead.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.ColdWisp.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.SteamSpirit.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.Dumpling.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.SparkImp.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.StoneGuardian.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternMobs.Cub.class };
	}

	public static Class<?>[] bosses(){
		return new Class<?>[]{ EchoGoo.class, EchoTengu.class, EchoDM300.class, EchoKing.class, EchoYog.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.rivals.CrivusFruit.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.rivals.DiamondKnight.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.rivals.DwarfGeneral.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.rivals.Cerberus.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.workshop.Krampus.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.lantern.Nian.class };
	}

	public static Class<?>[] neutral(){
		return new Class<?>[]{ SisterAsh.class, Hunter.class, Prisoner.class, LostAdventurer.class,
				WanderingAlchemist.class, Chronicler.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.quests.Gambler.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.quests.Cartographer.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.quests.Tamer.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.quests.Bard.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.quests.RelicTrader.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.fate.Pet.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodProps.RetiredGuard.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodProps.GoatLady.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.nods.NodProps.Suspect.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopProps.CagedElf.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.workshop.WorkshopProps.Santa.class,
				com.shatteredpixel.shatteredpixeldungeon.fork.lantern.LanternProps.Lin.class };
	}

	//lowest and highest of a sample of hits, or null if this creature's damage isn't known outside of a level.
	// The journal's creatures are bare: statues, for one, have no weapon until a level gives them one
	private static int[] damageRange( Mob mob ){
		if (mob instanceof Statue && ((Statue) mob).weapon() == null) return null;
		int min = Integer.MAX_VALUE, max = 0;
		Random.pushGenerator(1234);
		try {
			for (int i = 0; i < 40; i++){
				int d = mob.damageRoll();
				min = Math.min(min, d);
				max = Math.max(max, d);
			}
		} catch (RuntimeException e){
			//a missing number is better than a journal that crashes
			Game.reportException(e);
			return null;
		} finally {
			Random.popGenerator();
		}
		return new int[]{ min, max };
	}

	//WndJournal: extra lines for an enemy entry, by how many of them you have killed
	public static String knowledge( Mob mob, int kills ){
		if (!ForkSettings.on(ForkSettings.Feature.BESTIARY_KNOWLEDGE) || mob == null) return "";
		if (mob.alignment != Char.Alignment.ENEMY) return "";
		StringBuilder sb = new StringBuilder();
		if (kills >= STUDIED){
			int[] dmg = damageRange(mob);
			sb.append("\n\n").append(dmg == null
					? Messages.get(ForkBestiary.class, "stats_varies", mob.HT, mob.defenseSkill)
					: Messages.get(ForkBestiary.class, "stats", mob.HT, dmg[0], dmg[1], mob.defenseSkill));
		} else {
			sb.append("\n\n").append(Messages.get(ForkBestiary.class, "next", STUDIED));
			return sb.toString();
		}
		if (kills >= KNOWN){
			ElementWeakness.Element e = ElementWeakness.weaknessOf(mob);
			String weak = e == null ? Messages.get(ForkBestiary.class, "none")
					: Messages.get(ForkBestiary.class, "el_" + e.name().toLowerCase());
			sb.append("\n").append(Messages.get(ForkBestiary.class, "weakness", weak));
			StringBuilder imm = new StringBuilder();
			Class<?>[][] checks = {
					{com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning.class},
					{com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas.class},
					{com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost.class},
					{com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity.class},
					{com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison.class},
					{com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis.class}};
			String[] names = {"el_fire", "el_gas", "el_frost", "el_shock", "el_poison", "el_paralysis"};
			for (int i = 0; i < checks.length; i++){
				if (mob.isImmune(checks[i][0])){
					if (imm.length() > 0) imm.append(", ");
					imm.append(Messages.get(ForkBestiary.class, names[i]));
				}
			}
			if (imm.length() > 0) sb.append("\n").append(Messages.get(ForkBestiary.class, "immune", imm));
		} else {
			sb.append("\n").append(Messages.get(ForkBestiary.class, "next", KNOWN));
			return sb.toString();
		}
		if (kills >= MASTERED){
			int pct = Math.round(Relic.DROP_CHANCE * 100);
			if (Char.hasProp(mob, Char.Property.MINIBOSS)) pct = 25;
			if (Char.hasProp(mob, Char.Property.BOSS)) pct = 100;
			sb.append("\n").append(Messages.get(ForkBestiary.class, "relic", pct));
		} else {
			sb.append("\n").append(Messages.get(ForkBestiary.class, "next", MASTERED));
		}
		return sb.toString();
	}
}
