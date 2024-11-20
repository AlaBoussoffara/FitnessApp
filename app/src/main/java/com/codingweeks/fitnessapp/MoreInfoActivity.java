package com.codingweeks.fitnessapp;

import android.graphics.Canvas;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class MoreInfoActivity extends AppCompatActivity {
    CustomProgressBarHydration customProgressBarHydratation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_more_info);
        customProgressBarHydratation=findViewById(R.id.customProgressBarHydration);
        checkAndExecuteTaskAtSpecificTimes();





    }
    private void checkAndExecuteTaskAtSpecificTimes() {
        // Obtenir l'heure actuelle
        Calendar calendar = Calendar.getInstance();
        int currentHour = calendar.get(Calendar.HOUR_OF_DAY); // Heure en format 24h (0-23)

        // Vérifier si l'heure est l'une des heures spécifiées (10 AM, 2 PM, 6 PM, 10 PM)
        if (10<=currentHour && currentHour<14) {
            executeTask(25);
        } else if (14<=currentHour && currentHour<18) {
            executeTask(50);
        } else if (18<=currentHour && currentHour<22) {
            executeTask(75);
        } else if (22<=currentHour && currentHour<0) {
            executeTask(100);
        }
        else{
            executeTask(0);

        }
    }
    private void executeTask(int x) {
        customProgressBarHydratation.setProgress(x);

    }
}