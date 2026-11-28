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
        (overlay.parent / "arguments.java.in").read_text() +
        "    @Override\n    public boolean dispatchKeyEvent")

manifest = root / "src/main/AndroidManifest.xml"
replace(manifest, '        <activity android:name="MAME"\n',
        '        <activity android:name="LauncherActivity"\n'
        '                  android:label="@string/app_name"\n'
        '                  android:screenOrientation="sensorLandscape"\n'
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

# clock CPU tiruan bisa dipilih saat aplikasi dijalankan
driver = root.parent.parent / "src/mame/igs/pgm2.cpp"
if driver.exists():
    replace(driver, "IGS036(config, m_maincpu, 100000000);",
            'char const *const percent = std::getenv("PGM2_CPU_PERCENT");\n'
            "\tint const scale = percent ? std::atoi(percent) : 100;\n"
            "\tIGS036(config, m_maincpu, 1000000 * ((scale >= 50 && scale <= 100) ? scale : 100));")
    replace(driver, '#include "emu.h"\n', '#include "emu.h"\n\n#include <cstdlib>\n')

replace(root / "build.gradle", 'applicationId "org.mamedev.mame"',
        'applicationId "io.github.atla5s90789.pgm2port"')
replace(root / "src/main/res/values/strings.xml", ">MAME</string>", ">PGM2 Port</string>")
