package com.codingweeks.fitnessapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class NutritionActivity extends AppCompatActivity {
    int input_quantity;
    String input_food;
    EditText editTextFood;
    EditText editTextQuantity;
    Button bouton;
    String json;
    int caloriesIntake =0;
    int proteinIntake =0;
    int carbsIntake =0;
    int fatIntake =0;
    CustomProgressBar customProgressBar;
    CustomProgressBar customProgressBar_protein;
    CustomProgressBar customProgressBar_fat;
    CustomProgressBar customProgressBar_carbs;
    InputStream is;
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
        customProgressBar_protein.setMaxProgress(100);
        customProgressBar_protein.animateProgress(0, proteinIntake,2000);

        customProgressBar_carbs.setGradientType(3);
        customProgressBar_carbs.setOverflowColor(3);
        customProgressBar_carbs.setMaxProgress(500);
        customProgressBar_carbs.animateProgress(0, carbsIntake,2000);

        customProgressBar_fat.setGradientType(2);
        customProgressBar_fat.setOverflowColor(2);
        customProgressBar_fat.setMaxProgress(100);
        customProgressBar_fat.setProgress(fatIntake);
        customProgressBar_fat.animateProgress(0, fatIntake,2000);
        is =getApplicationContext().getResources().openRawResource(R.raw.food);
        json =convertStreamToString(is);

        bouton=findViewById(R.id.Button);
        bouton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editTextFood = findViewById(R.id.editText_Food);
                editTextQuantity = findViewById(R.id.editText_Quantity);
                input_food = editTextFood.getText().toString();
                input_quantity = Integer.parseInt(editTextQuantity.getText().toString());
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
            // Parser le JSON
            JSONArray jsonfoods=new JSONArray(json);
            int n=jsonfoods.length();
            int i=0;
            String jsonfood;
            do{

                jsonfood =jsonfoods.getJSONObject(i).getString("name");
                System.out.println(jsonfood.equals(input_food));
                i++;

            }while(i<n && jsonfood.equals(input_food)==false);
            i=i-1;
            String msg;
            System.out.println(n);
            System.out.println(i);
            if (jsonfood.equals(input_food)==true){
                int calories=(int)(jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("energy")*0.24*input_quantity*0.01);
                int protein_food=(int)jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("protein");
                int carbs_food=(int)jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("carbohydrate");
                int fat_food=(int)jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("fat");
                caloriesIntake =calories+ caloriesIntake;
                proteinIntake = proteinIntake +protein_food;
                carbsIntake = carbsIntake +carbs_food;
                fatIntake = fatIntake +fat_food;
                customProgressBar.animateProgress(customProgressBar.getProgress(), caloriesIntake,2000);
                customProgressBar_protein.animateProgress(customProgressBar_protein.getProgress(), proteinIntake,2000);
                customProgressBar_carbs.animateProgress(customProgressBar_carbs.getProgress(), carbsIntake,2000);
                customProgressBar_fat.animateProgress(customProgressBar_fat.getProgress(), fatIntake,2000);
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