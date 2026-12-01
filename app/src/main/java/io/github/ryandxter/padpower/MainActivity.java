package io.github.ryandxter.padpower;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView tv = new TextView(this);
        tv.setPadding(48, 48, 48, 48);
        tv.setTextSize(16);
        tv.setText("Pad Power Mode Unlock\n\n"
                + "Modul LSPosed untuk Mi Pad 6S Pro (sheng).\n\n"
                + "Membuat opsi mode Performance dan Extreme (super power saver) "
                + "tampil kembali di halaman Baterai (SecurityCenter), dengan "
                + "memaksa dua pemeriksaan dukungan asli Xiaomi menjadi true:\n"
                + "• cc.e.f() — isSupportPerformanceMode\n"
                + "• ke.i.C(Context) — dukungan super power\n\n"
                + "Aktifkan modul ini di LSPosed dengan scope com.miui.securitycenter, "
                + "lalu force stop SecurityCenter / buka ulang halaman Baterai.\n\n"
                + "Target terverifikasi: SecurityCenter 8.9.1-240321.1.1.pad");
        setContentView(tv);
    }
}
