package com.codingweeks.fitnessapp;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SportSelectionActivity extends AppCompatActivity {
    Spinner sportSpinner, hourSpinner;
    TextView caloriesText;
    Button addButton;
    String selectedSport;
    String selectedHour;
    ProgressBar progressBar;
    int nbr_minutes= 0;
    int calories_par_heure=0;
    int Calories;
    int total=0;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sport_selection);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Le text
        caloriesText = findViewById(R.id.calories_text);

        // Initialiser la ProgressBar
        progressBar = findViewById(R.id.progress_bar);

        // Récupérer les deux spinneurs
        sportSpinner = findViewById(R.id.sport_spinner);
        hourSpinner = findViewById(R.id.hour_spinner);

        // Créer des ArrayAdapter
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.sports_array,
                android.R.layout.simple_spinner_item);
        ArrayAdapter<CharSequence> hourAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.hours_array,
                android.R.layout.simple_spinner_item);

        // Définir la vue pour les options déroulantes
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        hourAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Associer l'adapter au Spinner
        sportSpinner.setAdapter(adapter);
        hourSpinner.setAdapter(hourAdapter);

        // Ajouter un écouteur pour capturer les sélections
        sportSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedSport = parent.getItemAtPosition(position).toString();
                Toast.makeText(SportSelectionActivity.this,
                        "Sport sélectionné : " + selectedSport,
                        Toast.LENGTH_SHORT).show();
                if ("Course à pied".equals(selectedSport)) {
                    calories_par_heure = 800;
                } else if ("Natation".equals(selectedSport)) {
                    calories_par_heure = 900;
                } else if ("Cyclisme".equals(selectedSport)) {
                    calories_par_heure = 850;
                } else if ("Yoga".equals(selectedSport)) {
                    calories_par_heure = 200;
                } else if ("Musculation".equals(selectedSport)) {
                    calories_par_heure = 300;
                } else {
                    calories_par_heure = 0;
                }
                // mise à jour de l'affichage
                updateCalories();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }

        });

        hourSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedHour = parent.getItemAtPosition(position).toString();
                Toast.makeText(SportSelectionActivity.this,
                        "Heure sélectionnée : " + selectedHour,
                        Toast.LENGTH_SHORT).show();

                switch (selectedHour) {
                    case "15 minutes":
                        nbr_minutes = 15;
                        break;
                    case "30 minutes":
                        nbr_minutes = 30;
                        break;
                    case "45 minutes":
                        nbr_minutes = 45;
                        break;
                    case "1 heure":
                        nbr_minutes = 60;
                        break;
                    case "1 heure et demi":
                        nbr_minutes = 90;
                        break;
                    default:
                        nbr_minutes = 0;
                }
                // mise à jour de l'affichage
                updateCalories();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        // Le bouton
        addButton = findViewById(R.id.add_button);
        addButton.setOnClickListener(v -> {
            // Enregistrer les informations
            Toast.makeText(SportSelectionActivity.this,
                    "Sport ajouté: " + selectedSport + " pour " + selectedHour + " heures",
                    Toast.LENGTH_SHORT).show();

            //mise à jour du total
            total = total + Calories;
            progressBar.setProgress(total * 100 /2500);



            // Réinitialiser les sélections pour choisir un autre sport
            sportSpinner.setSelection(0);  // Réinitialiser le sport
            hourSpinner.setSelection(0);   // Réinitialiser la durée
            caloriesText.setText("Calories dépensées: 0");  // Réinitialiser l'affichage des calories
        });



    }

    // Méthode pour mettre à jour les calories affichées
    private void updateCalories() {
        Calories = (calories_par_heure * nbr_minutes) / 60; // Calcul
        caloriesText.setText("Calories dépensées: " + Calories);
    }
}