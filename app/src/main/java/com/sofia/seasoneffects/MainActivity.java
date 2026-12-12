package com.sofia.seasoneffects;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.btnSnow).setOnClickListener(v -> startEffect("SNOW"));
        findViewById(R.id.btnAutumn).setOnClickListener(v -> startEffect("AUTUMN"));
        findViewById(R.id.btnLeaves).setOnClickListener(v -> startEffect("LEAVES"));
        findViewById(R.id.btnRain).setOnClickListener(v -> startEffect("RAIN"));
        findViewById(R.id.btnSakura).setOnClickListener(v -> startEffect("SAKURA"));

        findViewById(R.id.btnStop).setOnClickListener(v -> {
            stopService(new Intent(this, OverlayService.class));
        });
    }

    private void startEffect(String type) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Разреши показ поверх других окон", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
            return;
        }
        Intent intent = new Intent(this, OverlayService.class);
        intent.putExtra("TYPE", type);
        startService(intent);
    }
}
