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

package com.shatteredpixel.shatteredpixeldungeon.fork.spd;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;

import java.util.ArrayList;
import java.util.Collections;

import static com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.*;

//The talents of the fork's classes and subclasses, which used to be extra cases inside the switches of SPD's
//Talent.initClassTalents and initSubclassTalents. Talent asks here first: true means the class is ours and its
//talents are in the list, false lets SPD's own switch run as SPD wrote it.
//(The talents themselves are enum constants and must stay in Talent.java: Java enums can't be extended elsewhere.)
public class TalentFork {

	public static boolean classTalents( HeroClass cls, int tier, ArrayList<Talent> tierTalents ){
		switch (tier){
			case 1: return tier1(cls, tierTalents);
			case 2: return tier2(cls, tierTalents);
			case 3: return tier3(cls, tierTalents);
			default: return false;
		}
	}

	private static boolean tier1( HeroClass cls, ArrayList<Talent> tierTalents ){
		switch (cls){
			case SORCERESS:
				Collections.addAll(tierTalents, SORC_HERBAL_MEAL, SORC_ALCHEMIST_EYE, SORC_SEED_HARVEST, SORC_QUICK_BREW);
				break;
			case EXILE:
				Collections.addAll(tierTalents, EXILE_HARD_DRINKER, EXILE_POLEARM_GRIP, EXILE_SALTED_MEAL, EXILE_MAGIC_SCORN);
				break;
			case NECROMANCER:
				Collections.addAll(tierTalents, NECRO_SOUL_HARVEST, NECRO_BONE_ARMOR, NECRO_GRAVE_MEAL, NECRO_DEATH_SENSE);
				break;
			case ELF:
				Collections.addAll(tierTalents, ELF_FOREST_GRACE, ELF_KEEN_EYES, ELF_LIGHT_MEAL, ELF_FIRST_SHOT);
				break;
			case GNOLL:
				Collections.addAll(tierTalents, GNOLL_RAW_MEAL, GNOLL_NOSE, GNOLL_PACK_HUNTER, GNOLL_THICK_HIDE);
				break;
			case DOCTOR:
				Collections.addAll(tierTalents, DOC_BROTH, DOC_DIAGNOSIS, DOC_STEADY_HANDS, DOC_BANDAGE);
				break;
			case HIGH_PRIEST:
				Collections.addAll(tierTalents, HP_FAST_MEAL, HP_DISCERN, HP_ZEAL, HP_FAITH);
				break;
			case CONJURER:
				Collections.addAll(tierTalents, CONJ_MEAL, CONJ_SCHOLAR, CONJ_BOND, CONJ_SHIELD);
				break;
			case TIME_SHIFTER:
				Collections.addAll(tierTalents, TIME_BITE, TIME_APPRAISER, TIME_SHRAPNEL, TIME_HEAD_START);
				break;
			case DEVOURER:
				Collections.addAll(tierTalents, DEV_IRON_GUT, DEV_NOSE, DEV_SNACK, DEV_EMPTY);
				break;
			case RAT_KING:
				Collections.addAll(tierTalents, ROYAL_MEAL, ROYAL_INTUITION, ROYAL_TEMPER, ROYAL_BARRIER);
				break;
			default:
				return false;
		}
		return true;
	}

