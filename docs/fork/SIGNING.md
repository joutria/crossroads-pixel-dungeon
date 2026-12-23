# Signing key of the APK

Android only installs an update if it is signed with the key the phone already knows. There are two keys:

- **The first key**, `android/fork-signing.keystore`. It is in this public repository, so anybody can sign with it.
  Keep the file: phones that have a build signed with it need its signature to accept the change of key, and it is
  the only one Android 5 to 8 understand.
- **The private key**. It lives in the repository secrets `FORK_KEY_P12` (the file, in base64) and
  `FORK_KEY_PASSWORD`, plus the owner's own copies. **If every copy is lost, nobody can update again**: GitHub does
  not show a secret once it is saved. Never put it in the repository, an issue or a chat.

The change is done with APK Signature Scheme v3: the APK is signed with the private key and carries a proof, signed
by the first key, that it takes over.

| Phone | What happens |
|---|---|
| Android 9 or newer | Updates as usual, keeps the saves, and from then on refuses APKs signed with the first key |
| Android 5 to 8 | Updates as usual, but keeps trusting the first key: it is not protected |

## How a build gets signed

`.github/workflows/build-apk.yml` builds with the first key. On `master`, if `android/private-key.sha256` exists,
the separate `publish` job signs again with `tools/signing/sign-apk.sh`, checks that the certificate is the one in that
file, and stops without publishing if it isn't. APKs of branches carry only the first key, so once a phone has changed
key they don't install over the game.

## Changing to the private key (once)

1. On the owner's computer: `tools/signing/new-key.sh`. It prints the fingerprint of the certificate, which is public.
2. From the same folder, with the GitHub CLI signed in:
   ```
   base64 -w0 crossroads.p12 | gh secret set FORK_KEY_P12 --repo joutria/crossroads-pixel-dungeon
   tr -d '\n' < clave.txt | gh secret set FORK_KEY_PASSWORD --repo joutria/crossroads-pixel-dungeon
   ```
3. Keep a second copy of both files outside that computer (a password manager, a USB stick).
4. Merge a commit that adds `android/private-key.sha256` with the fingerprint. That build is the change of key, and
   **there is no way back**: phones that install it only accept the private key afterwards.

Never raise `--rotation-min-sdk-version` in `sign-apk.sh`, or phones with Android 9 to 12 that already changed stop updating.

## Test

`.github/workflows/test-update.yml` runs `tools/update-test/run.sh` on emulators with Android 7, 9 and 14: it installs the
published APK with two runs in progress, updates it, changes the key (a throwaway one), and opens a run each time.
