package checks;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.watabou.utils.Bundle;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A new Shattered release adds things in the middle of lists that saved games keep by place (Jose, Dec 28 2026: "We need to
 * prepare, standardize and adapt for these type of situations"). These load a run saved before a thing existed: today's
 * save with that thing taken out, which is what a run looks like the day the release that adds it is merged.
 */
public class NewReleaseTest extends Check {

	private static final Generator.Category ARTIFACT = Generator.Category.ARTIFACT;

	@BeforeClass
	public static void start() throws Exception {
		Arena.start();
	}

	@Before
	public void run() throws Exception {
		Arena.floor(HeroClass.WARRIOR, 1, 1);
	}

	/** Every category, with each of its things in turn being the new one. */
	@Test
	public void aNewThingMovesNobodyElsesChance(){
		for (Generator.Category cat : Generator.Category.values()){
			if (cat.defaultProbs == null) continue;
			for (int added = 0; added < cat.classes.length; added++){
				mark(cat);
				float[] before = cat.probs.clone();
				Bundle old = saved();
				String key = cat.name().toLowerCase() + "_probs";
				old.put(key, without(old.getFloatArray(key), added));
				List<String> names = new ArrayList<>(Arrays.asList(old.getStringArray("fork_loot_" + cat.name())));
				names.remove(added);
				old.put("fork_loot_" + cat.name(), names.toArray(new String[0]));

				Generator.restoreFromBundle(old);
				before[added] = (cat.using2ndProbs ? cat.defaultProbs2 : cat.defaultProbs)[added];
				Assert.assertArrayEquals(cat + " when " + cat.classes[added].getSimpleName() + " is new", before, cat.probs, 0f);
			}
		}
	}

	/** Runs saved before the names were written down: only artifacts matter there, as each comes out once. */
	@Test
	public void olderRunsKeepTheirArtifactsToo(){
		mark(ARTIFACT);
		float[] before = ARTIFACT.probs.clone();
		Bundle old = saved();
		old.remove("fork_loot_ARTIFACT");
		Generator.restoreFromBundle(old);
		Assert.assertArrayEquals("the same version", before, ARTIFACT.probs, 0f);

		//one more artifact of ours since then
		old.put("artifact_probs", Arrays.copyOf(before, before.length - 1));
		Generator.restoreFromBundle(old);
		before[before.length - 1] = ARTIFACT.defaultProbs[before.length - 1];
		Assert.assertArrayEquals("with one more of ours", before, ARTIFACT.probs, 0f);

		//one more of Shattered's, in the middle of its own: what the day of the merge looks like
		mark(ARTIFACT);
		Class<?>[] classes = ARTIFACT.classes;
		float[] normal = ARTIFACT.defaultProbs.clone(), saved = ARTIFACT.probs.clone();
		int at = Arrays.asList(classes).indexOf(SkeletonKey.class);
		old.put("artifact_probs", saved);
		try {
			List<Class<?>> now = new ArrayList<>(Arrays.asList(classes));
			now.add(at, NewReleaseTest.class);
			ARTIFACT.classes = now.toArray(new Class<?>[0]);
			ARTIFACT.defaultProbs = Arrays.copyOf(normal, normal.length + 1);
			ARTIFACT.defaultProbs[at] = 1;
			Generator.restoreFromBundle(old);
			for (int i = 0; i < now.size(); i++){
				float expected = i == at ? 1 : saved[i < at ? i : i - 1];
				Assert.assertEquals(now.get(i).getSimpleName(), expected, ARTIFACT.probs[i], 0f);
			}
		} finally {
			ARTIFACT.classes = classes;
			ARTIFACT.defaultProbs = normal;
			ARTIFACT.probs = normal.clone();
		}
	}

	//every chance different from the others and from the normal one
	private static void mark( Generator.Category cat ){
		for (int i = 0; i < cat.probs.length; i++) cat.probs[i] = 100 + i;
	}

	private static Bundle saved(){
		Bundle bundle = new Bundle();
		Generator.storeInBundle(bundle);
		return bundle;
	}

	private static float[] without( float[] all, int one ){
		float[] rest = new float[all.length - 1];
		for (int i = 0; i < rest.length; i++) rest[i] = all[i < one ? i : i + 1];
		return rest;
	}
}
