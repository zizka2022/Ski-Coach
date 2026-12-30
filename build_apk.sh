#!/bin/bash
# Builds dist/SkiCoach-<version>.apk with Ubuntu's own Android tools. Needs: aapt zipalign apksigner dalvik-exchange libandroid-23-java android-framework-res
set -e; cd "$(dirname "$0")"; V=$(sed -n 's/.*versionName="\([^"]*\)".*/\1/p' android/AndroidManifest.xml); 
# The signing key is private and not in this folder's git. Give it with KEY and PASSF, or keep it in signing/ here or one folder up.
S=signing; [ -d "$S" ] || S=../signing; KEY=${KEY:-$S/skicoach.jks}; PASSF=${PASSF:-$S/pass.txt}
[ -f "$KEY" ] && [ -f "$PASSF" ] || { echo "Signing key not found. Set KEY to the .jks file and PASSF to its password file. See README.md." >&2; exit 1; }
AJ=/usr/lib/android-sdk/platforms/android-23/android.jar; O=out/apk; mkdir -p $O dist; rm -rf ./out/apk/cls ./out/apk/assets; mkdir -p $O/cls $O/assets
javac -nowarn -source 8 -target 8 -encoding UTF-8 -bootclasspath $AJ -d $O/cls src/core/ski/*.java src/android/ski/*.java 2>&1 | grep -v -E '^(Picked|Note|warning|[0-9]+ warn)' || true
cp assets/* $O/assets/; cp LICENSES.txt $O/assets/
dalvik-exchange --dex --min-sdk-version=26 --output=$O/classes.dex $O/cls 2>&1 | grep -v Picked || true
aapt package -f -M android/AndroidManifest.xml -S android/res -A $O/assets -I /usr/share/android-framework-res/framework-res.apk -F $O/u.apk -0 arsc
(cd $O && aapt add u.apk classes.dex >/dev/null)
zipalign -f -p 4 $O/u.apk $O/a.apk
apksigner sign --ks "$KEY" --ks-pass "file:$PASSF" --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled true --out dist/SkiCoach-$V.apk $O/a.apk
ls -la dist/SkiCoach-$V.apk
