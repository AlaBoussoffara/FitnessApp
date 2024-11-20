package com.codingweeks.fitnessapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

public class AlternativeActivity extends AppCompatActivity {

    private MapView mapView;
    private FusedLocationProviderClient fusedLocationClient;
    private GeoPoint userLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_near_me);

        // Initialisation de OSMDroid
        Configuration.getInstance().setUserAgentValue(getApplicationContext().getPackageName());

        // Initialisation de la localisation
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Récupération de la MapView
        mapView = findViewById(R.id.map);
        mapView.setMultiTouchControls(true);

        // Vérification des permissions
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        // Obtenir la position de l'utilisateur
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                userLocation = new GeoPoint(location.getLatitude(), location.getLongitude());
                mapView.getController().setZoom(15.0);
                mapView.getController().setCenter(userLocation);

                // Ajouter un marqueur pour l'utilisateur
                addMarker(userLocation, "Vous êtes ici", "Votre position actuelle");
            }
        });

        // Gestion des boutons
        Button sportsButton = findViewById(R.id.sports_button);
        Button parksButton = findViewById(R.id.parks_button);
        Button supermarketsButton = findViewById(R.id.supermarkets_button);

        sportsButton.setOnClickListener(v -> addNearbyPlace("Salle de sport", 0.001, 0.001));
        parksButton.setOnClickListener(v -> addNearbyPlace("Parc", -0.001, 0.002));
        supermarketsButton.setOnClickListener(v -> addNearbyPlace("Supermarché", 0.002, -0.001));
    }

    // Ajouter un lieu proche autour de la position de l'utilisateur
    private void addNearbyPlace(String type, double latOffset, double lonOffset) {
        if (userLocation == null) return;

        GeoPoint nearbyPoint = new GeoPoint(userLocation.getLatitude() + latOffset, userLocation.getLongitude() + lonOffset);
        addMarker(nearbyPoint, type, "Lieu proche : " + type);
        mapView.getController().setCenter(nearbyPoint);
    }

    // Méthode pour ajouter un marqueur
    private void addMarker(GeoPoint point, String title, String description) {
        Marker marker = new Marker(mapView);
        marker.setPosition(point);
        marker.setTitle(title);
        marker.setSubDescription(description);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        mapView.getOverlays().add(marker);
        mapView.invalidate(); // Rafraîchir la carte
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause(); // Pause de la carte
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume(); // Reprise de la carte
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            recreate(); // Relancer l'activité après la permission
        }
    }
}
