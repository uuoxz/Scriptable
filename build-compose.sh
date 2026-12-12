#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

variant=Debug
key_archive=""
while (($#)); do
    case "$1" in
        --debug) variant=Debug; shift ;;
        --release) variant=Release; shift ;;
        --key-archive) key_archive="${2:?Specify the private signing archive}"; variant=Release; shift 2 ;;
        *) echo "Usage: $0 [--debug | --release] [--key-archive /private/signing.zip]" >&2; exit 2 ;;
    esac
done
export ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-${PREFIX:-$HOME}/opt/android-sdk}}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
if [[ -z "${JAVA_HOME:-}" && -d "${PREFIX:-/nonexistent}/lib/jvm/java-21-openjdk" ]]; then
    export JAVA_HOME="$PREFIX/lib/jvm/java-21-openjdk"
fi
command -v java >/dev/null || { echo 'JDK 17 or 21 is required.' >&2; exit 1; }
[[ -f "$ANDROID_HOME/platforms/android-36/android.jar" ]] || { echo "Android SDK Platform 36 not found: $ANDROID_HOME" >&2; exit 1; }
[[ -d "$ANDROID_HOME/build-tools" ]] || { echo 'Install Android SDK Build Tools and accept SDK licenses.' >&2; exit 1; }
if [[ -z "${SCRIPTABLE_BUILD_TOOLS:-}" ]]; then
    export SCRIPTABLE_BUILD_TOOLS="$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 -type d -printf '%f\n' | grep -E '^[0-9]+\.[0-9]+\.[0-9]+$' | sort -V | tail -1 || true)"
fi
[[ -n "$SCRIPTABLE_BUILD_TOOLS" ]] || { echo 'No compatible Build Tools installation found.' >&2; exit 1; }
if [[ -n "$key_archive" ]]; then
    [[ -f "$key_archive" ]] || { echo 'Signing archive not found.' >&2; exit 1; }
    command -v openssl >/dev/null
    command -v unzip >/dev/null
    umask 077
    signing_dir=$(mktemp -d "$HOME/.scriptable-sign.XXXXXX")
    trap 'rm -rf "$signing_dir"' EXIT
    unzip -p "$key_archive" uuoxz-scriptable-local-key.pem > "$signing_dir/key.pem"
    unzip -p "$key_archive" uuoxz-scriptable-local-key.crt > "$signing_dir/key.crt"
    password=$(openssl rand -hex 24)
    openssl pkcs12 -export -inkey "$signing_dir/key.pem" -in "$signing_dir/key.crt" -name scriptable -out "$signing_dir/release.p12" -passout "pass:$password"
    printf 'storeFile=%s\nstorePassword=%s\nkeyAlias=scriptable\nkeyPassword=%s\n' "$signing_dir/release.p12" "$password" "$password" > "$signing_dir/signing.properties"
    export SCRIPTABLE_SIGNING_PROPERTIES="$signing_dir/signing.properties"
fi
if [[ "$variant" == Release ]]; then
    export SCRIPTABLE_SIGNING_PROPERTIES="${SCRIPTABLE_SIGNING_PROPERTIES:-$HOME/.android/scriptable-android/signing.properties}"
    [[ -f "$SCRIPTABLE_SIGNING_PROPERTIES" ]] || { echo 'Release requires your own private signing configuration. Use --debug for a development build.' >&2; exit 1; }
fi
printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
args=(--no-daemon --max-workers=4 -Dorg.gradle.native=false)
if [[ -n "${PREFIX:-}" ]] && command -v aapt2 >/dev/null; then
    args+=("-Pandroid.aapt2FromMavenOverride=$(command -v aapt2)")
fi
if [[ -n "${PREFIX:-}" ]] && command -v gradle >/dev/null; then
    gradle "${args[@]}" ":app:assemble$variant"
else
    bash ./gradlew "${args[@]}" ":app:assemble$variant"
fi
mode=$(printf '%s' "$variant" | tr '[:upper:]' '[:lower:]')
apk="app/build/outputs/apk/$mode/app-$mode.apk"
[[ -s "$apk" ]] || { echo 'Expected APK not found.' >&2; exit 1; }
outdir="${OUTPUT_DIR:-$PWD/dist}"
mkdir -p "$outdir"
out="$outdir/Scriptable-0.2.29-$mode.apk"
cp "$apk" "$out"
if command -v apksigner >/dev/null; then apksigner verify --print-certs "$out"; fi
sha256sum "$out"
echo "APK: $out"
