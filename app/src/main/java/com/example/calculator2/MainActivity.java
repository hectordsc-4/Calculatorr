package com.example.calculator2;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Variables con nombres diferentes pero misma funcionalidad
    private TextView displayScreen;
    private TextView memoryStatus;
    private String inputBuffer = "";
    private String activeOperator = "";
    private double storedValue = 0;
    private boolean resetInput = true;
    private double memoryStorage = 0;
    private boolean memoryUsed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        displayScreen = findViewById(R.id.tvDisplay);
        memoryStatus = findViewById(R.id.tvMemoryIndicator);

        // Inicializar display
        showOnDisplay("0");
        updateMemoryDisplay();

        // Asignación directa de botones numéricos
        int[] numberButtons = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btn00};
        String[] numberValues = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "00"};

        for (int i = 0; i < numberButtons.length; i++) {
            final String value = numberValues[i];
            findViewById(numberButtons[i]).setOnClickListener(v -> processDigit(value));
        }

        // Punto decimal
        findViewById(R.id.btnDecimal).setOnClickListener(v -> addDecimalPoint());

        // Botones de operaciones
        findViewById(R.id.btnAdd).setOnClickListener(v -> handleOperation("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> handleOperation("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> handleOperation("*"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> handleOperation("/"));

        // Botón de resultado
        findViewById(R.id.btnEquals).setOnClickListener(v -> performCalculation());

        // Botón de limpiar
        findViewById(R.id.btnClear).setOnClickListener(v -> resetCalculator());

        // Botón de borrar (backspace)
        findViewById(R.id.btnBackspace).setOnClickListener(v -> backspace());

        // Botones de memoria
        findViewById(R.id.btnMC).setOnClickListener(v -> clearMemory());
        findViewById(R.id.btnMR).setOnClickListener(v -> recallMemory());
        findViewById(R.id.btnMPlus).setOnClickListener(v -> addToMemory());
        findViewById(R.id.btnMMinus).setOnClickListener(v -> subtractFromMemory());
        findViewById(R.id.btnMS).setOnClickListener(v -> storeInMemory());
    }

    private void processDigit(String digit) {
        if (resetInput) {
            inputBuffer = "";
            resetInput = false;
        }

        // Prevenir múltiples ceros al inicio
        if (inputBuffer.equals("0") && digit.equals("0")) {
            return;
        }

        if (inputBuffer.equals("0") && !digit.equals("00")) {
            inputBuffer = digit;
        } else {
            inputBuffer += digit;
        }

        refreshDisplay();
    }

    private void addDecimalPoint() {
        if (resetInput) {
            inputBuffer = "0.";
            resetInput = false;
        } else if (!inputBuffer.contains(".")) {
            if (inputBuffer.isEmpty()) {
                inputBuffer = "0.";
            } else {
                inputBuffer += ".";
            }
        }
        refreshDisplay();
    }

    private void backspace() {
        if (!inputBuffer.isEmpty()) {
            inputBuffer = inputBuffer.substring(0, inputBuffer.length() - 1);
            if (inputBuffer.isEmpty()) {
                inputBuffer = "0";
                resetInput = true;
            }
            refreshDisplay();
        } else if (activeOperator.isEmpty() && storedValue != 0) {
            inputBuffer = formatDouble(storedValue);
            storedValue = 0;
            refreshDisplay();
        }
    }

    private void handleOperation(String operation) {
        if (!inputBuffer.isEmpty()) {
            try {
                double currentValue = Double.parseDouble(inputBuffer);
                if (!activeOperator.isEmpty()) {
                    performCalculation();
                } else {
                    storedValue = currentValue;
                }
                activeOperator = operation;
                inputBuffer = "";
                resetInput = true;
                refreshDisplay();
            } catch (NumberFormatException e) {
                showNotification("Error en número");
                resetCalculator();
            }
        } else if (!activeOperator.isEmpty()) {
            // Cambiar operador si no hay entrada actual
            activeOperator = operation;
            refreshDisplay();
        }
    }

    private void performCalculation() {
        if (!inputBuffer.isEmpty() && !activeOperator.isEmpty()) {
            try {
                double secondOperand = Double.parseDouble(inputBuffer);
                double computationResult = 0;
                boolean error = false;

                switch (activeOperator) {
                    case "+":
                        computationResult = storedValue + secondOperand;
                        break;
                    case "-":
                        computationResult = storedValue - secondOperand;
                        break;
                    case "*":
                        computationResult = storedValue * secondOperand;
                        break;
                    case "/":
                        if (secondOperand != 0) {
                            computationResult = storedValue / secondOperand;
                        } else {
                            showOnDisplay("Error: Div/0");
                            error = true;
                        }
                        break;
                }

                if (!error) {
                    String formattedResult = formatDouble(computationResult);
                    showOnDisplay(formattedResult);
                    storedValue = computationResult;
                    inputBuffer = formattedResult;
                    activeOperator = "";
                    resetInput = true;
                } else {
                    resetCalculator();
                }
            } catch (NumberFormatException e) {
                showOnDisplay("Error");
                resetCalculator();
            }
        }
    }

    private void resetCalculator() {
        inputBuffer = "";
        activeOperator = "";
        storedValue = 0;
        resetInput = true;
        showOnDisplay("0");
    }

    private void showOnDisplay(String content) {
        displayScreen.setText(content);
    }

    private void refreshDisplay() {
        StringBuilder displayContent = new StringBuilder();

        if (storedValue != 0 || !activeOperator.isEmpty()) {
            displayContent.append(formatDouble(storedValue));

            if (!activeOperator.isEmpty()) {
                displayContent.append(" ").append(activeOperator).append(" ");
            }
        }

        if (!inputBuffer.isEmpty()) {
            displayContent.append(inputBuffer);
        } else if (displayContent.length() == 0) {
            displayContent.append("0");
        }

        displayScreen.setText(displayContent.toString());
    }

    // Funciones de memoria
    private void clearMemory() {
        memoryStorage = 0;
        memoryUsed = false;
        updateMemoryDisplay();
        showNotification("Memoria vaciada");
    }

    private void recallMemory() {
        if (memoryUsed) {
            inputBuffer = formatDouble(memoryStorage);
            resetInput = false;
            refreshDisplay();
            showNotification(String.format(Locale.getDefault(), "Recuperado: %s", formatDouble(memoryStorage)));
        } else {
            showNotification("Sin datos en memoria");
        }
    }

    private void addToMemory() {
        try {
            double currentValue = getCurrentValue();
            memoryStorage += currentValue;
            memoryUsed = true;
            updateMemoryDisplay();
            showNotification(String.format(Locale.getDefault(), "Sumado %s | Total: %s",
                    formatDouble(currentValue), formatDouble(memoryStorage)));
        } catch (IllegalStateException e) {
            showNotification("Ingrese un valor primero");
        }
    }

    private void subtractFromMemory() {
        try {
            double currentValue = getCurrentValue();
            memoryStorage -= currentValue;
            memoryUsed = true;
            updateMemoryDisplay();
            showNotification(String.format(Locale.getDefault(), "Restado %s | Total: %s",
                    formatDouble(currentValue), formatDouble(memoryStorage)));
        } catch (IllegalStateException e) {
            showNotification("Ingrese un valor primero");
        }
    }

    private void storeInMemory() {
        try {
            double currentValue = getCurrentValue();
            memoryStorage = currentValue;
            memoryUsed = true;
            updateMemoryDisplay();
            showNotification(String.format(Locale.getDefault(), "Almacenado: %s", formatDouble(memoryStorage)));
        } catch (IllegalStateException e) {
            showNotification("Ingrese un valor primero");
        }
    }

    private double getCurrentValue() throws IllegalStateException {
        if (!inputBuffer.isEmpty()) {
            try {
                return Double.parseDouble(inputBuffer);
            } catch (NumberFormatException e) {
                throw new IllegalStateException("Valor no válido");
            }
        } else if (!activeOperator.isEmpty()) {
            return storedValue;
        } else if (storedValue != 0) {
            return storedValue;
        } else {
            throw new IllegalStateException("No hay valor actual");
        }
    }

    private void updateMemoryDisplay() {
        if (memoryStatus != null) {
            if (memoryUsed) {
                memoryStatus.setVisibility(TextView.VISIBLE);
                // Usando concatenación simple en lugar de string resource
                memoryStatus.setText("M: " + formatDouble(memoryStorage));
            } else {
                memoryStatus.setVisibility(TextView.GONE);
            }
        }
    }

    private void showNotification(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private String formatDouble(double value) {
        // Manejar casos especiales
        if (Double.isNaN(value)) {
            return "NaN";
        }
        if (Double.isInfinite(value)) {
            return value > 0 ? "∞" : "-∞";
        }

        // Para valores enteros
        if (value == (long) value) {
            long longValue = (long) value;
            // Manejar números grandes
            if (Math.abs(longValue) > 999999999999L) {
                return String.format(Locale.US, "%.6e", value);
            }
            return String.valueOf(longValue);
        }

        // Para valores decimales
        try {
            BigDecimal bd = new BigDecimal(value);
            bd = bd.setScale(12, RoundingMode.HALF_UP);

            // Convertir a cadena y quitar ceros no significativos
            String result = bd.stripTrailingZeros().toPlainString();

            // Limitar longitud máxima para la pantalla
            if (result.length() > 15) {
                if (result.contains(".")) {
                    // Para decimales, truncar decimales
                    int dotIndex = result.indexOf(".");
                    if (dotIndex < 15) {
                        result = result.substring(0, 15);
                    } else {
                        // Número muy grande con decimales
                        return String.format(Locale.US, "%.6e", value);
                    }
                } else {
                    // Número entero muy grande
                    return String.format(Locale.US, "%.6e", value);
                }
            }

            // Asegurar que no termine con punto
            if (result.endsWith(".")) {
                result = result.substring(0, result.length() - 1);
            }

            return result;
        } catch (Exception e) {
            // Fallback seguro
            return String.valueOf(value);
        }
    }
}