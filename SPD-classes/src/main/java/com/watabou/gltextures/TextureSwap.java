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

package com.watabou.gltextures;

import java.util.HashMap;

/**
 * Other pictures in place of some of the game's, for the interface styles. The game keeps asking for its own
 * file or plain colour, and {@link TextureCache} loads the one put here instead. It is only asked when a texture
 * is made, so it costs nothing while playing.
 */
public class TextureSwap {

	//in front of a path, always gives the game's own file
	public static final String ORIGINAL = "original:";

	private static final HashMap<String, String> paths = new HashMap<>();
	private static final HashMap<Integer, Integer> colors = new HashMap<>();

	public static synchronized void path( String original, String other ){
		paths.put( original, other );
	}

	public static synchronized void color( int original, int other ){
		colors.put( original, other );
	}

	//everything as the game has it. Only when no scene is using the textures: they are thrown away to be made again
	public static synchronized void clear(){
		forgetTextures();
		paths.clear();
		colors.clear();
	}

	//after adding: what was already loaded is made again. Same warning as above
	public static synchronized void forgetTextures(){
		for (String path : paths.keySet()) TextureCache.remove( path );
		for (int color : colors.keySet())  TextureCache.remove( "1x1:" + color );
	}

	static synchronized String path( String src ){
		if (src.startsWith( ORIGINAL )) return src.substring( ORIGINAL.length() );
		String other = paths.get( src );
		return other == null ? src : other;
	}

	static synchronized int color( int src ){
		Integer other = colors.get( src );
		return other == null ? src : other;
	}
}