	private static boolean tier2( HeroClass cls, ArrayList<Talent> tierTalents ){
		switch (cls){
			case SORCERESS:
				Collections.addAll(tierTalents, SORC_TONIC_MEAL, SORC_VENOM_RESIDUE, SORC_MIASMA_WALKER, SORC_ACRID_STRIKE, SORC_FUME_BURST);
				break;
			case EXILE:
				Collections.addAll(tierTalents, EXILE_CAMP_MEAL, EXILE_KEEP_BACK, EXILE_SCAVENGER, EXILE_SURVIVOR, EXILE_GRIT);
				break;
			case NECROMANCER:
				Collections.addAll(tierTalents, NECRO_MARROW_MEAL, NECRO_BONE_SPIKES, NECRO_GRAVE_SILENCE, NECRO_COMMANDER, NECRO_DARK_PACT);
				break;
			case ELF:
				Collections.addAll(tierTalents, ELF_MOON_MEAL, ELF_NATURE_TOUCH, ELF_FOOTWORK, ELF_THROWER, ELF_THORN_ARROW);
				break;
			case GNOLL:
				Collections.addAll(tierTalents, GNOLL_FEAST, GNOLL_THROWER, GNOLL_BLOODLUST, GNOLL_RUNNER, GNOLL_LOOTER);
				break;
			case DOCTOR:
				Collections.addAll(tierTalents, DOC_TONIC, DOC_VACCINE, DOC_ANATOMY, DOC_DISTILL, DOC_AUTOPSY);
				break;
			case HIGH_PRIEST:
				Collections.addAll(tierTalents, HP_COMMUNION, HP_SCRIPTURE, HP_GUIDANCE, HP_ASYLUM, HP_PILGRIM);
				break;
			case CONJURER:
				Collections.addAll(tierTalents, CONJ_STUDY_MEAL, CONJ_HASTE, CONJ_VIGOR, CONJ_ECHO, CONJ_LINK);
				break;
			case TIME_SHIFTER:
				Collections.addAll(tierTalents, TIME_LONG_LUNCH, TIME_GOOD_STEEL, TIME_SECOND_WIND, TIME_BACKSTEP, TIME_LOUD_TOCK);
				break;
			case DEVOURER:
				Collections.addAll(tierTalents, DEV_LEFTOVERS, DEV_GULP, DEV_TASTER, DEV_JAWS, DEV_PREDATOR);
				break;
			case RAT_KING:
				Collections.addAll(tierTalents, ROYAL_BANQUET, ROYAL_BREW, ROYAL_TREASURE, ROYAL_SENSES, ROYAL_ARMS);
				break;
			default:
				return false;
		}
		return true;
	}

	private static boolean tier3( HeroClass cls, ArrayList<Talent> tierTalents ){
		switch (cls){
			case SORCERESS:
				Collections.addAll(tierTalents, SORC_TOXIC_TOUCH, SORC_NOXIOUS_AURA);
				break;
			case EXILE:
				Collections.addAll(tierTalents, EXILE_LONG_REACH, EXILE_SUNDER);
				break;
			case NECROMANCER:
				Collections.addAll(tierTalents, NECRO_HARDY_MINIONS, NECRO_CORPSE_BLIGHT);
				break;
			case ELF:
				Collections.addAll(tierTalents, ELF_TRUE_SHOT, ELF_SYLVAN_VEIL);
				break;
			case GNOLL:
				Collections.addAll(tierTalents, GNOLL_ECHO, GNOLL_SKULLCRACKER);
				break;
			case DOCTOR:
				Collections.addAll(tierTalents, DOC_LONG_SLEEP, DOC_TRANSFUSION);
				break;
			case HIGH_PRIEST:
				Collections.addAll(tierTalents, HP_LONG_BLESSING, HP_HOLY_FIRE);
				break;
			case CONJURER:
				Collections.addAll(tierTalents, CONJ_LEGION, CONJ_RECHARGE);
				break;
			case TIME_SHIFTER:
				Collections.addAll(tierTalents, TIME_THIRTEENTH, TIME_HEIRLOOM);
				break;
			case DEVOURER:
				Collections.addAll(tierTalents, DEV_LEGACY, DEV_PALATE);
				break;
			case RAT_KING:
				Collections.addAll(tierTalents, ROYAL_MIGHT, ROYAL_REACH);
				break;
			default:
				return false;
		}
		return true;
	}

