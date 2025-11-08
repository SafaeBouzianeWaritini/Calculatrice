package ma.ensa.macalculatrice;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import android.content.Intent;
import androidx.core.view.GravityCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;

import java.util.Stack;

    public class MainActivity extends AppCompatActivity {

        private DrawerLayout drawerLayout;
        private NavigationView navigationView;

        private TextView solutionTextView;
        private TextView resultTextView;
        private StringBuilder currentInput = new StringBuilder();

        @SuppressLint("MissingInflatedId")
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_main);

            solutionTextView = findViewById(R.id.solution_tv);
            resultTextView = findViewById(R.id.result_tv);

            // Initialiser les boutons
            initializeButtons();

            drawerLayout = findViewById(R.id.drawer_layout);
            navigationView = findViewById(R.id.navigation_view);
            ImageButton menuButton = findViewById(R.id.btn_menu);
            menuButton.setOnClickListener(v -> {
                drawerLayout.openDrawer(GravityCompat.START);
            });

            // Gérer les clics sur les éléments du menu
            navigationView.setNavigationItemSelectedListener(item -> {
                int id = item.getItemId();

                if (id == R.id.menu_standard) {
                    Intent intent = new Intent(MainActivity.this, MainActivity.class);
                    startActivity(intent);
                } else if (id == R.id.menu_scientifique) {
                    Intent intent = new Intent(MainActivity.this, ScientifiqueActivity.class);
                    startActivity(intent);
                } else if (id == R.id.menu_temperature) {
                    Intent intent = new Intent(MainActivity.this, TemperatureActivity.class);
                    startActivity(intent);
                }

                drawerLayout.closeDrawer(GravityCompat.START); // ferme le menu après le clic
                return true;
            });
        }

        private void initializeButtons() {
            // Définir les boutons
            MaterialButton buttonC = findViewById(R.id.button_C);
            MaterialButton buttonAC = findViewById(R.id.button_ac);
            MaterialButton buttonEqual = findViewById(R.id.button_equal);
            MaterialButton buttonDot = findViewById(R.id.button_dot);
            MaterialButton buttonOpenBracket = findViewById(R.id.button_open_bracket);
            MaterialButton buttonCloseBracket = findViewById(R.id.button_close_bracket);
            MaterialButton buttonDivide = findViewById(R.id.button_divide);
            MaterialButton buttonMultiply = findViewById(R.id.button_multiply);
            MaterialButton buttonPlus = findViewById(R.id.button_plus);
            MaterialButton buttonSub = findViewById(R.id.button_sub);

            // Définir les boutons numériques
            for (int i = 0; i <= 9; i++) {
                int resID = getResources().getIdentifier("button_" + i, "id", getPackageName());
                MaterialButton button = findViewById(resID);
                int finalI = i;
                button.setOnClickListener(v -> appendToInput(String.valueOf(finalI)));
            }

            // Définir les actions pour les boutons
            buttonC.setOnClickListener(v -> clearLastInput());
            buttonAC.setOnClickListener(v -> clearAllInput());
            buttonDot.setOnClickListener(v -> appendToInput("."));
            buttonOpenBracket.setOnClickListener(v -> appendToInput("("));
            buttonCloseBracket.setOnClickListener(v -> appendToInput(")"));
            buttonDivide.setOnClickListener(v -> appendToInput("/"));
            buttonMultiply.setOnClickListener(v -> appendToInput("*"));
            buttonPlus.setOnClickListener(v -> appendToInput("+"));
            buttonSub.setOnClickListener(v -> appendToInput("-"));
            buttonEqual.setOnClickListener(v -> calculateResult());
        }

        private void appendToInput(String value) {
            currentInput.append(value);
            solutionTextView.setText(currentInput.toString());
        }

        private void clearLastInput() {
            if (currentInput.length() > 0) {
                currentInput.deleteCharAt(currentInput.length() - 1);
                solutionTextView.setText(currentInput.toString());
            }
        }

        private void clearAllInput() {
            currentInput.setLength(0);
            solutionTextView.setText("");
            resultTextView.setText("0");
        }

        private void calculateResult() {
            String expression = currentInput.toString();
            // Évaluer l'expression (vous pouvez utiliser une bibliothèque ou une méthode d'évaluation)
            try {
                double result = evaluateExpression(expression);
                resultTextView.setText(String.valueOf(result));
            } catch (Exception e) {
                resultTextView.setText("Error");
            }
        }

        private double evaluateExpression(String expression) {
            // Implémentez ici une méthode d'évaluation d'expression simple
            // Pour cet exemple, nous allons utiliser une méthode simple avec une pile
            // Vous pouvez utiliser une bibliothèque comme exp4j pour une évaluation plus complexe
            Stack<Double> values = new Stack<>();
            Stack<Character> ops = new Stack<>();

            for (int i = 0; i < expression.length(); i++) {
                char c = expression.charAt(i);

                if (Character.isDigit(c)) {
                    StringBuilder sb = new StringBuilder();
                    while (i < expression.length() && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                        sb.append(expression.charAt(i++));
                    }
                    values.push(Double.parseDouble(sb.toString()));
                    i--; // Ajuster l'index
                } else if (c == '(') {
                    ops.push(c);
                } else if (c == ')') {
                    while (ops.peek() != '(') {
                        values.push(applyOperation(ops.pop(), values.pop(), values.pop()));
                    }
                    ops.pop(); // Retirer '('
                } else if (isOperator(c)) {
                    while (!ops.isEmpty() && precedence(c) <= precedence(ops.peek())) {
                        values.push(applyOperation(ops.pop(), values.pop(), values.pop()));
                    }
                    ops.push(c);
                }
            }

            while (!ops.isEmpty()) {
                values.push(applyOperation(ops.pop(), values.pop(), values.pop()));
            }

            return values.pop();
        }

        private boolean isOperator(char c) {
            return c == '+' || c == '-' || c == '*' || c == '/';
        }

        private int precedence(char op) {
            switch (op) {
                case '+':
                case '-':
                    return 1;
                case '*':
                case '/':
                    return 2;
            }
            return 0;
        }

        private double applyOperation(char op, double b, double a) {
            switch (op) {
                case '+':
                    return a + b;
                case '-':
                    return a - b;
                case '*':
                    return a * b;
                case '/':
                    if (b == 0) throw new UnsupportedOperationException("Cannot divide by zero");
                    return a / b;
            }
            return 0;
        }
    }


