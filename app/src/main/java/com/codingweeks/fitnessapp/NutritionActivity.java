package com.codingweeks.fitnessapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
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
    String inputFood;
    AutoCompleteTextView editTextFood;
    ArrayAdapter<String> adapter;
    EditText editTextQuantity;
    Button button;
    String json;
    int caloriesIntake =0;
    int proteinIntake =0;
    int carbsIntake =0;
    int fatIntake =0;
    int n;
    JSONArray jsonfoods;
    CustomProgressBar customProgressBar;
    CustomProgressBar customProgressBar_protein;
    CustomProgressBar customProgressBar_fat;
    CustomProgressBar customProgressBar_carbs;
    InputStream is;
    String[] suggestions;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nutrition);

        SharedPreferences sharedPreferences= getSharedPreferences("MyPrefs", MODE_PRIVATE);
        caloriesIntake = sharedPreferences.getInt("CaloriesIntake", 0);
        proteinIntake = sharedPreferences.getInt("ProteinIntake", 0);
        fatIntake = sharedPreferences.getInt("FatIntake", 0);
        carbsIntake = sharedPreferences.getInt("CarbsIntake", 0);

        int caloriesIntakeMax= sharedPreferences.getInt("CaloriesIntakeMax", 3000);
        int fatIntakeMax= sharedPreferences.getInt("FatIntakeMax", 100);
        int proteinIntakeMax= sharedPreferences.getInt("ProteinIntakeMax", 100);
        int carbsIntakeMax= sharedPreferences.getInt("CarbsIntakeMax", 500);

        customProgressBar = findViewById(R.id.customProgressBar);
        customProgressBar_protein = findViewById(R.id.customProgressBar_Protein);
        customProgressBar_fat = findViewById(R.id.customProgressBar_Fat);
        customProgressBar_carbs = findViewById(R.id.customProgressBar_Carbs);

        customProgressBar.setMaxProgress(caloriesIntakeMax);
        customProgressBar.animateProgress(0, caloriesIntake,2000);

        customProgressBar_protein.setGradientType(1);
        customProgressBar_protein.setOverflowColor(1);
        customProgressBar_protein.setMaxProgress(proteinIntakeMax);
        customProgressBar_protein.animateProgress(0, proteinIntake,2000);

        customProgressBar_carbs.setGradientType(3);
        customProgressBar_carbs.setOverflowColor(3);
        customProgressBar_carbs.setMaxProgress(carbsIntakeMax);
        customProgressBar_carbs.animateProgress(0, carbsIntake,2000);

        customProgressBar_fat.setGradientType(2);
        customProgressBar_fat.setOverflowColor(2);
        customProgressBar_fat.setMaxProgress(fatIntakeMax);
        customProgressBar_fat.animateProgress(0, fatIntake,2000);

        is =getApplicationContext().getResources().openRawResource(R.raw.food);
        json =convertStreamToString(is);

        button =findViewById(R.id.Button);
        try {
            jsonfoods = new JSONArray(json);

            n = jsonfoods.length();


            suggestions = new String[n];
            for (int i = 0; i < n; i++) {
                suggestions[i] = jsonfoods.getJSONObject(i).getString("name");
            }
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, suggestions);
        editTextFood = findViewById(R.id.editText_Food);
        editTextFood.setAdapter(adapter);
        editTextFood.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int after) {
                String input = charSequence.toString().toLowerCase();
                List<String> filteredSuggestions = new ArrayList<>();

                for (String suggestion : suggestions) {
                    if (suggestion.toLowerCase().startsWith(input)) {
                        filteredSuggestions.add(suggestion);
                    }
                }


                adapter = new ArrayAdapter<>(NutritionActivity.this, android.R.layout.simple_dropdown_item_1line, filteredSuggestions);
                editTextFood.setAdapter(adapter);

//                adapter.addAll(filteredSuggestions);
//                adapter.notifyDataSetChanged();
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });
        editTextFood.setOnItemClickListener((parent, view, position, id) -> {
            String selectedValue = (String) parent.getItemAtPosition(position);
            Toast.makeText(NutritionActivity.this, "Vous avez sélectionné : " + selectedValue, Toast.LENGTH_SHORT).show();
        });



        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //editTextFood = findViewById(R.id.editText_Food);
                editTextQuantity = findViewById(R.id.editText_Quantity);
                inputFood = editTextFood.getText().toString();
                inputQuantity = Integer.parseInt(editTextQuantity.getText().toString());
                editTextFood.setText("");
                editTextQuantity.setText("");
                readJson();
            }
        });
    }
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
            String jsonfood;
            do{

                jsonfood =jsonfoods.getJSONObject(i).getString("name");
                System.out.println(jsonfood.equals(inputFood));
                i++;

            }while(i<n && jsonfood.equals(inputFood)==false);
            i=i-1;
            String msg;
            System.out.println(n);
            System.out.println(i);
            if (jsonfood.equals(inputFood)==true){
                int calories=(int)(jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("energy")*0.24* inputQuantity *0.01);
                int protein_food=(int)(jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("protein")* inputQuantity *0.01);
                int carbs_food=(int)(jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("carbohydrate")* inputQuantity *0.01);
                int fat_food=(int)(jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("fat")* inputQuantity *0.01);
                caloriesIntake =calories+ caloriesIntake;
                proteinIntake = proteinIntake +protein_food;
                carbsIntake = carbsIntake +carbs_food;
                fatIntake = fatIntake +fat_food;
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
                msg="you have added "+calories+" Kcal to your calories intake";}
            else{
                msg="we can't find this item";
            }
            Toast.makeText(getApplicationContext(),msg,Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}