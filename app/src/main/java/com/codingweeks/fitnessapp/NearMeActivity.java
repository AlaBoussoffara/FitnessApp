package com.codingweeks.fitnessapp;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class NearMeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_near_me);

        Button btnSupermarket = findViewById(R.id.btn_supermarket);
        Button btnGym = findViewById(R.id.btn_gym);
        Button btnParks = findViewById(R.id.btn_parks);

        btnSupermarket.setOnClickListener(v -> openMapsWithQuery("supermarket near me"));
        btnGym.setOnClickListener(v -> openMapsWithQuery("gym near me"));
        btnParks.setOnClickListener(v -> openMapsWithQuery("parks near me"));
    }

    private void openMapsWithQuery(String query) {
        // Vérifier si Google Maps est installé
        if (isMapsInstalled()) {
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(query));
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            startActivity(mapIntent);
        } else {
            // Rediriger vers une autre activité si Google Maps n'est pas installé
            Intent intent = new Intent(this, AlternativeActivity.class);
            startActivity(intent);
        }
    }

    private boolean isMapsInstalled() {
        PackageManager packageManager = getPackageManager();
        try {
            packageManager.getPackageInfo("com.google.android.apps.maps", 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }
}



