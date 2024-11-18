package com.codingweeks.fitnessapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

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
    int calories_intake=0;
    int protein=0;
    int carbs=0;
    int fat=0;
    CustomProgressBar customProgressBar;
    CustomProgressBar customProgressBar_protein;
    CustomProgressBar customProgressBar_fat;
    CustomProgressBar customProgressBar_carbs;
    InputStream is;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nutrition);
        customProgressBar = findViewById(R.id.customProgressBar);
        customProgressBar_protein = findViewById(R.id.customProgressBar_Protein);
        customProgressBar_fat = findViewById(R.id.customProgressBar_Fat);
        customProgressBar_carbs = findViewById(R.id.customProgressBar_Carbs);
        customProgressBar.setMaxProgress(2900);
        customProgressBar.setProgress(calories_intake);
        customProgressBar.animateProgress(2000);

        customProgressBar_protein.setMaxProgress(100);
        customProgressBar_protein.setProgress(protein);
        customProgressBar_protein.animateProgress(2000);

        customProgressBar_carbs.setMaxProgress(500);
        customProgressBar_carbs.setProgress(carbs);
        customProgressBar_carbs.animateProgress(2000);

        customProgressBar_fat.setMaxProgress(100);
        customProgressBar_fat.setProgress(fat);
        customProgressBar_fat.animateProgress(2000);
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
                calories_intake=calories+calories_intake;
                protein=protein+protein_food;
                carbs=carbs+carbs_food;
                fat=fat+fat_food;
                customProgressBar.setProgress(calories_intake);
                customProgressBar.animateProgress(2000);
                customProgressBar_protein.setProgress(protein);
                customProgressBar_protein.animateProgress(2000);
                customProgressBar_carbs.setProgress(carbs);
                customProgressBar_carbs.animateProgress(2000);customProgressBar_fat.setProgress(fat);
                customProgressBar_fat.animateProgress(2000);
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