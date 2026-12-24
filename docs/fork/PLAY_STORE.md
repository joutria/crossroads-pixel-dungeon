# Publishing on Google Play, and moving the beta testers there

Two versions come out of every push to `master` ([SIGNING.md](SIGNING.md)):

- **Beta:** the APK in the GitHub Releases, signed with the first (public) key, updated by the game itself. Friends who
  test new versions first keep using it. Nothing changes for them until they want the Google Play version.
- **Google Play:** `crossroads-pixel-dungeon-play.aab` in the same Release, signed with the private key, which never
  enters the repository. It has no self-updater code.

Everything below is the owner's to do: only the owner holds the private key, the Play Console account and the decision
to publish. Never paste the key, its password or a Play Console password in a chat, an issue or a commit.

## 1. Let GitHub sign the Google Play version (once)

The private key is in `~/crossroads-firma` on the owner's laptop (`crossroads.p12` and `clave.txt`, made by
`tools/signing/new-key.sh`). Until the two secrets exist, every Release goes out without the `.aab`.

1. On that laptop, with the GitHub CLI signed in as the owner (`gh auth status`), from `~/crossroads-firma`:

   ```
   base64 -w0 crossroads.p12 | gh secret set FORK_KEY_P12 --repo joutria/crossroads-pixel-dungeon
   tr -d '\n' < clave.txt | gh secret set FORK_KEY_PASSWORD --repo joutria/crossroads-pixel-dungeon
   ```

   The values go straight from the files into GitHub, encrypted; they are never shown.
2. `gh secret list --repo joutria/crossroads-pixel-dungeon` shows both names.
3. Copy both files to a second place off the laptop (a password manager or a USB stick kept at home). With Play App
   Signing a lost key can be replaced (step 3), but it takes Google's support and some days.
4. After the next push to `master`, the newest Release has `crossroads-pixel-dungeon-play.aab`, and the log of the
   "Sign the Google Play version" step prints `SHA256: FA:B2:8B:8F:...`, the fingerprint in SIGNING.md.

Optional, and stronger: in GitHub, Settings, Environments, create `google-play` with yourself as required reviewer and
put the two secrets there instead of in the repository secrets; then add `environment: google-play` to the `publish`
job. Every signature then waits for your click. Branch protection on `master` (pull requests only) closes the other way
in: a workflow edited on `master` could read the secrets.

## 2. Play Console account

1. Create a developer account at play.google.com/console: a one-time fee of USD 25 and an identity check.
2. A **personal** account created after 13 November 2023 must run a **closed test with at least 12 testers, opted in for
   14 days in a row**, before it can publish to everyone. The beta testers are those testers (step 4).

## 3. The app and Play App Signing

1. Create the app: name **Crossroads Pixel Dungeon** (never "Shattered Pixel Dungeon": Google treats a name or icon
   copied from another app as impersonation), default language, Game, Free.
2. The package is `com.joutria.crossroadspixeldungeon` (`appPlayPackageName` in `build.gradle`). It is fixed by the first
   upload and can never change.
3. On the first upload, Play Console offers **Play App Signing** with a key that Google makes: accept it. Google then signs
   what players download, and our private key only proves who uploads (the "upload key"). In App integrity, the upload
   key's SHA-256 must match the fingerprint in SIGNING.md.
4. If the upload key is ever lost or leaked: App integrity, "Request upload key reset". Players are not affected.

## 4. Store listing, policies and the closed test

- **Privacy policy:** required for every app, even one that collects nothing. Use the GitHub page of
  [PRIVACY.md](PRIVACY.md) as its address.
- **Data safety:** the game sends, only if the player says yes, the anonymous notes of finished runs (App activity, "Other
  actions"; optional, not shared, not linked to the player). It checks the News from GitHub's API. No ads, no account.
- **Content rating** questionnaire (fantasy violence), **target audience** 13 or older (younger audiences bring in the
  Families policy), **ads:** none.
- **Source code:** the game is GPLv3: link this repository in the description.
- **Closed testing:** Testing, Closed testing, create a track, add the testers' Gmail addresses (or a Google Group), upload
  the `.aab` from the newest Release, then share the opt-in link with them. Each upload needs a higher version code; the
  build number in it takes care of that.
- After 14 days with 12 or more testers opted in, apply for production access in the Dashboard.

## 5. Moving a player to the Google Play version

The two versions are two different apps on the phone, so the progress moves through a backup file. The beta APK must be
v2.1.2 or newer (the game updates itself), otherwise the backup only carries rankings, badges and the journal.

1. In the **beta**, finish or give up the run in progress: runs in progress are not in the backup, and restoring deletes
   the ones in the other copy.
2. Beta: Settings, Data, **Backup & Restore**, Assign Folder: create or choose a folder, for example
   `Crossroads Backups` in Documents. Then **Create Backup**.
3. Install the Google Play version from the opt-in link.
4. Google Play version: Settings, Data, Backup & Restore, Assign Folder: choose **the same folder**. Then **Restore Backup**.
5. Both can stay installed. The beta keeps getting new versions first; the backup can be made again at any time.

The dev menu and the permission to send run logs don't move: the Google Play version starts without SPD's debug features,
and it asks again before sending anything. Heroes unlocked only by the old test builds' "every hero" are locked there
until earned; badges, rankings and story progress all come along.

## Message for the beta testers

> ¡Crossroads Pixel Dungeon va a llegar a Google Play! Antes, Google pide que 12 personas lo prueben 14 días, y me
> ayudarías mucho si eres una de ellas.
>
> 1. Abre el juego para que se actualice (la versión 2.1.2 o más nueva).
> 2. Termina o abandona la partida que tengas empezada: esa no pasa.
> 3. Ajustes, Datos, **Respaldar y Restaurar**, Asignar carpeta: crea una carpeta (por ejemplo "Crossroads Backups" en
>    Documentos) y toca **Crear respaldo**.
> 4. Entra en este enlace de prueba con tu cuenta de Google e instala el juego desde Google Play: [enlace de la prueba]
> 5. En el juego de Google Play: Ajustes, Datos, Respaldar y Restaurar, Asignar carpeta, elige **la misma carpeta** y toca
>    **Restaurar respaldo**. Vuelven tus medallas, clasificaciones, diario y avance en la historia.
>
> No desinstales la versión de GitHub si quieres seguir probando las novedades antes que nadie: las dos conviven. La de
> Google Play no trae el menú dev. Y no instales APKs del juego que te pasen por otro lado: solo desde Google Play o desde
> la página de GitHub del juego.
