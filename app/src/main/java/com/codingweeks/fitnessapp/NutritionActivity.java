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
    int caloriesIntake=0;
    CustomProgressBar customProgressBar;
    InputStream is;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nutrition);

        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        int caloriesIntake = sharedPreferences.getInt("CaloriesIntake", 0);
        int caloriesIntakeMax= sharedPreferences.getInt("CaloriesIntakeMax", 3000);

        customProgressBar = findViewById(R.id.customProgressBar);
        customProgressBar.setMaxProgress(caloriesIntakeMax);
        customProgressBar.setProgress(caloriesIntake);
        customProgressBar.animateProgress(2000);

        is =getApplicationContext().getResources().openRawResource(R.raw.food);
        json =convertStreamToString(is);
        bouton=findViewById(R.id.button);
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

            }while(i<n && !jsonfood.equals(input_food));
            i=i-1;
            String msg;
            System.out.println(n);
            System.out.println(i);
            if (jsonfood.equals(input_food)){
                int calories=(int)(jsonfoods.getJSONObject(i).getJSONObject("nutrition-per-100g").getInt("energy")*0.24*input_quantity*0.01);
                caloriesIntake=calories+caloriesIntake;
                SharedPreferences sharedPreferences= getSharedPreferences("MyPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt("CaloriesIntake", caloriesIntake);
                editor.apply();
                customProgressBar.setProgress(caloriesIntake);
                customProgressBar.animateProgress(2000);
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