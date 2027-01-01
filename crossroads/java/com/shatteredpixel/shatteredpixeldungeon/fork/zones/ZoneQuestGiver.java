package com.shatteredpixel.shatteredpixeldungeon.fork.zones;

import com.shatteredpixel.shatteredpixeldungeon.fork.cutscene.StoryScene;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.ForkQuests;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestMark;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestNPC;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.WndChooseReward;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.ForkZones.Zone;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ImpSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WandmakerSprite;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * The quest giver on the first floor of each alternate path. Its quest is worth as much as the
 * SPD quest of the floors the path runs alongside, so taking the alternate path is a fair trade:
 * kill the marked champion on this floor (or find what was lost on it), come back, and pick one reward of the same kind
 * the SPD quest gives (the Ghost's weapon or armor, the Wandmaker's wands, the Blacksmith's
 * smithing, the Imp's rings and the like; the Veil gets one too, at the Imp's level).
 * Quest key "zq_<zone id>": 0 = not offered, 1 = hunting, 2 = target dead, 3 = rewarded.
 */
public class ZoneQuestGiver extends QuestNPC {

	public String zoneId = "cisterns";
	private ArrayList<Item> rewards = null;

	public static String key( Zone z ){
		return "zq_" + z.id;
	}

	public void setZone( Zone z ){
		zoneId = z.id;
		spriteClass = spriteFor(zoneId);
	}

	public static Class<? extends com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite> spriteFor( String zoneId ){
		switch (zoneId){
			case "cisterns":   return GhostSprite.class;
			case "quarantine": return WandmakerSprite.class;
			case "volcanic":   return BlacksmithSprite.class;
			case "cold":       return ImpSprite.class;
			default:           return NpcSprites.Adventurer.class;
		}
	}

	private String questKey(){
		return "zq_" + zoneId;
	}

	@Override
	public String name() {
		return Messages.get(this, "name_" + zoneId);
	}

	@Override
	public String description() {
		return Messages.get(this, "desc_" + zoneId);
	}

	private String line( String what, Object... args ){
		return Messages.get(this, zoneId + "_" + what, args);
	}

	//these two want things found instead of a creature killed
	private boolean gathers(){
		return zoneId.equals("quarantine") || zoneId.equals("veil");
	}

	private String reminder(){
		//runs that took the errand when it was a hunt still have their marked creature
		if (gathers() && QuestMark.target(questKey()) != null) return Messages.get(QuestMark.class, "desc");
		return line("reminder", com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestPiece.left(questKey()));
	}

