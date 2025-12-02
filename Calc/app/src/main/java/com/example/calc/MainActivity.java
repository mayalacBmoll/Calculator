package com.example.calc;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private TextView display;

    private double firstOperand = 0;
    private String currentOperator = "";
    private boolean startingNewNumber = true;
    private Double memoryValue = null;   // null = empty memory


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        display = findViewById(R.id.display);

        // Initialize calculator logic
        setupNumberButtons();
        setupOperatorButtons();
        setupDecimalButton();
        setupEqualsButton();
        setupClearButton();
        setupMemoryButtons();
        setupClearEntryButton();

        // Add animations to ALL buttons
        applyAnimationsToAllButtons();
    }


    // ======================================================
    //  BUTTON ANIMATION WRAPPER
    // ======================================================

    private void applyAnimationsToAllButtons() {
        int[] allBtnIds = {
                // Number buttons
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,

                // Operators
                R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide,

                // Special buttons
                R.id.btnDot, R.id.btnEquals, R.id.btnC, R.id.btnCE, R.id.btnDel,
                R.id.btnPercent, R.id.btnPlusMinus, R.id.btnSquare,
                R.id.btnSqrt, R.id.btnOneOverX,

                // Memory buttons
                R.id.btnMC, R.id.btnMR, R.id.btnMplus, R.id.btnMminus,
                R.id.btnMS, R.id.btnMv
        };

        for (int id : allBtnIds) {
            View btn = findViewById(id);
            if (btn != null) {
                animateButton(btn);
            }
        }
    }

    private void animateButton(View btn) {
        btn.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.press));
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.release));
                    break;
            }
            return false; // allow click to still trigger
        });
    }


    // ======================================================
    // NUMBER INPUT
    // ======================================================

    private void setupNumberButtons() {
        int[] numberBtnIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            appendNumber(b.getText().toString());
        };

        for (int id : numberBtnIds) {
            findViewById(id).setOnClickListener(listener);
        }
    }

    private void appendNumber(String digit) {
        String current = display.getText().toString();

        if (startingNewNumber || current.equals("0")) {
            display.setText(digit);
            startingNewNumber = false;
        } else {
            display.setText(current + digit);
        }
    }


    // ======================================================
    // OPERATORS
    // ======================================================

    private void setupOperatorButtons() {
        int[] opBtnIds = {
                R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide
        };

        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            selectOperator(b.getText().toString());
        };

        for (int id : opBtnIds) {
            findViewById(id).setOnClickListener(listener);
        }
    }

    private void selectOperator(String op) {
        firstOperand = Double.parseDouble(display.getText().toString());
        currentOperator = op;
        startingNewNumber = true; // next number overwrites screen
    }


    // ======================================================
    // DECIMAL BUTTON
    // ======================================================

    private void setupDecimalButton() {
        Button dot = findViewById(R.id.btnDot);

        dot.setOnClickListener(v -> {
            String current = display.getText().toString();

            if (startingNewNumber) {
                display.setText("0.");
                startingNewNumber = false;
                return;
            }

            if (!current.contains(".")) {
                display.setText(current + ".");
            }
        });
    }


    // ======================================================
    // EQUALS BUTTON
    // ======================================================

    private void setupEqualsButton() {
        Button equals = findViewById(R.id.btnEquals);
        equals.setOnClickListener(v -> calculateResult());
    }

    private void calculateResult() {
        if (currentOperator.isEmpty()) return;

        double secondOperand = Double.parseDouble(display.getText().toString());
        double result = 0;

        switch (currentOperator) {
            case "+":
                result = firstOperand + secondOperand;
                break;
            case "−":
                result = firstOperand - secondOperand;
                break;
            case "×":
                result = firstOperand * secondOperand;
                break;
            case "÷":
                if (secondOperand == 0) {
                    display.setText("Error");
                    startingNewNumber = true;
                    return;
                }
                result = firstOperand / secondOperand;
                break;
        }

        display.setText(formatResult(result));
        startingNewNumber = true;
        currentOperator = "";
    }

    private String formatResult(double value) {
        if (value == (long) value)
            return String.format("%d", (long) value);
        else
            return String.format("%s", value);
    }


    // ======================================================
    // CLEAR BUTTON (C)
    // ======================================================

    private void setupClearButton() {
        Button clear = findViewById(R.id.btnC);
        clear.setOnClickListener(v -> {
            display.setText("0");
            firstOperand = 0;
            currentOperator = "";
            startingNewNumber = true;
        });
    }


    // ======================================================
    // CLEAR ENTRY (CE)
    // ======================================================

    private void setupClearEntryButton() {
        Button ce = findViewById(R.id.btnCE);
        ce.setOnClickListener(v -> {
            display.setText("0");
            startingNewNumber = true;
        });
    }


    // ======================================================
    // MEMORY BUTTONS
    // ======================================================

    private void setupMemoryButtons() {
        Button btnMC = findViewById(R.id.btnMC);
        Button btnMR = findViewById(R.id.btnMR);
        Button btnMplus = findViewById(R.id.btnMplus);
        Button btnMminus = findViewById(R.id.btnMminus);
        Button btnMS = findViewById(R.id.btnMS);
        Button btnMv = findViewById(R.id.btnMv);

        btnMC.setOnClickListener(v -> {
            memoryValue = null;
            showTemporaryMessage("Memory cleared");
        });

        btnMR.setOnClickListener(v -> {
            if (memoryValue != null) {
                display.setText(formatResult(memoryValue));
                startingNewNumber = true;
            } else {
                showTemporaryMessage("Memory empty");
            }
        });

        btnMS.setOnClickListener(v -> {
            memoryValue = Double.parseDouble(display.getText().toString());
            showTemporaryMessage("Saved to memory");
            startingNewNumber = true;
        });

        btnMplus.setOnClickListener(v -> {
            double current = Double.parseDouble(display.getText().toString());
            if (memoryValue == null) memoryValue = 0.0;
            memoryValue += current;
            showTemporaryMessage("Added to memory");
            startingNewNumber = true;
        });

        btnMminus.setOnClickListener(v -> {
            double current = Double.parseDouble(display.getText().toString());
            if (memoryValue == null) memoryValue = 0.0;
            memoryValue -= current;
            showTemporaryMessage("Subtracted from memory");
            startingNewNumber = true;
        });

        btnMv.setOnClickListener(v -> {
            if (memoryValue != null)
                showTemporaryMessage("Memory: " + formatResult(memoryValue));
            else
                showTemporaryMessage("Memory empty");
        });
    }

    private void showTemporaryMessage(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

}
