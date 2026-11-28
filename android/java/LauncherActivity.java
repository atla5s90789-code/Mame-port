package org.mamedev.mame;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.ZipFile;

/** Meminta pengguna memilih orleg2.zip miliknya, lalu menjalankan emulator. */
public class LauncherActivity extends Activity {
    private static final int PICK_ROM = 1;
    private static final String[] REQUIRED = {
        "ig-a_bgh.u36", "ig-a_bgl.u35", "ig-a_bmh.u16", "ig-a_bml.u12",
        "ig-a_cgh.u26", "ig-a_cgl.u18", "ig-a_sp.u2", "ig-a_text.u4",
        "ol2_fa.igs036", "ol2_v104fa.u7"
    };

    private TextView status;
    private Button play;
    private Button pick;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);

        status = new TextView(this);
        status.setGravity(Gravity.CENTER);
        layout.addView(status);

        play = new Button(this);
        play.setText("Main");
        play.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(LauncherActivity.this, MAME.class));
            }
        });
        layout.addView(play);

        pick = new Button(this);
        pick.setText("Pilih orleg2.zip");
        pick.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                startActivityForResult(intent, PICK_ROM);
            }
        });
        layout.addView(pick);

        addChoice(layout, "screen", 0, new String[] {
            "Layar: penuh (lebar)", "Layar: rasio 4:3" });
        addChoice(layout, "skip", 0, new String[] {
            "Frameskip: otomatis", "Frameskip: tetap 2", "Frameskip: mati" });
        addChoice(layout, "cpu", 0, new String[] {
            "CPU game: 100% (normal)", "CPU game: 75% (lebih ringan)",
            "CPU game: 50% (paling ringan, game bisa melambat)" });

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(layout);
        setContentView(scroll);
        refresh(null);
    }

    private void addChoice(LinearLayout layout, final String key, int fallback, String[] labels) {
        final SharedPreferences prefs = getSharedPreferences("port", MODE_PRIVATE);
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(prefs.getInt(key, fallback));
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // commit, karena tombol Back di emulator mematikan proses
                prefs.edit().putInt(key, position).commit();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        layout.addView(spinner);
    }

    private File romFile() {
        return new File(new File(getExternalFilesDir(null), "roms"), "orleg2.zip");
    }

    private void refresh(String message) {
        boolean ready = romFile().isFile();
        play.setEnabled(ready);
        pick.setEnabled(true);
        if (message == null) {
            message = ready ? "ROM siap." : "Belum ada ROM. Pilih file orleg2.zip milik Anda.";
        }
        status.setText(message);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (request != PICK_ROM || result != RESULT_OK || data == null) return;
        final Uri uri = data.getData();
        play.setEnabled(false);
        pick.setEnabled(false);
        status.setText("Menyalin ROM...");
        new Thread(new Runnable() {
            @Override public void run() {
                String error = null;
                try {
                    importRom(uri);
                } catch (IOException e) {
                    error = "Gagal: " + e.getMessage();
                } catch (SecurityException e) {
                    error = "Gagal: " + e.getMessage();
                }
                final String message = error;
                runOnUiThread(new Runnable() {
                    @Override public void run() { refresh(message); }
                });
            }
        }).start();
    }

    private void importRom(Uri uri) throws IOException {
        File target = romFile();
        File dir = target.getParentFile();
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("folder roms tidak bisa dibuat");
        File temp = new File(dir, "import.tmp");
        try {
            try (InputStream in = getContentResolver().openInputStream(uri);
                 OutputStream out = new FileOutputStream(temp)) {
                if (in == null) throw new IOException("file tidak bisa dibuka");
                byte[] buffer = new byte[65536];
                int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            }
            try (ZipFile zip = new ZipFile(temp)) {
                if (zip.getEntry("orleg2.zip") != null) {
                    throw new IOException("ini zip pembungkus. Ekstrak dulu, lalu pilih orleg2.zip di dalamnya");
                }
                for (String name : REQUIRED) {
                    if (zip.getEntry(name) == null) throw new IOException("isi ROM kurang: " + name);
                }
            }
            if (target.exists() && !target.delete()) throw new IOException("ROM lama tidak bisa diganti");
            if (!temp.renameTo(target)) throw new IOException("ROM tidak bisa disimpan");
        } finally {
            if (temp.exists()) temp.delete();
        }
    }
}
