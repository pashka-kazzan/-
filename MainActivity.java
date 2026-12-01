package com.example.remalarm;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Включаем полноэкранный режим (скрываем статус-бар и навигацию)
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);

        final Context context = this;

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 150, 50, 50);
        layout.setBackgroundColor(0xFF121212);
        
        // Растягиваем на весь экран
        layout.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));

        TextView title = new TextView(context);
        title.setText("🚂 REM Будильник");
        title.setTextSize(28);
        title.setTextColor(0xFFBB86FC);
        title.setPadding(0, 0, 0, 50);
        layout.addView(title);

        TextView desc = new TextView(context);
        desc.setText("Введите время пробуждения (ЧЧ:ММ):");
        desc.setTextSize(16);
        desc.setTextColor(0xFFE0E0E0);
        desc.setPadding(0, 0, 0, 20);
        layout.addView(desc);

        EditText timeInput = new EditText(context);
        timeInput.setHint("07:30");
        timeInput.setTextColor(0xFFE0E0E0);
        timeInput.setHintTextColor(0xFF808080);
        timeInput.setBackgroundColor(0xFF2C2C2C);
        timeInput.setPadding(30, 30, 30, 30);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        inputParams.setMargins(0, 0, 0, 40);
        timeInput.setLayoutParams(inputParams);
        layout.addView(timeInput);

        Button startBtn = new Button(context);
        startBtn.setText("Установить будильник");
        startBtn.setTextSize(18);
        startBtn.setBackgroundColor(0xFFBB86FC);
        startBtn.setTextColor(0xFF000000);
        startBtn.setPadding(0, 30, 0, 30);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        startBtn.setLayoutParams(btnParams);
        layout.addView(startBtn);
        
        setContentView(layout);

        startBtn.setOnClickListener(v -> {
            String timeStr = timeInput.getText().toString();
            if (timeStr.isEmpty()) {
                Toast.makeText(context, "Введите время!", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                String[] parts = timeStr.split(":");
                int hour = Integer.parseInt(parts[0]);
                int minute = Integer.parseInt(parts[1]);

                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.HOUR_OF_DAY, hour);
                calendar.set(Calendar.MINUTE, minute);
                calendar.set(Calendar.SECOND, 0);

                if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_MONTH, 1);
                }

                AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                Intent intent = new Intent(context, AlarmService.class);
                PendingIntent pendingIntent = PendingIntent.getService(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

                if (alarmManager != null) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                }
                Toast.makeText(context, "Будильник установлен на " + timeStr, Toast.LENGTH_LONG).show();

            } catch (Exception e) {
                Toast.makeText(context, "Неверный формат времени!", Toast.LENGTH_SHORT).show();
            }
        });
    }
                    }
