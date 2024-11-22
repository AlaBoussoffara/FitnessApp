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
}