	public static boolean subclassTalents( HeroSubClass cls, ArrayList<Talent> tierTalents ){
		switch (cls){
			case ASTROLOGER:
				Collections.addAll(tierTalents, ASTRO_STARLIGHT, ASTRO_OMEN, ASTRO_CONSTELLATION);
				break;
			case WITCH:
				Collections.addAll(tierTalents, WITCH_HEX_BREW, WITCH_DOUBLE_DISTILL, WITCH_CURSED_BLOOD);
				break;
			case LANCER:
				Collections.addAll(tierTalents, LANCER_PIERCE, LANCER_BRACE, LANCER_IMPALE);
				break;
			case DRUNKARD:
				Collections.addAll(tierTalents, DRUNK_BRAWLER, DRUNK_DEEP_GOURD, DRUNK_STAGGER);
				break;
			case LICH:
				Collections.addAll(tierTalents, LICH_LIFE_DRAIN, LICH_COLD_TOUCH, LICH_GRAVE_WARD);
				break;
			case BONELORD:
				Collections.addAll(tierTalents, BONELORD_LEGION, BONELORD_BONE_BURST, BONELORD_CRIPPLING_BONES);
				break;
			case SCOUT:
				Collections.addAll(tierTalents, SCOUT_SWIFT, SCOUT_TRAILBLAZER, SCOUT_HIT_AND_RUN);
				break;
			case SHAMAN:
				Collections.addAll(tierTalents, SHAMAN_STORM, SHAMAN_SPIRIT_MEND, SHAMAN_CHAIN);
				break;
			case KNIGHT:
				Collections.addAll(tierTalents, KNIGHT_DUEL, KNIGHT_BULWARK, KNIGHT_RIPOSTE);
				break;
			case SCRIBE:
				Collections.addAll(tierTalents, SCRIBE_RUNES, SCRIBE_WARD, SCRIBE_INK);
				break;
			case CRAWLER:
				Collections.addAll(tierTalents, CRAWLER_LONG, CRAWLER_AMBUSH, CRAWLER_SLIP);
				break;
			case CHASER:
				Collections.addAll(tierTalents, CHASER_SCENT, CHASER_SECOND_WIND, CHASER_TROPHY);
				break;
			case GUARDIAN:
				Collections.addAll(tierTalents, GUARD_WALL, GUARD_RETALIATE, GUARD_BROTHERS);
				break;
			case WITCHDOCTOR:
				Collections.addAll(tierTalents, WD_CURSE, WD_SPIRITS, WD_TOTEM);
				break;
			case SURGEON:
				Collections.addAll(tierTalents, SURG_PRECISION, SURG_ARTERY, SURG_FIELD);
				break;
			case PLAGUE_DOCTOR:
				Collections.addAll(tierTalents, PLAGUE_SPREAD, PLAGUE_WEAKEN, PLAGUE_HARVEST);
				break;
			case EXORCIST:
				Collections.addAll(tierTalents, EXO_BANISH, EXO_BRAND, EXO_WRATH);
				break;
			case ORACLE:
				Collections.addAll(tierTalents, ORA_MENDING, ORA_GUARD, ORA_FORESIGHT);
				break;
			case REAVER:
				Collections.addAll(tierTalents, REAV_FRENZY, REAV_BLOOD, REAV_STEP);
				break;
			case OCCULTIST:
				Collections.addAll(tierTalents, OCC_BLAST, OCC_SOULS, OCC_HEX);
				break;
			case TIMEBINDER:
				Collections.addAll(tierTalents, TIME_HEAVY, TIME_BORROWED, TIME_FROZEN);
				break;
			case SWIFTHAND:
				Collections.addAll(tierTalents, TIME_OVERWOUND, TIME_JUGGLER, TIME_DOUBLE_TOCK);
				break;
			case CHIMERA:
				Collections.addAll(tierTalents, CHIM_BLEND, CHIM_INSTINCT, CHIM_ADAPT);
				break;
			case GLUTTON:
				Collections.addAll(tierTalents, GLUT_MAW, GLUT_BULK, GLUT_ACID);
				break;
			case KING:
				Collections.addAll(tierTalents, CROWN_FIRST, CROWN_SECOND, CROWN_THIRD);
				break;
			default:
				return false;
		}
		return true;
	}
}
