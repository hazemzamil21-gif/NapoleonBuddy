package com.napoleon.buddy;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQ_OVERLAY = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 80, 48, 48);

        TextView title = new TextView(this);
        title.setText("NapoleonBuddy");
        title.setTextSize(24);

        Button btnStart = new Button(this);
        btnStart.setText("تشغيل نابليون العائم");
        btnStart.setOnClickListener(v -> ensureOverlayAndStart());

        Button btnStop = new Button(this);
        btnStop.setText("إيقاف الخدمة");
        btnStop.setOnClickListener(v -> stopService(new Intent(this, FloatingNapoleonService.class)));

        root.addView(title);
        root.addView(btnStart);
        root.addView(btnStop);
        setContentView(root);
    }

    private void ensureOverlayAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, REQ_OVERLAY);
            return;
        }
        startService(new Intent(this, FloatingNapoleonService.class));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_OVERLAY) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(this)) {
                startService(new Intent(this, FloatingNapoleonService.class));
            }
        }
    }
}
