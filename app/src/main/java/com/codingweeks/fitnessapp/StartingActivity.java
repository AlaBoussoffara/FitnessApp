package com.codingweeks.fitnessapp;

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

        //save the hydration level
        int hydrationLevel = getHydrationLevel();
        editor.putInt("HydrationLevel", hydrationLevel);
        editor.apply();

        // Delay for 4 seconds before starting the main activity
        new Handler().postDelayed(() -> {
            // boolean to detect first run
            boolean isFirstRun = sharedPreferences.getBoolean("isFirstRun", true);
            if (isFirstRun) {
                Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                startActivity(intent);
            } else {
                //save the date of the last run
                String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());
                String lastRunDate = sharedPreferences.getString("lastRunDate", "");
                if (!currentDate.equals(lastRunDate)) {
                    editor.putString("lastRunDate", currentDate);
                    editor.apply();
                    ResetVariables();
                }
                Intent intent = new Intent(getApplicationContext(), ScrollingActivity.class);
                startActivity(intent);
            }
            finish();
        }, 4000);


    }

    private void ResetVariables() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("CaloriesIntake", 0);
        editor.putInt("CaloriesBurned", 0);
        editor.putInt("ProteinIntake", 0);
        editor.putInt("CarbsIntake", 0);
        editor.putInt("FatIntake", 0);
        editor.putInt("Steps", 0);
        editor.apply();
    }
    private int getHydrationLevel() {
        // Get Current Hour
        Calendar calendar = Calendar.getInstance();
        int currentHour = calendar.get(Calendar.HOUR_OF_DAY); // Heure en format 24h (0-23)
        // Verify if the current hour is in the range (10 AM, 2 PM, 6 PM, 10 PM)
        if (10<=currentHour && currentHour<14) {
            return 25;
        } else if (14<=currentHour && currentHour<18) {
            return 50;
        } else if (18<=currentHour && currentHour<22) {
            return 75;
        } else if (22<=currentHour) {
            return 100;
        } else{
            return 0;
        }
    }

}





