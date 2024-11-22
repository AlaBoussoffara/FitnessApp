package com.codingweeks.fitnessapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;


import org.json.JSONArray;
import org.json.JSONException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class NutritionActivity extends AppCompatActivity {
    int inputQuantity;
    Boolean added=false;
    ArrayAdapter<String> adapter;
    String inputFood;
    int caloriesFood;
    int proteinFood;
    int carbsFood;
    int fatFood;
    int caloriesIntake;
    int proteinIntake;
    int fatIntake;
    int carbsIntake;
    JSONArray jsonfoods;
    int n;
    String[] suggestions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nutrition);

        EditText editTextQuantity = findViewById(R.id.editText_Quantity);

        CustomProgressBar customProgressBar = findViewById(R.id.customProgressBar);
        CustomProgressBar customProgressBar_protein = findViewById(R.id.customProgressBar_Protein);
        CustomProgressBar customProgressBar_fat = findViewById(R.id.customProgressBar_Fat);
        CustomProgressBar customProgressBar_carbs = findViewById(R.id.customProgressBar_Carbs);

        InputStream is =getApplicationContext().getResources().openRawResource(R.raw.food);
        String json =convertStreamToString(is);

        try {
            jsonfoods = new JSONArray(json);
            n = jsonfoods.length();
            suggestions = new String[n];

            for (int i = 0; i < n; i++) {
                suggestions[i] = jsonfoods.getJSONObject(i).getString("name");
            }

            AutoCompleteTextView editTextFood = findViewById(R.id.editText_Food);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, suggestions);
            editTextFood.setAdapter(adapter);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        AutoCompleteTextView editTextFood = findViewById(R.id.editText_Food);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, suggestions);
        editTextFood.setAdapter(adapter);
        editTextFood.addTextChangedListener(new TextWatcher() {
            private final Handler handler = new Handler();
            private Runnable filterRunnable;

            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int after) {
                System.out.println(500);

                String input = charSequence.toString().toLowerCase();
                for (String suggestion : suggestions) {
                    if (suggestion.toLowerCase().equals(input)) {
                        return;

                    }
                }

                if (filterRunnable != null) {
                    handler.removeCallbacks(filterRunnable);}//annuler le traitemment si filterrunnable s'execute encore

                // Ajouter un délai de 300 ms pour éviter les mises à jour inutiles
                filterRunnable = () -> {
                    List<String> filteredSuggestions = new ArrayList<>();
                    for (String suggestion : suggestions) {
                        if (suggestion.toLowerCase().contains(input)) {
                            filteredSuggestions.add(suggestion);
                            System.out.println(suggestion);
                        }
                    }

                    adapter = new ArrayAdapter<>(NutritionActivity.this, android.R.layout.simple_dropdown_item_1line, filteredSuggestions);
                    editTextFood.setAdapter(adapter);
                    if (!filteredSuggestions.isEmpty() && filteredSuggestions.size()!=n) {
                        editTextFood.showDropDown();
                    } else {
                        editTextFood.dismissDropDown();
                    }

                };

                handler.postDelayed(filterRunnable, 300);
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });
        editTextFood.setOnItemClickListener((parent, view, position, id) -> {
            editTextQuantity.requestFocus(); //
            String selectedItem = (String) parent.getItemAtPosition(position);
            Toast.makeText(NutritionActivity.this, "Vous avez sélectionné : " + selectedItem, Toast.LENGTH_SHORT).show(); // Affiche un Toast pour montrer l'élément sélectionné
        });



        Button button_add =findViewById(R.id.Button_add);
        button_add.setOnClickListener(v -> {
            added=false;
            inputFood = editTextFood.getText().toString();
            if(!inputFood.isEmpty() && !editTextQuantity.getText().toString().isEmpty()){
                inputQuantity = Integer.parseInt(editTextQuantity.getText().toString());

                readJson();

                caloriesIntake =caloriesFood+ caloriesIntake;
                proteinIntake = proteinIntake +proteinFood;
                carbsIntake = carbsIntake +carbsFood;
                fatIntake = fatIntake +fatFood;


                customProgressBar.animateProgress(customProgressBar.getProgress(), caloriesIntake,2000);
                customProgressBar_protein.animateProgress(customProgressBar_protein.getProgress(), proteinIntake,2000);
                customProgressBar_carbs.animateProgress(customProgressBar_carbs.getProgress(), carbsIntake,2000);
                customProgressBar_fat.animateProgress(customProgressBar_fat.getProgress(), fatIntake,2000);

                SharedPreferences sharedPreferences= getSharedPreferences("MyPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();

                editor.putInt("CaloriesIntake", caloriesIntake);
                editor.putInt("ProteinIntake", proteinIntake);
                editor.putInt("CarbsIntake", carbsIntake);
                editor.putInt("FatIntake", fatIntake);
                editor.apply();


                editTextFood.setText("");
                editTextQuantity.setText("");
                added=true;


            }
            else{
                Toast.makeText(getApplicationContext(),"please enter all the fields correctly",Toast.LENGTH_SHORT).show();
            }

            });
        Button button_undo =findViewById(R.id.Button_undo);
        button_undo.setOnClickListener(v -> {
            if(added){
            caloriesIntake =-caloriesFood+ caloriesIntake;
            proteinIntake = proteinIntake -proteinFood;
            carbsIntake = carbsIntake -carbsFood;
            fatIntake = fatIntake -fatFood;
            customProgressBar.animateProgress(customProgressBar.getProgress(), caloriesIntake,2000);
            customProgressBar_protein.animateProgress(customProgressBar_protein.getProgress(), proteinIntake,2000);
            customProgressBar_carbs.animateProgress(customProgressBar_carbs.getProgress(), carbsIntake,2000);
            customProgressBar_fat.animateProgress(customProgressBar_fat.getProgress(), fatIntake,2000);

            SharedPreferences sharedPreferences= getSharedPreferences("MyPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();

            editor.putInt("CaloriesIntake", caloriesIntake);
            editor.putInt("ProteinIntake", proteinIntake);
            editor.putInt("CarbsIntake", carbsIntake);
            editor.putInt("FatIntake", fatIntake);
            editor.apply();
                added=false;}

            else{
                Toast.makeText(getApplicationContext(),"you can't undo",Toast.LENGTH_SHORT).show();

            }

        });


        SharedPreferences sharedPreferences= getSharedPreferences("MyPrefs", MODE_PRIVATE);

        caloriesIntake = sharedPreferences.getInt("CaloriesIntake", 0);
        proteinIntake = sharedPreferences.getInt("ProteinIntake", 0);
        fatIntake = sharedPreferences.getInt("FatIntake", 0);
        carbsIntake = sharedPreferences.getInt("CarbsIntake", 0);

        int caloriesIntakeMax= sharedPreferences.getInt("CaloriesIntakeMax", 100);
        int fatIntakeMax= sharedPreferences.getInt("FatIntakeMax", 100);
        int proteinIntakeMax= sharedPreferences.getInt("ProteinIntakeMax", 100);
        int carbsIntakeMax= sharedPreferences.getInt("CarbsIntakeMax", 500);

        customProgressBar.setMaxProgress(caloriesIntakeMax);
        customProgressBar.animateProgress(0, caloriesIntake,2000);

        customProgressBar_protein.setGradientType(1);
        customProgressBar_protein.setOverflowColor(1);
        customProgressBar_protein.setUnit("g");
        customProgressBar_protein.setMaxProgress(proteinIntakeMax);
        customProgressBar_protein.animateProgress(0, proteinIntake,2000);

        customProgressBar_carbs.setGradientType(0);
        customProgressBar_carbs.setOverflowColor(0);
        customProgressBar_carbs.setUnit("g");
        customProgressBar_carbs.setMaxProgress(carbsIntakeMax);
        customProgressBar_carbs.animateProgress(0, carbsIntake,2000);

        customProgressBar_fat.setGradientType(2);
        customProgressBar_fat.setOverflowColor(2);
        customProgressBar_fat.setUnit("g");
        customProgressBar_fat.setMaxProgress(fatIntakeMax);
        customProgressBar_fat.animateProgress(0, fatIntake,2000);

    }
    // convertire un texte brut  en un String
    public String convertStreamToString(InputStream is) {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder stringBuilder = new StringBuilder();
        String line;
        try {
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line).append("\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return stringBuilder.toString();
    }


    public void readJson() {
        try {
            int i=0;
            String jsonfoodText;
            do{

                jsonfoodText =jsonfoods.getJSONObject(i).getString("name");
                i++;

            }while(i<n && !jsonfoodText.equals(inputFood));
            i=i-1;
            String msg;
            if (jsonfoodText.equals(inputFood)){
                caloriesFood=(int)(jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("energy")*0.24* inputQuantity *0.01);
                proteinFood=(int)(jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("protein")* inputQuantity *0.01);
                carbsFood=(int)(jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("carbohydrate")* inputQuantity *0.01);
                fatFood=(int)(jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("fat")* inputQuantity *0.01);
                msg="you have added "+caloriesFood+" Kcal to your calories intake";}
            else{
                msg="we can't find this item";
            }
            Toast.makeText(getApplicationContext(),msg,Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}