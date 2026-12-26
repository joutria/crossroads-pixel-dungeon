package checks;

import org.junit.After;
import org.junit.Assert;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * What every check extends. The game catches most errors itself and only reports them (on a phone they become a
 * crash report or a broken text), so a check that ignored them would pass while the game breaks. After each
 * test, anything the game caught and reported is a failure here.
 */
public abstract class Check {

	@After
	public void nothingCaughtByTheGame(){
		if (Headless.reported.isEmpty()) return;
		StringBuilder s = new StringBuilder(Headless.reported.size() + " error(s) the game caught and reported during this test:");
		for (Throwable t : Headless.reported){
			StringWriter out = new StringWriter();
			t.printStackTrace(new PrintWriter(out, true));
			String[] lines = out.toString().split("\n");
			s.append("\n\n");
			for (int i = 0; i < Math.min(lines.length, 14); i++) s.append(lines[i]).append('\n');
		}
		Headless.reported.clear();
		Assert.fail(s.toString());
	}
}
