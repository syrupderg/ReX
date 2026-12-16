export GRADLE_OPTS := "-Xmx1g"
export RESEAM_BIN := justfile_directory() / "build/engine/reseam"
export RESEAM_BUNDLE_KEY := justfile_directory() / "build/bundle-signing.key"

gradle := "./gradlew --no-daemon -Dorg.gradle.jvmargs=-Xmx1536m"
engine := `sed -n 's/.*id("app.reseam.workspace") version "\(.*\)".*/\1/p' settings.gradle.kts`

cli:
    test -x "$RESEAM_BIN" || curl -fsSL --create-dirs -o "$RESEAM_BIN" https://cdn.reseam.app/engine/v{{ engine }}/reseam-linux-x64
    chmod +x "$RESEAM_BIN"

check: cli
    test -f "$RESEAM_BUNDLE_KEY" || "$RESEAM_BIN" bundle keygen --out "$RESEAM_BUNDLE_KEY"
    {{ gradle }} bundle
