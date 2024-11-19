package com.codingweeks.fitnessapp;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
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
    Spinner typeSpinner, sportSpinner, hourSpinner;
    TextView caloriesText;
    Button saveButton, addButton;
    String selectedSport;
    String selectedHour;
    int nbr_minutes= 0;
    int calories_par_heure=0;
    int Calories;
    int total=0;
    LinearLayout cardContainer;
    CustomProgressBar customProgressBarActivity;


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

        // Spinner pour le type
        typeSpinner = findViewById(R.id.type_spinner);
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);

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
                System.out.println(calories_par_heure);
                updateCalories();

                selectedSport = parent.getItemAtPosition(position).toString();

                // Mise à jour des types selon le sport sélectionné
                typeAdapter.clear();
                switch (selectedSport) {
                    case "Course à pied":
                        typeAdapter.addAll("Jogging", "Sprint", "Trail");
                        break;
                    case "Natation":
                        typeAdapter.addAll("Crawl", "Papillon", "Brasse");
                        break;
                    case "Cyclisme":
                        typeAdapter.addAll("Route", "VTT", "Piste");
                        break;
                    case "Yoga":
                        typeAdapter.addAll("Hatha", "Vinyasa", "Ashtanga");
                        break;
                    case "Musculation":
                        typeAdapter.addAll("Haltères", "Poids de corps", "Machines");
                        break;
                    default:
                        typeAdapter.addAll("Aucun type disponible");
                }
                typeAdapter.notifyDataSetChanged();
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
                System.out.println(nbr_minutes);
                updateCalories();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        customProgressBarActivity = findViewById(R.id.customProgressBarActivity);
        customProgressBarActivity.setMaxProgress(5000);

        // Le bouton add
        addButton = findViewById(R.id.add_button);
        addButton.setOnClickListener(v -> {
            // Enregistrer les informations
            Toast.makeText(SportSelectionActivity.this,
                    "Sport ajouté: " + selectedSport + " pour " + selectedHour + " heures",
                    Toast.LENGTH_SHORT).show();

            //mise à jour du total
            total = total + Calories;
            customProgressBarActivity.setProgress(total);

            // Réinitialiser les sélections pour choisir un autre sport
            sportSpinner.setSelection(0);  // Réinitialiser le sport
            hourSpinner.setSelection(0);   // Réinitialiser la durée
            caloriesText.setText("Calories dépensées: 10");  // Réinitialiser l'affichage des calories
        });

        // Le bouton save
        saveButton = findViewById(R.id.save_button);
        cardContainer = findViewById(R.id.card_container);
        saveButton.setOnClickListener(v -> {
            // Ajouter une nouvelle carte
            View card = getLayoutInflater().inflate(R.layout.card_item, cardContainer, false);

            // Configurer les textes de la carte
            TextView sportText = card.findViewById(R.id.sport_text);
            TextView durationText = card.findViewById(R.id.duration_text);
            TextView typeText = card.findViewById(R.id.type_text);

            sportText.setText("Sport : " + sportSpinner.getSelectedItem().toString());
            durationText.setText("Durée : " + hourSpinner.getSelectedItem().toString());
            typeText.setText("Type : " + typeSpinner.getSelectedItem().toString());

            // Ajouter un bouton pour supprimer la carte
            Button deleteButton = card.findViewById(R.id.delete_button);
            deleteButton.setOnClickListener(deleteView -> {
                cardContainer.removeView(card);
            });

            // Ajouter la carte au conteneur
            cardContainer.addView(card);
        });
    }

    // Méthode pour mettre à jour les calories affichées
    private void updateCalories() {
        Calories = (calories_par_heure * nbr_minutes) / 60; // Calcul
        caloriesText.setText("Calories dépensées: " + Calories);
    }
}