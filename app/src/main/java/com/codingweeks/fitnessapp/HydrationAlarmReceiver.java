package com.codingweeks.fitnessapp;

// Importation des classes nécessaires pour les notifications, préférences partagées, etc.
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import androidx.core.app.NotificationCompat;
import java.util.Calendar;

// Classe qui gère la réception des alarmes pour rappeler de s'hydrater
public class HydrationAlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        int targetTime;
        SharedPreferences sharedPreferences = context.getSharedPreferences("MyPrefs", context.MODE_PRIVATE);
        float hydrationLevelMax = sharedPreferences.getFloat("HydrationLevelMax", 0);
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        // Création d'un canal de notification pour Android 8.0 et supérieur
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "hydration_channel",
                    "Hydration Reminder",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Reminder to stay hydrated");
            notificationManager.createNotificationChannel(channel);
        }
        // Obtention de l'heure actuelle à l'aide de Calendar
        Calendar calendar = Calendar.getInstance();
        targetTime=calendar.get(Calendar.HOUR_OF_DAY);
        // Vérification de l'heure pour déterminer l'étape de la journée
        int i=1;
        if (targetTime == 10) {
            i=1;
        }
        else if (targetTime == 14) {
            i=2;
        }
        else if (targetTime == 18) {
            i=3;}
        else if (targetTime == 22) {
            i=4;
        }
        // Construction de la notification avec le titre et le contenu
        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(context, "hydration_channel")
                .setContentTitle("EngineerAlert:Stay Hydrated!")
                .setContentText("You're doing great! You've had "+Math.round(hydrationLevelMax/4*i * 10.0f) / 10.0f+"L so far.\nToday's target: "+hydrationLevelMax+" L. Keep it up!" )
                .setSmallIcon(R.mipmap.icon_round)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        notificationManager.notify((int) System.currentTimeMillis(), notificationBuilder.build());
    }
}
