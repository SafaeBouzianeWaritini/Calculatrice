package ma.ensa.macalculatrice;

import static java.lang.Math.PI;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

import java.util.Stack;

public class ScientifiqueActivity extends AppCompatActivity {


    private TextView solutionTextView;
    private TextView resultTextView;
    private StringBuilder currentInput = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scientifique);

        // Liaison avec les TextViews
        solutionTextView = findViewById(R.id.solution_tv_sci);
        resultTextView = findViewById(R.id.result_tv_sci);

        // Liaison avec les boutons scientifiques
        MaterialButton buttonSin = findViewById(R.id.button_sin);
        MaterialButton buttonCos = findViewById(R.id.button_cos);
        MaterialButton buttonTan = findViewById(R.id.button_tan);
        MaterialButton buttonLog = findViewById(R.id.button_log);
        MaterialButton buttonLn = findViewById(R.id.button_ln);
        MaterialButton buttonPow = findViewById(R.id.button_pow);
        MaterialButton buttonSqrt = findViewById(R.id.button_sqrt);
        MaterialButton buttonPi = findViewById(R.id.button_pi);
        MaterialButton buttonC = findViewById(R.id.button_C);
        @SuppressLint({"MissingInflatedId", "LocalSuppress"})
        MaterialButton buttonAC = findViewById(R.id.button_ac);
        @SuppressLint({"MissingInflatedId", "LocalSuppress"})
        MaterialButton buttonEqual = findViewById(R.id.button_equal);
        MaterialButton buttonDot = findViewById(R.id.button_dot);
        @SuppressLint({"MissingInflatedId", "LocalSuppress"})
        MaterialButton buttonOpenBracket = findViewById(R.id.button_open_bracket);
        @SuppressLint({"MissingInflatedId", "LocalSuppress"})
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


        // Actions sur les boutons scientifiques
        buttonSin.setOnClickListener(v -> appendToInput("sin("));
        buttonCos.setOnClickListener(v -> appendToInput("cos("));
        buttonTan.setOnClickListener(v -> appendToInput("tan("));
        buttonLog.setOnClickListener(v -> appendToInput("log("));
        buttonLn.setOnClickListener(v -> appendToInput("ln("));
        buttonPow.setOnClickListener(v -> appendToInput("^"));
        buttonSqrt.setOnClickListener(v -> appendToInput("√("));
        buttonPi.setOnClickListener(v -> appendToInput("π"));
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

        // Bouton retour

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

        // Remplacer les fonctions scientifiques par celles reconnues en Java
        expression = expression.replaceAll("sin", "sin");
        expression = expression.replaceAll("cos", "cos");
        expression = expression.replaceAll("tan", "tan");
        expression = expression.replaceAll("log", "log10");
        expression = expression.replaceAll("ln", "log");
        expression = expression.replaceAll("√", "sqrt");
        expression = expression.replaceAll("π", String.valueOf(PI));

        try {
            double result = eval(expression);
            resultTextView.setText(String.valueOf(result));
        } catch (Exception e) {
            resultTextView.setText("Erreur");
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

    public static double eval(final String str) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Caractère inattendu: " + (char) ch);
                return x;
            }

            // +, -
            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            // *, /
            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if      (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor(); // unaire +
                if (eat('-')) return -parseFactor(); // unaire -

                double x;
                int startPos = this.pos;
                if (eat('(')) { // parenthèse
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') { // nombre
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else if (ch >= 'a' && ch <= 'z') { // fonction scientifique
                    while (ch >= 'a' && ch <= 'z') nextChar();
                    String func = str.substring(startPos, this.pos);
                    x = parseFactor();
                    switch (func) {
                        case "sin": x = Math.sin(Math.toRadians(x)); break;
                        case "cos": x = Math.cos(Math.toRadians(x)); break;
                        case "tan": x = Math.tan(Math.toRadians(x)); break;
                        case "log": x = Math.log(x); break;
                        case "log10": x = Math.log10(x); break;
                        case "sqrt": x = Math.sqrt(x); break;
                        default: throw new RuntimeException("Fonction inconnue: " + func);
                    }
                } else {
                    throw new RuntimeException("Caractère inattendu: " + (char) ch);
                }

                if (eat('^')) x = Math.pow(x, parseFactor()); // puissance

                return x;
            }
        }.parse();
    }

}