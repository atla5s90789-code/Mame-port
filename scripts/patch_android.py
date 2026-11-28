#!/usr/bin/env python3
"""Menerapkan perubahan port ke android-project milik MAME."""
import pathlib
import shutil
import sys

root = pathlib.Path(sys.argv[1]) / "android-project" / "app"
overlay = pathlib.Path(__file__).resolve().parent.parent / "android" / "java"


def replace(path, old, new):
    text = path.read_text()
    if text.count(old) != 1:
        sys.exit(f"{path}: teks yang akan diganti tidak ditemukan tepat sekali: {old!r}")
    path.write_text(text.replace(old, new))


java = root / "src/main/java/org/mamedev/mame"
for source in overlay.glob("*.java"):
    shutil.copy(source, java / source.name)

replace(java / "MAME.java", '\t\tcopyAssetAll("language");\n',
        '\t\tcopyAssetAll("language");\n'
        '\t\tif (mLayout != null) TouchControls.attach(this, mLayout);\n')
replace(java / "MAME.java", "    @Override\n    public boolean dispatchKeyEvent",
        "    @Override\n"
        "    protected String[] getArguments() {\n"
        '        return new String[] { "orleg2", "-rompath", "roms", "-skip_gameinfo" };\n'
        "    }\n\n"
        "    @Override\n    public boolean dispatchKeyEvent")

manifest = root / "src/main/AndroidManifest.xml"
replace(manifest, '        <activity android:name="MAME"\n',
        '        <activity android:name="LauncherActivity"\n'
        '                  android:label="@string/app_name"\n'
        '                  android:exported="true">\n'
        "            <intent-filter>\n"
        '                <action android:name="android.intent.action.MAIN" />\n'
        '                <category android:name="android.intent.category.LAUNCHER" />\n'
        "            </intent-filter>\n"
        "        </activity>\n\n"
        '        <activity android:name="MAME"\n')
replace(manifest,
        "            <intent-filter>\n"
        '                <action android:name="android.intent.action.MAIN" />\n'
        '                <category android:name="android.intent.category.LAUNCHER" />\n'
        "            </intent-filter>\n"
        "            <!-- Let Android",
        "            <!-- Let Android")

replace(root / "build.gradle", 'applicationId "org.mamedev.mame"',
        'applicationId "io.github.atla5s90789.pgm2port"')
replace(root / "src/main/res/values/strings.xml", ">MAME</string>", ">PGM2 Port</string>")
