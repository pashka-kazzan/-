package com.example.remalarm;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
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
        
        final Context context = this;

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);
        layout.setBackgroundColor(0xFF121212);

        TextView title = new TextView(context);
        title.setText("🚂 REM Будильник");
        title.setTextSize(24);
        title.setTextColor(0xFFBB86FC);
        layout.addView(title);

        EditText timeInput = new EditText(context);
        timeInput.setHint("07:30");
        layout.addView(timeInput);

        Button startBtn = new Button(context);
        startBtn.setText("Установить будильник");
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