	@Override
	protected void talk() {
		QuestMark.checkLost(questKey());
		final int q = ForkQuests.get(questKey());
		if (q == 0){
			ask(line("intro"), new OptionHandler() {
				@Override
				public void onPick( int index ) {
					if (index != 0) return;
					if (gathers() ? com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestPiece.scatter(questKey(), pos)
							: QuestMark.markTarget(questKey(), pos, true) != null){
						ForkQuests.set(questKey(), 1);
						ForkQuests.log(questKey(), Dungeon.depth);
						GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest(ZoneQuestGiver.this, line("start")));
					} else {
						say("none");
					}
				}
			}, txt("opt_accept"), txt("opt_bye"));
		} else if (q == 1){
			//pieces out of reach, or gone, are put where the hero can get to them
			int back = gathers() ? com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestPiece.recover(questKey(), pos) : 0;
			String text = reminder();
			if (back > 0) text += "\n\n" + Messages.get(com.shatteredpixel.shatteredpixeldungeon.fork.quests.QuestPiece.class, "recovered", back);
			GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest(this, opening(text)));
		} else if (q == 2){
			if (rewards == null) rewards = makeRewards(zoneId);
			GameScene.show(new WndChooseReward(sprite(), Messages.titleCase(name()), opening(line("reward")), rewards,
					new WndChooseReward.Listener() {
						@Override
						public void onChosen( Item item ) {
							ForkQuests.set(questKey(), 3);
							ForkQuests.finish(questKey());
							rewards = null;
							WndChooseReward.grant(item);
							yell(line("farewell"));
							if (zoneId.equals("veil")) StoryScene.LAMP.play(skipped -> {});
						}
					}));
		} else {
			GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest(this,
					opening(line(zoneId.equals("quarantine") && ForkQuests.get(zoneId) == 2 ? "after" : "done"))));
		}
	}

	//the reward options, matched to the SPD quest of the region
	public static ArrayList<Item> makeRewards( String zoneId ){
		ArrayList<Item> list = new ArrayList<>();
		switch (zoneId){
			case "cisterns": default: {
				//like the Ghost: a weapon or an armor, tier 2-5, +0 to +3, 20% enchanted
				int level = Random.chances(new float[]{10, 6, 3, 1});
				Armor armor;
				switch (Random.chances(new float[]{0, 0, 10, 6, 3, 1})){
					default: case 2: armor = new LeatherArmor(); break;
					case 3: armor = new MailArmor(); break;
					case 4: armor = new ScaleArmor(); break;
					case 5: armor = new PlateArmor(); break;
				}
				Weapon weapon = (Weapon) Generator.random(Generator.wepTiers[Random.chances(new float[]{0, 0, 10, 6, 3, 1}) - 1]);
				weapon.level(0);
				weapon.enchant(null);
				armor.inscribe(null);
				weapon.upgrade(level);
				armor.upgrade(level);
				if (Random.Int(5) == 0){
					weapon.enchant();
					armor.inscribe();
				}
				list.add(weapon);
				list.add(armor);
				break;
			}
			case "quarantine": {
				//like the Wandmaker: two different wands at +1
				Wand w1 = (Wand) Generator.random(Generator.Category.WAND);
				Wand w2;
				do {
					w2 = (Wand) Generator.random(Generator.Category.WAND);
				} while (w2.getClass() == w1.getClass());
				for (Wand w : new Wand[]{w1, w2}){
					w.level(0);
					w.upgrade();
					w.curCharges = w.maxCharges;
					list.add(w);
				}
				break;
			}
			case "volcanic": {
				//like the Blacksmith's favours: smithing worth about two upgrades
				list.add(new ScrollOfUpgrade().quantity(2));
				Weapon w = (Weapon) Generator.random(Generator.Category.WEP_T4);
				w.level(0);
				w.enchant(null);
				w.upgrade(2);
				list.add(w);
				Armor a = new ScaleArmor();
				a.upgrade(2);
				list.add(a);
				break;
			}
			case "cold": case "veil": {
				//like the Imp: a ring, a strong weapon, an armor or a wand, all at +2 to +4
				Item ring = Generator.random(Generator.Category.RING);
				ring.level(Random.IntRange(2, 4));
				list.add(ring);
				if (zoneId.equals("veil")){
					Artifact art = Generator.randomArtifact();
					if (art != null){
						art.identify(false);
						art.transferUpgrade(5);
						list.add(art);
					}
				}
				list.add(((Weapon) Generator.random(Generator.Category.WEP_T5)).enchant().identify(false).level(Random.IntRange(2, 4)));
				list.add(new PlateArmor().inscribe().identify(false).level(Random.IntRange(2, 4)));
				Wand w = (Wand) Generator.random(Generator.Category.WAND);
				w.identify(false).level(Random.IntRange(2, 4));
				w.curCharges = w.maxCharges;
				list.add(w);
				break;
			}
		}
		for (Item i : list){
			i.cursed = false;
		}
		return list;
	}

	private static final String ZONE = "zone_id";
	private static final String REWARDS = "rewards";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(ZONE, zoneId);
		if (rewards != null) bundle.put(REWARDS, rewards);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		zoneId = bundle.getString(ZONE);
		spriteClass = spriteFor(zoneId);
		if (bundle.contains(REWARDS)){
			rewards = new ArrayList<>();
			for (Bundlable b : bundle.getCollection(REWARDS)) rewards.add((Item) b);
		}
	}
}
