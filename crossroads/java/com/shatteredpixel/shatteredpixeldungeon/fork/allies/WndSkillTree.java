package com.shatteredpixel.shatteredpixeldungeon.fork.allies;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;

import java.util.ArrayList;

/**
 * An ally's skill tree: one column per branch, three nodes each from top (root) to bottom,
 * joined by lines. Blue frame = active skill (the ally uses it on its own), grey = passive.
 * Learned nodes are bright, ones you can learn now have a yellow frame, the rest are dim.
 * Tap a node to read it, learn it or use it. A checkbox turns using skills on its own off.
 */
public class WndSkillTree extends Window {

	private static final int MAX_WIDTH = 136;
	private final int WIDTH; //narrower on phones whose screen is less than its frame
	private static final int NODE = 24;
	private static final int GAP = 10, GAP_SHORT = 5;

	private static final int COL_ACTIVE  = 0xFF3A6EA5;
	private static final int COL_PASSIVE = 0xFF5A5A5A;
	private static final int COL_READY   = 0xFFFFDD44;
	private static final int COL_LINE_ON = 0xFFCCCCCC;
	private static final int COL_LINE_OFF= 0xFF444444;

	private final Mob ally;

	public WndSkillTree( Mob ally ){
		super();
		this.ally = ally;
		WIDTH = Math.min(MAX_WIDTH, (int) PixelScene.uiCamera.width - 12);

		AllyProgress.AllyData d = AllyProgress.data(ally);
		//short screens (landscape phones): tighter rows and no legend, so the whole tree fits
		final boolean shortScreen = PixelScene.uiCamera.height < 220;
		final int GAP = shortScreen ? GAP_SHORT : WndSkillTree.GAP;

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.titleCase(ally.name()), 9);
		title.hardlight(TITLE_COLOR);
		title.maxWidth(WIDTH);
		title.setPos((WIDTH - title.width()) / 2f, 0);
		add(title);

		RenderedTextBlock pts = PixelScene.renderTextBlock(
				Messages.get(WndSkillTree.class, "points", d.lvl, AllyTree.pointsLeft(ally)), 6);
		pts.maxWidth(WIDTH);
		pts.setPos((WIDTH - pts.width()) / 2f, title.bottom() + 2);
		add(pts);

		float top = pts.bottom() + 4;
		ArrayList<AllyTree.Branch> tree = AllyTree.treeOf(ally);
		float colW = WIDTH / (float) tree.size();
		float bottom = top;

		//a branch name that takes two lines pushes every column's nodes down, so none covers them
		float nodesTop = top + 9;
		for (int c = 0; c < tree.size(); c++){
			RenderedTextBlock head = PixelScene.renderTextBlock(tree.get(c).title(), 6);
			head.maxWidth((int) colW - 1);
			head.setPos(c * colW + colW / 2f - head.width() / 2f, top);
			add(head);
			nodesTop = Math.max(nodesTop, head.bottom() + 3);
		}

		for (int c = 0; c < tree.size(); c++){
			final AllyTree.Branch b = tree.get(c);
			float cx = c * colW + colW / 2f;

			float y = nodesTop;
			for (int t = 0; t < b.nodes.length; t++){
				final int tier = t;
				final AllyTree.Node n = b.nodes[t];
				boolean known = AllyTree.knows(ally, b, t);
				boolean ready = AllyTree.canLearn(ally, b, t);

				if (t > 0){
					ColorBlock line = new ColorBlock(2, GAP, known ? COL_LINE_ON : COL_LINE_OFF);
					line.x = cx - 1;
					line.y = y - GAP;
					add(line);
				}

				ColorBlock frame = new ColorBlock(NODE, NODE, ready ? COL_READY : (n.active() ? COL_ACTIVE : COL_PASSIVE));
				frame.x = cx - NODE / 2f;
				frame.y = y;
				add(frame);
				ColorBlock inner = new ColorBlock(NODE - 4, NODE - 4, 0xFF1E1E1E);
				inner.x = frame.x + 2;
				inner.y = frame.y + 2;
				add(inner);

				IconButton btn = new IconButton(new TalentIcon(n.icon())){
					@Override
					protected void onClick() {
						nodeInfo(b, tier);
					}
					@Override
					protected String hoverText() {
						return n.title();
					}
				};
				btn.setRect(frame.x, frame.y, NODE, NODE);
				if (!known) btn.icon().alpha(ready ? 0.8f : 0.3f);
				add(btn);

				if (!known && !ready){
					RenderedTextBlock req = PixelScene.renderTextBlock(
							Messages.get(WndSkillTree.class, "lv", AllyTree.TIER_LEVEL[t]), 5);
					req.setPos(frame.x + NODE - req.width(), frame.y + NODE - req.height());
					add(req);
				}

				y += NODE + GAP;
			}
			bottom = Math.max(bottom, y - GAP);
		}

		float below = bottom;
		if (!shortScreen){
			RenderedTextBlock legend = PixelScene.renderTextBlock(Messages.get(WndSkillTree.class, "legend"), 6);
			legend.maxWidth(WIDTH);
			legend.setPos(0, bottom + 4);
			add(legend);
			below = legend.bottom();
		}

		CheckBox auto = new CheckBox(Messages.get(WndSkillTree.class, "auto")){
			@Override
			protected void onClick() {
				super.onClick();
				AllyProgress.data(WndSkillTree.this.ally).autoSkills = checked();
			}
		};
		auto.checked(d.autoSkills);
		auto.setRect(0, below + 4, WIDTH, 18);
		add(auto);

		resize(WIDTH, (int) auto.bottom());
	}

	private static final int TITLE_COLOR = 0xFFFF44;

	private void nodeInfo( final AllyTree.Branch b, final int tier ){
		final AllyTree.Node n = b.nodes[tier];
		boolean known = AllyTree.knows(ally, b, tier);
		String body = n.desc() + "\n\n" + Messages.get(WndSkillTree.class, n.active() ? "kind_active" : "kind_passive");
		if (n.active() && n.skill.cooldown > 0) body += "\n" + Messages.get(AllySkills.class, "cooldown", n.skill.cooldown);
		if (!known){
			body += "\n" + Messages.get(WndSkillTree.class, "needs", AllyTree.TIER_LEVEL[tier]);
		}

		final boolean learn = AllyTree.canLearn(ally, b, tier);
		final boolean use = known && n.active() && AllySkills.cooldown(ally, n.skill) <= 0;
		ArrayList<String> opts = new ArrayList<>();
		if (learn) opts.add(Messages.get(WndSkillTree.class, "learn"));
		if (use) opts.add(Messages.get(WndSkillTree.class, "use"));
		if (known && n.active() && !use){
			body += "\n" + Messages.get(AllySkills.class, "turns", AllySkills.cooldown(ally, n.skill));
		}

		GameScene.show(new WndOptions(new TalentIcon(n.icon()), Messages.titleCase(n.title()), body,
				opts.toArray(new String[0])){
			@Override
			protected void onSelect( int index ) {
				if (learn && index == 0){
					AllyTree.learn(ally, b, tier);
					WndSkillTree.this.hide();
					GameScene.show(new WndSkillTree(ally));
				} else if (use){
					WndSkillTree.this.hide();
					AllySkills.use(ally, n.skill);
				}
			}
		});
	}
}
