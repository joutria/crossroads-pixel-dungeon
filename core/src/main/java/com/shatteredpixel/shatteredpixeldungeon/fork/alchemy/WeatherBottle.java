package com.shatteredpixel.shatteredpixeldungeon.fork.alchemy;

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkItemSprites;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.fork.living.FloorWeather;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import java.util.ArrayList;

/** Opens to change the weather of the whole floor for a while (FloorWeather). */
public class WeatherBottle extends Item {

	public static final String AC_OPEN = "OPEN_BOTTLE";

	private FloorWeather.Weather weather = FloorWeather.Weather.FOG;

	{
		image = ForkItemSprites.FORK_WEATHER_BOTTLE + 2;
		stackable = true;
		defaultAction = AC_OPEN;
	}

	public static WeatherBottle of( FloorWeather.Weather w ){
		WeatherBottle b = new WeatherBottle();
		b.weather(w);
		return b;
	}

	private void weather( FloorWeather.Weather w ){
		weather = w;
		image = ForkItemSprites.FORK_WEATHER_BOTTLE
				+ (w == FloorWeather.Weather.HUMID ? 0 : w == FloorWeather.Weather.DRY ? 1 : 2);
	}

	public static FloorWeather.Weather from( Item seed ){
		if (seed instanceof Icecap.Seed)    return FloorWeather.Weather.HUMID;
		if (seed instanceof Firebloom.Seed) return FloorWeather.Weather.DRY;
		if (seed instanceof Blindweed.Seed) return FloorWeather.Weather.FOG;
		return null;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_OPEN);
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute(hero, action);
		if (!action.equals(AC_OPEN)) return;
		if (!FloorWeather.brew(weather)){
			GLog.w(Messages.get(this, "not_here"));
			return;
		}
		detach(hero.belongings.backpack);
		Sample.INSTANCE.play(Assets.Sounds.GAS);
		CellEmitter.get(hero.pos).burst(Speck.factory(Speck.STEAM), 8);
		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
	}

	@Override
	public boolean isSimilar( Item item ){
		return super.isSimilar(item) && ((WeatherBottle) item).weather == weather;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	private String txt( String what ){
		return Messages.get(this, what + weather.name().toLowerCase(java.util.Locale.ENGLISH));
	}

	@Override
	public String name(){
		return txt("name_");
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", FloorWeather.LENGTH) + "\n\n"
				+ Messages.get(FloorWeather.class, weather.name().toLowerCase(java.util.Locale.ENGLISH) + "_desc");
	}

	@Override
	public int value(){
		return 50 * quantity;
	}

	private static final String WEATHER = "weather";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(WEATHER, weather);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		if (bundle.contains(WEATHER)) weather(bundle.getEnum(WEATHER, FloorWeather.Weather.class));
	}
}
