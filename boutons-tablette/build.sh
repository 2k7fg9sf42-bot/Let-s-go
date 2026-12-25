#!/usr/bin/env bash
# Fabrique build/boutons-faciles.apk sans le SDK Android officiel (Ubuntu/Debian).
# Outils : apt install aapt apksigner dalvik-exchange zipalign openjdk-21-jdk-headless
set -euo pipefail
cd "$(dirname "$0")"

VERSION_ANDROID=13-robolectric-9030017
JAR="build/android-$VERSION_ANDROID.jar"
# La même clé doit resservir pour installer une mise à jour par-dessus l'ancienne version.
CLE="${CLE:-build/cle.jks}"
MDP="${MDP:-boutons}"

mkdir -p build
T="$(mktemp -d build/tmp.XXXXXX)" # dossier neuf à chaque fabrication
mkdir "$T/gen" "$T/classes" "$T/dex"

if [ ! -f "$JAR" ]; then
  curl -fsSL -o "$JAR.tmp" "https://repo1.maven.org/maven2/org/robolectric/android-all/$VERSION_ANDROID/android-all-$VERSION_ANDROID.jar"
  mv "$JAR.tmp" "$JAR"
fi
if [ ! -f "$CLE" ]; then
  keytool -genkeypair -keystore "$CLE" -storepass "$MDP" -keypass "$MDP" -alias boutons \
    -keyalg RSA -keysize 2048 -validity 20000 -dname "CN=Boutons faciles"
fi

aapt package -f -m -J "$T/gen" -M AndroidManifest.xml -S res -I "$JAR" -F "$T/brut.apk"
javac -nowarn -encoding UTF-8 --release 8 -classpath "$JAR" -d "$T/classes" \
  src/fr/boutonsfaciles/*.java "$T/gen/fr/boutonsfaciles/R.java"
dalvik-exchange --dex --min-sdk-version=26 --output="$T/dex/classes.dex" "$T/classes"
(cd "$T/dex" && aapt add ../brut.apk classes.dex >/dev/null)
zipalign -f 4 "$T/brut.apk" "$T/aligne.apk"
apksigner sign --ks "$CLE" --ks-pass "pass:$MDP" --out build/boutons-faciles.apk "$T/aligne.apk"
apksigner verify --verbose build/boutons-faciles.apk | head -5
ls -l build/boutons-faciles.apk
