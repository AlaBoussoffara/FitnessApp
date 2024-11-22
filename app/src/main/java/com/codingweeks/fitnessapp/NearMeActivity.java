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

        // Initialisation des boutons pour les supermarchés, les gyms et les parcs.
        Button btnSupermarket = findViewById(R.id.btn_supermarket);
        Button btnGym = findViewById(R.id.btn_gym);
        Button btnParks = findViewById(R.id.btn_parks);

        // Définition des listeners pour les boutons.
        // Lorsqu'un bouton est cliqué, il appelle la méthode 'openMapsWithQuery' avec le bon type de recherche.
        btnSupermarket.setOnClickListener(v -> openMapsWithQuery("supermarket"));
        btnGym.setOnClickListener(v -> openMapsWithQuery("gym"));
        btnParks.setOnClickListener(v -> openMapsWithQuery("parks"));
    }

    // Méthode pour ouvrir Google Maps avec une requête spécifique (supermarché, gym, parc).
    private void openMapsWithQuery(String query) {
        // Vérifie si Google Maps est installé sur l'appareil en appelant la méthode isMapsInstalled().
        if (isMapsInstalled()) {
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(query)); // Utilise 'geo' pour chercher une localisation géographique.
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);  // Crée une intention pour afficher la carte.
            mapIntent.setPackage("com.google.android.apps.maps"); // Spécifie que l'intention doit être gérée par l'application Google Maps.
            startActivity(mapIntent); // Lance l'activité pour afficher Google Maps avec la requête.
        }
    }

    // Méthode pour vérifier si Google Maps est installé sur l'appareil.
    private boolean isMapsInstalled() {
        PackageManager packageManager = getPackageManager(); // Récupère le gestionnaire de packages de l'application.
        try {
            // Essaye de récupérer les informations du package de Google Maps en utilisant son nom.
            packageManager.getPackageInfo("com.google.android.apps.maps", 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false; // Si Google Maps n'est pas trouvé, retourne false.
        }
    }
}



