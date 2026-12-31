package com.example.calculator;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.calculator.evaluator.ExpressionEvaluator;
import com.example.calculator.evaluator.InfixEvaluator;
import com.example.calculator.evaluator.PostfixEvaluator;
import com.example.calculator.evaluator.PrefixEvaluator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import android.graphics.Color;
import android.content.res.ColorStateList;

import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {
    private MaterialButtonToggleGroup expressionTypeGroup;
    private TextInputEditText etExpression;
    private TextInputLayout expressionInputLayout;
    private LinearLayout variablesContainer;
    private TextView tvVariableCount;
    private TextView tvVariableHint;
    private TextView tvNoVariables;
    private MaterialCardView resultCard;
    private MaterialCardView resultIconContainer;
    private TextView tvResultIcon;
    private TextView tvResultStatus;
    private TextView tvResultValue;
    private TextView tvResultMessage;
    private TextView tvNormalizedExpression;
    private MaterialButton btnCalculate;
    private MaterialCardView btnHistory;
    private MaterialButton btnInfix;
    private MaterialButton btnPrefix;
    private MaterialButton btnPostfix;
    private String calculationType;
    private LinearLayout resultBackground;
    private HashMap<Character, TextInputEditText> variableInputs = new HashMap<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.calculatorScrollView), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        expressionTypeGroup = findViewById(R.id.expressionTypeGroup);
        etExpression = findViewById(R.id.etExpression);
        expressionInputLayout = findViewById(R.id.expressionInputLayout);
        variablesContainer = findViewById(R.id.variablesContainer);
        tvVariableCount = findViewById(R.id.tvVariableCount);
        tvVariableHint = findViewById(R.id.tvVariableHint);
        tvNoVariables = findViewById(R.id.tvNoVariables);
        resultCard = findViewById(R.id.resultCard);
        resultIconContainer = findViewById(R.id.resultIconContainer);
        tvResultIcon = findViewById(R.id.tvResultIcon);
        tvResultStatus = findViewById(R.id.tvResultStatus);
        tvResultValue = findViewById(R.id.tvResultValue);
        tvResultMessage = findViewById(R.id.tvResultMessage);
        tvNormalizedExpression = findViewById(R.id.tvNormalizedExpression);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnHistory = findViewById(R.id.btnHistory);
        btnInfix = findViewById(R.id.btnInfix);
        btnPrefix = findViewById(R.id.btnPrefix);
        btnPostfix = findViewById(R.id.btnPostfix);
        calculationType = "INFIX";
        updateExpressionTypeUI("Infix");
        resultBackground = findViewById(R.id.resultBackground);

        expressionTypeGroup.addOnButtonCheckedListener(
                new MaterialButtonToggleGroup.OnButtonCheckedListener() {
                    @Override
                    public void onButtonChecked(MaterialButtonToggleGroup group, int checkedId, boolean isChecked) {
                        if (isChecked) {
                            if (checkedId == R.id.btnInfix) {
                                calculationType = "INFIX";
                                updateExpressionTypeUI("Infix");
                            } else if (checkedId == R.id.btnPrefix) {
                                calculationType = "PREFIX";
                                updateExpressionTypeUI("Prefix");
                            } else if (checkedId == R.id.btnPostfix) {
                                calculationType = "POSTFIX";
                                updateExpressionTypeUI("Postfix");
                            }
                        }

                    }

                }
        );

        btnCalculate.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        // Step 1: Get expression
                        String expression = getExpressionInput();

                        if (expression == null) {
                            return;
                        }

                        // Step 2: Get variable values
                        HashMap<Character, Double> values = getVariableValues();

                        if (values == null) {
                            return;
                        }

                        // Step 3: Replace variables
                        String finalExpression = replaceVariables(expression, values);

                        try {

                            // Step 4: Select evaluator
                            ExpressionEvaluator evaluator = getEvaluator();

                            // Step 5: Evaluate expression
                            double result = evaluator.evaluate(finalExpression);

                            // Step 6: Show successful result
                            updateResultCardUI(true);

                            resultCard.setVisibility(View.VISIBLE);

                            tvResultIcon.setText("✓");
                            tvResultStatus.setText("Calculation Successful");
                            tvResultValue.setText(String.valueOf(result));
                            tvResultMessage.setText("Expression evaluated successfully.");
                            tvNormalizedExpression.setText(finalExpression);

                        } catch (RuntimeException e) {
                            updateResultCardUI(false);
                            // Step 7: Show error
                            resultCard.setVisibility(View.VISIBLE);

                            tvResultIcon.setText("!");
                            tvResultStatus.setText("Calculation Failed");
                            tvResultValue.setText("Error");
                            tvResultMessage.setText(e.getMessage());
                            tvNormalizedExpression.setText(finalExpression);

                            Log.e("CALCULATOR", "Evaluation error", e);
                        }
                    }
                }
        );
    }
    private String getExpressionInput() {

        String expression = etExpression.getText().toString().trim();

        if(expression.isEmpty()){
            expressionInputLayout.setError("Please enter an expression");
            return null;
        } else {
            expressionInputLayout.setError(null);
        }
        ArrayList<Character> variables = findVariables(expression);

        updateVariableInputs(variables);
        return expression;
    }
    private ArrayList<Character> findVariables(String expression){
        ArrayList<Character> variables = new ArrayList<>();
        char[] alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();

        for(int i = 0 ; i < expression.length() ; i++){
            if(exist(alphabet,expression.charAt(i)) && !variables.contains(expression.charAt(i))){
                variables.add(expression.charAt(i));

            }
        }

        if (variables.isEmpty()) {
            tvVariableCount.setText("0 variables");
            tvNoVariables.setVisibility(View.VISIBLE);
        } else {
            if (variables.size() == 1) {
                tvVariableCount.setText("1 variable");
            } else {
                tvVariableCount.setText(variables.size() + " variables");
            }
            tvNoVariables.setVisibility(View.GONE);
        }

        return variables;
    }
    private boolean exist(char[] array , char x){
        for(char item : array){
            if(item == x){
                return true;
            }
        }
        return false;
    }
    private TextInputEditText createVariableInput(char variable) {

        TextInputLayout inputLayout = new TextInputLayout(this);

        LinearLayout.LayoutParams layoutParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        layoutParams.bottomMargin = (int) (12 * getResources()
                .getDisplayMetrics().density);

        inputLayout.setLayoutParams(layoutParams);
        inputLayout.setHint("Value of " + variable);

        TextInputEditText editText = new TextInputEditText(this);

        editText.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );

        editText.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER |
                        android.text.InputType.TYPE_NUMBER_FLAG_SIGNED |
                        android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        inputLayout.addView(editText);
        variablesContainer.addView(inputLayout);

        return editText;
    }

    private void updateVariableInputs(ArrayList<Character> variables) {

        // Check if the variables have changed
        if (variableInputs.size() == variables.size()) {

            boolean sameVariables = true;

            for (Character variable : variables) {

                if (!variableInputs.containsKey(variable)) {
                    sameVariables = false;
                    break;
                }
            }

            // Keep previous inputs if variables are the same
            if (sameVariables) {
                return;
            }
        }

        // Remove previous input fields
        variablesContainer.removeAllViews();

        // Clear previous variable references
        variableInputs.clear();

        // Create new input fields
        for (Character variable : variables) {

            TextInputEditText editText = createVariableInput(variable);

            variableInputs.put(variable, editText);
        }
    }

    private HashMap<Character, Double> getVariableValues() {

        // 1. Create a new HashMap
        HashMap<Character, Double> variableValues = new HashMap<>();

        // 2. Iterate through variableInputs
        for (HashMap.Entry<Character, TextInputEditText> entry
                : variableInputs.entrySet()) {

            // 3. Get variable name
            char variable = entry.getKey();

            // 4. Get input text
            String input = entry.getValue()
                    .getText()
                    .toString()
                    .trim();

            // 5. Check if input is empty
            if (input.isEmpty()) {
                entry.getValue().setError("Please enter a value");
                return null;
            }

            try {
                entry.getValue().setError(null);
                // 6. Convert String to Double
                double value = Double.parseDouble(input);

                // 7. Store variable and its value
                variableValues.put(variable, value);

            } catch (NumberFormatException e) {

                // 8. Handle invalid input
                entry.getValue().setError("Invalid number");
                return null;
            }
        }

        return variableValues;
    }

    private String replaceVariables(String expression , HashMap<Character,Double> variableValue){
        StringBuilder builder = new StringBuilder();
        for(int i = 0 ; i < expression.length() ; i++){
            if(variableValue.containsKey(expression.charAt(i)))
                builder.append(variableValue.get(expression.charAt(i)));
            else
                builder.append(expression.charAt(i));
        }

        return builder.toString();

    }

    private ExpressionEvaluator getEvaluator() {

        if (calculationType.equals("INFIX")) {
            return new InfixEvaluator();

        } else if (calculationType.equals("PREFIX")) {
            return new PrefixEvaluator();

        } else if (calculationType.equals("POSTFIX")) {
            return new PostfixEvaluator();
        }

        throw new IllegalArgumentException("Unknown expression type");
    }

    private void updateExpressionTypeUI(String selectedType) {

        int purple = Color.parseColor("#7654E8");
        int normal = Color.parseColor("#FFFFFF");
        int darkText = Color.parseColor("#333333");

        btnInfix.setBackgroundTintList(ColorStateList.valueOf(
                selectedType.equals("Infix") ? purple : normal));

        btnPrefix.setBackgroundTintList(ColorStateList.valueOf(
                selectedType.equals("Prefix") ? purple : normal));

        btnPostfix.setBackgroundTintList(ColorStateList.valueOf(
                selectedType.equals("Postfix") ? purple : normal));

        btnInfix.setTextColor(selectedType.equals("Infix") ? Color.WHITE : darkText);
        btnPrefix.setTextColor(selectedType.equals("Prefix") ? Color.WHITE : darkText);
        btnPostfix.setTextColor(selectedType.equals("Postfix") ? Color.WHITE : darkText);
    }

    private void updateResultCardUI(boolean isSuccess) {

        int startColor;
        int centerColor;
        int endColor;
        int strokeColor;
        int iconBackgroundColor;
        int iconColor;

        if (isSuccess) {

            // Success - Green
            startColor = Color.parseColor("#167D45");
            centerColor = Color.parseColor("#219653");
            endColor = Color.parseColor("#38B66A");

            strokeColor = Color.parseColor("#8AD5A5");
            iconBackgroundColor = Color.parseColor("#CFF0D9");
            iconColor = Color.parseColor("#219653");

        } else {

            // Error - Red
            startColor = Color.parseColor("#B3261E");
            centerColor = Color.parseColor("#D64545");
            endColor = Color.parseColor("#F06A6A");

            strokeColor = Color.parseColor("#F2A5A5");
            iconBackgroundColor = Color.parseColor("#FFDADA");
            iconColor = Color.parseColor("#D64545");
        }

        // Change the entire inner result background
        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{
                        startColor,
                        centerColor,
                        endColor
                }
        );

        background.setCornerRadius(
                25 * getResources().getDisplayMetrics().density
        );

        resultBackground.setBackground(background);

        // Update outer card border
        resultCard.setCardBackgroundColor(centerColor);
        resultCard.setStrokeColor(strokeColor);

        // Update result icon
        resultIconContainer.setCardBackgroundColor(iconBackgroundColor);
        tvResultIcon.setTextColor(iconColor);

        // Keep status readable
        tvResultStatus.setTextColor(Color.WHITE);
    }

}