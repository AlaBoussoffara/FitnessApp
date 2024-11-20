package com.codingweeks.fitnessapp;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
public class StartingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_starting);
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        new Handler().postDelayed(() -> {
            boolean isFirstRun = sharedPreferences.getBoolean("isFirstRun", true);
            if (isFirstRun) {
                editor.putBoolean("isFirstRun", false);
                editor.apply();
                Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                startActivity(intent);
            } else{
                String currentDate= new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());
                String lastRunDate = sharedPreferences.getString("lastRunDate", "");
                editor.putBoolean("isFirstRun", false);
                editor.apply();
                if (!currentDate.equals(lastRunDate)) {
                    editor.putString("lastRunDate", currentDate);
                    editor.apply();
                    ResetVariables();
                }

                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
            }
        }, 4000);

        scheduleNotificationForHour(10);
        scheduleNotificationForHour(14);
        scheduleNotificationForHour(18);
        scheduleNotificationForHour(22);

    }
    private void ResetVariables() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("CaloriesIntake",0 );
        editor.putInt("CaloriesBurned",0 );
        editor.putInt("ProteinIntake", 0);
        editor.putInt("CarbsIntake", 0);
        editor.putInt("FatIntake", 0);
        editor.putInt("Steps",0 );
        editor.apply();
    }
    public void scheduleNotificationForHour(int targetTime) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, targetTime);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            if (calendar.before(Calendar.getInstance())) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }
            Intent intent = new Intent(this, HydrationAlarmReceiver.class);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this, targetTime, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }
    }





