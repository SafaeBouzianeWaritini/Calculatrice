package ma.ensa.macalculatrice;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class TemperatureActivity extends AppCompatActivity {

    // Déclaration des éléments de l'interface
    EditText inputTemperature;
    Spinner spinnerFrom, spinnerTo;
    TextView resultTemp;
    MaterialButton buttonConvert, buttonBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_temperature); // Lien avec le layout XML

        // Initialisation des vues
        inputTemperature = findViewById(R.id.input_temperature);
        spinnerFrom = findViewById(R.id.spinner_from);
        spinnerTo = findViewById(R.id.spinner_to);
        resultTemp = findViewById(R.id.result_temp);
        buttonConvert = findViewById(R.id.button_convert);
        buttonBack = findViewById(R.id.button_back_temp);

        // Liste des unités de température
        String[] units = {"Celsius (°C)", "Fahrenheit (°F)", "Kelvin (K)"};

        // Adaptateur pour les spinners (menu déroulant)
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, units);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrom.setAdapter(adapter);
        spinnerTo.setAdapter(adapter);

        // Action du bouton Convertir
        buttonConvert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                convertTemperature();
            }
        });

        // Action du bouton Retour vers la calculatrice principale
        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TemperatureActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    // Fonction de conversion
    private void convertTemperature() {
        String inputStr = inputTemperature.getText().toString();

        // Vérification que l'utilisateur a saisi une valeur
        if (inputStr.isEmpty()) {
            resultTemp.setText("⚠ Entrez une valeur !");
            return;
        }

        double inputValue = Double.parseDouble(inputStr);
        String fromUnit = spinnerFrom.getSelectedItem().toString();
        String toUnit = spinnerTo.getSelectedItem().toString();
        double result = 0;

        // Conversion selon les unités choisies
        if (fromUnit.equals(toUnit)) {
            result = inputValue;
        } else if (fromUnit.contains("Celsius")) {
            if (toUnit.contains("Fahrenheit")) result = (inputValue * 9/5) + 32;
            else if (toUnit.contains("Kelvin")) result = inputValue + 273.15;
        } else if (fromUnit.contains("Fahrenheit")) {
            if (toUnit.contains("Celsius")) result = (inputValue - 32) * 5/9;
            else if (toUnit.contains("Kelvin")) result = ((inputValue - 32) * 5/9) + 273.15;
        } else if (fromUnit.contains("Kelvin")) {
            if (toUnit.contains("Celsius")) result = inputValue - 273.15;
            else if (toUnit.contains("Fahrenheit")) result = ((inputValue - 273.15) * 9/5) + 32;
        }

        // Affichage du résultat
        resultTemp.setText(String.format("Résultat : %.2f", result));
    }
}