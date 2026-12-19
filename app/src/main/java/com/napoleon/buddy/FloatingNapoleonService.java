package com.napoleon.buddy;

import android.app.AlertDialog;
import android.app.Service;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.napoleon.buddy.R;

public class FloatingNapoleonService extends Service {
    private WindowManager windowManager;
    private LinearLayout floatingView;
    private TextView bubbleText;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        floatingView = new LinearLayout(this);
        floatingView.setOrientation(LinearLayout.VERTICAL);
        floatingView.setGravity(Gravity.CENTER_HORIZONTAL);

        // فقاعة الحوار
        bubbleText = new TextView(this);
        bubbleText.setText(LocalCodeFixer.randomRoast());
        bubbleText.setTextColor(Color.BLACK);
        bubbleText.setBackgroundColor(Color.WHITE);
        bubbleText.setPadding(24, 14, 24, 14);
        bubbleText.setTextSize(13);

        // صورة نابليون على حصانه
        ImageView horseView = new ImageView(this);
        horseView.setImageResource(R.drawable.napoleon_alps);
        horseView.setAdjustViewBounds(true);
        horseView.setMaxWidth(260);
        horseView.setMaxHeight(260);

        // شريط أزرار سريع
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);

        Button btnMenu = new Button(this);
        btnMenu.setText("أوامر");
        btnMenu.setTextSize(11);
        btnMenu.setOnClickListener(v -> openCommandDialog());

        Button btnRoast = new Button(this);
        btnRoast.setText("مزحة");
        btnRoast.setTextSize(11);
        btnRoast.setOnClickListener(v -> bubbleText.setText(LocalCodeFixer.randomRoast()));

        Button btnClose = new Button(this);
        btnClose.setText("إغلاق");
        btnClose.setTextSize(11);
        btnClose.setOnClickListener(v -> stopSelf());

        bar.addView(btnMenu);
        bar.addView(btnRoast);
        bar.addView(btnClose);

        floatingView.addView(bubbleText);
        floatingView.addView(horseView);
        floatingView.addView(bar);

        int layoutType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 80;
        params.y = 240;

        windowManager.addView(floatingView, params);

        // سحب نابليون بأي مكان على الشاشة
        horseView.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            private long downTime;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        downTime = System.currentTimeMillis();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        windowManager.updateViewLayout(floatingView, params);
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (System.currentTimeMillis() - downTime < 200) {
                            bubbleText.setText(LocalCodeFixer.randomRoast());
                        }
                        return true;
                }
                return false;
            }
        });
    }

    private void openCommandDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(30, 24, 30, 24);

        final EditText langInput = new EditText(this);
        langInput.setHint("اللغة (ps1, py, sh, js, html, c)");
        langInput.setText("ps1");

        final EditText codeInput = new EditText(this);
        codeInput.setHint("الصق الكود لتصحيحه أو اكتب مهمة السكربت");
        codeInput.setMinLines(4);

        box.addView(langInput);
        box.addView(codeInput);

        AlertDialog.Builder builder = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert);
        builder.setTitle("نابليون // أوامر الكود");
        builder.setView(box);

        builder.setPositiveButton("تصحيح كود", (d, w) -> {
            String fixed = LocalCodeFixer.fixCode(codeInput.getText().toString(), langInput.getText().toString());
            copyToClipboard(fixed);
            bubbleText.setText(LocalCodeFixer.randomRoast() + " (تم النسخ)");
        });

        builder.setNeutralButton("توليد قالب", (d, w) -> {
            String tpl = LocalCodeFixer.generateTemplate(langInput.getText().toString(), codeInput.getText().toString());
            copyToClipboard(tpl);
            bubbleText.setText("السكربت جاهز في الحافظة يا قائد!");
        });

        builder.setNegativeButton("إلغاء", null);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            int dialogType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;
            dialog.getWindow().setType(dialogType);
        }
        dialog.show();
    }

    private void copyToClipboard(String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("NapoleonBuddy", text));
            Toast.makeText(this, "تم النسخ إلى الحافظة", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (floatingView != null) windowManager.removeView(floatingView);
    }
}
