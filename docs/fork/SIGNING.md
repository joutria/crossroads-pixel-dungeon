# The two versions and their keys

Every push to `master` makes both, from the same code (`.github/workflows/build-apk.yml`):

| | Beta (GitHub APK) | Google Play |
|---|---|---|
| File in the Release | `crossroads-pixel-dungeon.apk` | `crossroads-pixel-dungeon-play.aab` |
| Package | `com.shatteredpixel.shatteredpixeldungeon.indev` | `com.joutria.crossroadspixeldungeon` |
| Key | the first one, public | the private one |
| Updates | the game downloads them | Google Play |
| Self-updater code | yes (`src/github/java`, `forkUpdates`) | none: SPD's empty `debugUpdates` and a stub (`src/play/java`) |
| For whom | friends testing new versions first | everybody |
| How to build | `android:assembleRelease` | `android:bundleRelease -Pplay` |

They are different packages, so on a phone they are two games side by side, each with its own runs. Progress moves
from one to the other with the local backup (Settings, Data, Backup & Restore): see "Moving to the Google Play version"
below. The `.aab` can't be
installed directly: it is only for uploading to the Play Console. The updater inside the game only takes `.apk` files,
so never add another `.apk` to a Release.

## The keys

- **The first key**, `android/fork-signing.keystore`. It is in this public repository, so anybody can sign with it, and
  a phone would take an APK signed by somebody else as an update. Only install APKs from this repository's Releases.
  The updater in the game checks the SHA-256 that GitHub publishes for the APK right before opening it (`fork/update/ApkHash`).
  It can't simply be replaced: phones that have the game only accept updates signed with it.
- **The private key**. It lives in the secrets `FORK_KEY_P12` (the file, in base64) and `FORK_KEY_PASSWORD` of the
  `google-play` environment, which only `master` can use, plus the owner's own copies. GitHub does not show a secret once it is saved. Never put it in the repository, an issue
  or a chat. Without the secrets a Release still goes out, just without the `.aab`.

The certificate of the private key has this SHA-256 fingerprint, which is public:
`fab28b8f73b74c2bfe699be231d1a2f811dac750a8d5597509d0e9afbcc2f5ee`

### Making the private key and saving the secrets (once)

`tools/signing/new-key.sh` makes it on the owner's computer. Then, from its folder and with the GitHub CLI signed in:

```
base64 -w0 crossroads.p12 | gh secret set FORK_KEY_P12 --env google-play --repo joutria/crossroads-pixel-dungeon
tr -d '\n' < clave.txt | gh secret set FORK_KEY_PASSWORD --env google-play --repo joutria/crossroads-pixel-dungeon
```

Keep a second copy of both files outside that computer (a password manager, a USB stick).

## Google Play

- The package can't change after the first upload (`appPlayPackageName` in `build.gradle`).
- This version has no self-updater and doesn't ask for permission to install apps: Google Play doesn't allow games to
  update themselves.
- Each upload needs a higher version code: it is SPD's number followed by the build number.
- With Play App Signing, Google signs what players download with its own key and the private key only proves who uploads.

## If the GitHub version ever changes to the private key

Android 9 and newer accept a change of key if the APK carries a proof signed by the first one (APK Signature Scheme v3).
`tools/signing/sign-apk.sh` does it and `test-update.yml` checks it, but no published build uses it. There is no way
back once phones install such a build, and Android 5 to 8 would keep trusting the first key. Once a build has gone out
that way, never raise `--rotation-min-sdk-version`, or phones with Android 9 to 12 stop updating.

## Test

`.github/workflows/test-update.yml` runs `tools/update-test/run.sh` on emulators with Android 7, 9 and 14: it installs the
published APK with two runs in progress, updates it and opens a run, tries a change of key with a throwaway one, and
installs the Google Play version next to it.

## Moving to the Google Play version

The two versions can't share files, and Android never installs one over the other, so players move their progress
themselves with SPD's local backup, which the fork extends (`fork/backup/ForkBackup`):

- **Carried over:** rankings, badges, journal (SPD's backup), plus the fork's heirloom, last death and run log files and
  every setting (switches, profile, story scenes seen, heroes who reached the surface...).
- **Not carried over:** runs in progress (as in SPD; restoring deletes the ones in the other copy), the tester flag and the
  dev menu (the Google Play version starts without SPD's debug features), and the permission to send run logs and error reports
  (each copy asks).
- Each copy asks for the folder once with the system file picker. Choosing the same folder in both is what lets the
  Google Play version read the `backup.dat` the GitHub APK wrote.

The steps for players, and the message for the beta testers, are in [PLAY_STORE.md](PLAY_STORE.md).
