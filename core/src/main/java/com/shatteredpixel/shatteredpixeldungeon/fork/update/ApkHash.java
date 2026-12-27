package com.shatteredpixel.shatteredpixeldungeon.fork.update;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tells whether a downloaded update is the file GitHub published. The key of the GitHub APK is public
 * (docs/fork/SIGNING.md), so Android would also accept an APK signed by somebody else; and up to Android 10
 * any app with permission to write to the storage can replace the downloaded file.
 */
public class ApkHash {

	//closes the stream. With no expected hash there is nothing to compare, and any file is taken
	public static boolean matches( InputStream file, String sha256 ) throws IOException {
		try (InputStream in = file) {
			if (sha256 == null) return true;
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] buffer = new byte[1 << 16];
			int n;
			while ((n = in.read(buffer)) > 0) digest.update(buffer, 0, n);
			StringBuilder hex = new StringBuilder();
			for (byte b : digest.digest()) hex.append(Character.forDigit((b >> 4) & 15, 16)).append(Character.forDigit(b & 15, 16));
			return hex.toString().equalsIgnoreCase(sha256);
		} catch (NoSuchAlgorithmException e){
			throw new IOException(e); //every Android has SHA-256
		}
	}
}
