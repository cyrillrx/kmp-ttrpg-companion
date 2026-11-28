# Release

The app reaches family and friends through two channels: Google Play internal testing for Android, and the GitHub Release for the desktop packages. iOS is not distributed: TestFlight and ad hoc builds both need a paid Apple Developer account.

## Publishing a version

1. Merge `feat` and `fix` pull requests into `main` as usual. Their squashed subject becomes a changelog line, so write it for a user.
2. release-please keeps a release pull request open. It bumps the version from those commits (`feat` raises the minor, `fix` the patch, a `!` the major) and updates `CHANGELOG.md`, `version.txt` and `Version.APP_VERSION`.
3. Merge the release pull request. The `Release` workflow then:
    - tags `vX.Y.Z` and drafts the GitHub Release with the changelog section;
    - asks Gemini to rewrite that section for testers, in English and French. Without the key, or if the call fails, Play gets the technical section and the release keeps it alone;
    - packages the DMG (Apple silicon), MSI and DEB, and attaches them to the release;
    - when Play publishing is enabled, builds the signed bundle and rolls it out to the internal testing track, with the tester notes as the "What's new" text;
    - publishes the release once every build has succeeded, with the tester notes above the changelog section. A failed build leaves it a draft: rerunning the failed jobs completes the same version after a transient failure, while a build error needs a `fix` commit, which opens the next release pull request.

Once the repository is configured, nothing else is manual. The version code follows the version (`1.2.3` gives `10203`), so every release raises it.

If a push to `main` leaves the Release workflow stuck, run it by hand with `gh workflow run release.yml`: release-please always works against `main`, whichever branch the run starts from.

## Repository configuration

release-please acts through a GitHub App rather than the workflow token: a pull request opened with the workflow token needs a manual approval before its checks run, one opened by an App does not. Create the App on the maintainer's account, with no webhook and read and write access to Contents, Pull requests and Issues, and install it on this repository only. Store its client ID in the repository variable `RELEASE_APP_CLIENT_ID` and a private key in the secret below.

Play publishing stays off until the repository variable `PLAY_PUBLISHING_ENABLED` is `true`. Set it only once the secrets below exist and a first release was rolled out by hand to the internal testing track: while the app is a draft, the Play API accepts only draft releases.

| Secret                             | Content                                                                    |
|------------------------------------|----------------------------------------------------------------------------|
| `ANDROID_UPLOAD_KEYSTORE_BASE64`   | The upload keystore, as `base64 -i upload.jks`                             |
| `ANDROID_UPLOAD_KEYSTORE_PASSWORD` | Its password, which is also the key password in a PKCS12 keystore          |
| `ANDROID_UPLOAD_KEY_ALIAS`         | The key alias                                                              |
| `PLAY_SERVICE_ACCOUNT_JSON`        | The JSON key of a Google Cloud service account granted access to the app   |
| `GEMINI_API_KEY`                   | Optional: a free-tier Google AI Studio key, for the tester notes           |
| `RELEASE_APP_PRIVATE_KEY`          | The private key of the release GitHub App, the whole `.pem` file           |

## Installing, for testers

- **Android**: open the opt-in link of the internal testing track with the Google account the maintainer registered, then install from the Play Store. Updates arrive like any other app.
- **macOS**: download the DMG from the latest GitHub Release. The app is not notarized: after the first blocked launch, choose "Open Anyway" in System Settings > Privacy & Security, or run `xattr -dr com.apple.quarantine /Applications/com.cyrillrx.rpg.app`.
- **Windows**: download the MSI. SmartScreen warns about an unknown publisher: choose "More info", then "Run anyway".
- **Linux**: download the DEB and install it with `sudo apt install ./<file>.deb`.

Desktop updates are manual: watch the repository's releases on GitHub to be notified.

## Store screenshots

Run `app/.maestro/store/capture.sh [output dir]` from the repository root, on macOS (it crops with `sips`) with [Maestro](https://maestro.dev) installed, and an Android 13+ phone connected and unlocked (set `ANDROID_SERIAL` to pick it when several devices are connected). It captures the eight Play Store screenshots in English and in French, and writes them to `build/store-screenshots` by default. It targets the release build (`com.cyrillrx.rpg`); set `APP_ID=com.cyrillrx.rpg.debug` to capture a debug build instead. The script resets the app, so its local data is lost, and switches the app language without touching the phone's. The screenshots are cropped to the 2:1 ratio Play accepts, below a status bar assumed 160 px tall; the script stops on a phone too short for that crop.

For the tablet screenshots, run it on an Android 13+ tablet in landscape (a Pixel Tablet emulator will do), with the 16:9 crop Play asks for tablets, the tablet's status bar height (48 px on the Pixel Tablet emulator), and another output directory so the phone screenshots are kept: `CROP_RATIO=9:16 STATUS_BAR_HEIGHT=48 app/.maestro/store/capture.sh build/store-screenshots/tablet`. `CROP_RATIO` is height:width.
