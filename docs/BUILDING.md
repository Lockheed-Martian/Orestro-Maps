# Building Orestro Maps 1.0.1

Use JDK 17 and an Android SDK with Platform 37 and Build Tools 37.0.0. Set `JAVA_HOME` and `ANDROID_HOME` for your machine. The wrapper downloads Gradle 9.8.0. The first build needs a network connection for Gradle and Maven dependencies.

## Start with the source archive

The [complete source archive](https://github.com/Lockheed-Martian/Orestro-Maps/releases/download/v1.0.1/Orestro-Maps-1.0.1-source.zip) includes six prebuilt Vela dependencies. Unzip `Orestro-Maps-1.0.1-source.zip`, open the `Orestro-Maps-1.0.1` directory and run `shasum -a 256 -c gradle/vela-inputs.sha256`. GitHub’s automatic source archives omit those binaries.

## Start with Git

If you cloned the repository or used GitHub’s automatic source download, run the following commands from the project root in a POSIX shell. They fetch the voice runtime, network stack and offline router from Vela’s infrastructure releases. Check the hashes before building. If a file has changed, use the complete Orestro Maps archive.

```sh
set -e
base=https://github.com/PimpinPumpkin/Vela/releases/download
mkdir -p app/libs core/libs
curl -fL "$base/tts-runtime/sherpa-onnx-1.13.3.aar" -o app/libs/sherpa-onnx-1.13.3.aar
cronet=$(sed -n 's/^vela\.cronetVersion=//p' gradle.properties)
curl -fL "$base/cronet-runtime/cronet-$cronet.aar" -o "app/libs/cronet-$cronet.aar"
for file in osmand-java.jar osmand-shared-jvm.jar gnu-trove-osmand.jar kxml2-vela.jar
do
  curl -fL "$base/obf-runtime/$file" -o "core/libs/$file"
done
shasum -a 256 -c gradle/vela-inputs.sha256
```

## Build and test

```sh
./gradlew :app:assembleRelease :app:testDebugUnitTest :core:testDebugUnitTest
cp app/build/outputs/apk/release/app-release.apk Orestro-Maps-1.0.1.apk
```

The [Gradle properties](../gradle.properties) set the application ID to `org.atlasmap.android`, version name to `1.0.1` and version code to `17`. The minimum Android version is 8.0 (API 26). For Windows, use `gradlew.bat` and the complete source archive.

## Signing and updates

The 1.0.1 APK uses the same Android development certificate as 1.0.0, 1.0.0 Beta 1 and 0.6.3. Keep that in mind if you plan to distribute a separate build. A local build uses your own development key by default. To sign your own release, the Gradle configuration reads `VELA_KEYSTORE_PATH`, `VELA_KEYSTORE_PASSWORD` and `VELA_KEY_ALIAS`. Keep these out of Git.

Android requires matching signatures for updates. A build you sign yourself can’t replace the GitHub APK in place. To install your copy alongside it, pass a different application ID, for example `./gradlew :app:assembleRelease -PappId=org.example.orestromaps`.

## Verification

The core matches [Vela v0.5.4310](https://github.com/PimpinPumpkin/Vela/tree/v0.5.4310/core). Keep [the tuning table](../SPEC.md) and [the pronunciation samples](../tools/pronunciation/guidance-lines.txt) in the project root at their current paths. The core tests use both files.

The HTML test reports are in `app/build/reports/tests/testDebugUnitTest/` and `core/build/reports/tests/testDebugUnitTest/`. Run `./gradlew :app:lintVitalRelease` for Android’s release checks.
