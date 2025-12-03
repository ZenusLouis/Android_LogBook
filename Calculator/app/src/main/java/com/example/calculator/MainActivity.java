package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText display;
    private Double memory = null;   // MC/MR/M+/M-/MS/Mv

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        display = findViewById(R.id.display);
    }

    public void onKeyPress(View v) {
        if (!(v instanceof Button)) return;
        String t = ((Button) v).getText().toString();
        if (t == null) return;

        switch (t) {
            case "MC":
                memory = null;
                toast("Memory cleared");
                break;

            case "MR": {
                Double m = memory;
                if (m == null) {
                    toast("Memory empty");
                } else {
                    replaceCurrentNumber(formatResult(m));
                }
                break;
            }

            case "M+": {
                double m = (memory != null) ? memory : 0.0;
                Double curr = currentNumber();
                double val = (curr != null) ? curr : 0.0;
                memory = m + val;
                toast("Stored: " + formatResult(memory));
                break;
            }

            case "M-": {
                double m = (memory != null) ? memory : 0.0;
                Double curr = currentNumber();
                double val = (curr != null) ? curr : 0.0;
                memory = m - val;
                toast("Stored: " + formatResult(memory));
                break;
            }

            case "MS": {
                Double curr = currentNumber();
                memory = (curr != null) ? curr : totalValueOrZero();
                toast("Stored: " + formatResult(memory));
                break;
            }

            case "Mv":
                toast("Memory: " + (memory != null ? formatResult(memory) : "empty"));
                break;

            case "C":
                setTextSafe("0");
                break;

            case "CE": { // clear current entry (last number only)
                int[] range = currentNumberRange();
                int s = range[0];
                String txt = display.getText().toString();
                if (s < 0 || s > txt.length()) {
                    setTextSafe("0");
                    break;
                }
                String newText = txt.substring(0, s);
                if (newText.isEmpty()) newText = "0";
                setTextSafe(newText);
                break;
            }

            case "⌫": {
                String txt = display.getText().toString();
                if (txt.length() <= 1) {
                    setTextSafe("0");
                } else {
                    setTextSafe(txt.substring(0, txt.length() - 1));
                }
                break;
            }

            case "=": {
                String expr = display.getText().toString().trim();
                while (!expr.isEmpty()) {
                    char last = expr.charAt(expr.length() - 1);
                    if (last == '+' || last == '-' || last == '×' || last == '÷') {
                        expr = expr.substring(0, expr.length() - 1);
                    } else {
                        break;
                    }
                }
                try {
                    double result = eval(expr);
                    setTextSafe(formatResult(result));
                } catch (Exception e) {
                    toast("Invalid Expression");
                }
                break;
            }

            case "%":
                applyToCurrentNumber(new DoubleUnaryOp() {
                    @Override
                    public double apply(double x) {
                        return x / 100.0;
                    }
                });
                break;

            case "1/x":
                applyToCurrentNumber(new DoubleUnaryOp() {
                    @Override
                    public double apply(double x) throws Exception {
                        if (x == 0.0) {
                            throw new ArithmeticException("Div by zero");
                        }
                        return 1.0 / x;
                    }
                });
                break;

            case "x²":
                applyToCurrentNumber(new DoubleUnaryOp() {
                    @Override
                    public double apply(double x) {
                        return x * x;
                    }
                });
                break;

            case "²√x":
                applyToCurrentNumber(new DoubleUnaryOp() {
                    @Override
                    public double apply(double x) throws Exception {
                        if (x < 0.0) {
                            throw new ArithmeticException("Sqrt of negative");
                        }
                        return Math.sqrt(x);
                    }
                });
                break;

            case "±":
                toggleSign();
                break;

            case ".":
                addDot();
                break;

            case "÷":
            case "×":
            case "+":
            case "-":
                appendOperator(t);
                break;

            default:
                // digits 0–9
                if (t.length() == 1 && Character.isDigit(t.charAt(0))) {
                    String curr = display.getText().toString();
                    // nếu đang là "0" → thay bằng số mới, tránh "09×5"
                    if ("0".equals(curr)) {
                        setTextSafe(t);
                    } else {
                        setTextSafe(curr + t);
                    }
                } else {
                    setTextSafe(display.getText().toString() + t);
                }
                break;
        }
    }

    /* ---------- Helpers ---------- */

    private void setTextSafe(String s) {
        display.setText(s);
        display.setSelection(display.getText().length());
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private boolean isBinaryOperator(char ch) {
        return ch == '+' || ch == '-' || ch == '×' || ch == '÷';
    }

    private void appendOperator(String op) {
        String curr = display.getText().toString();
        if (curr.isEmpty()) {
            // allow leading minus to start a negative number
            if ("-".equals(op)) {
                setTextSafe("-");
            }
            return;
        }
        char last = curr.charAt(curr.length() - 1);
        if (isBinaryOperator(last)) {
            curr = curr.substring(0, curr.length() - 1);
        }
        setTextSafe(curr + op);
    }

    private void addDot() {
        int[] range = currentNumberRange();
        int s = range[0];
        int e = range[1];
        String curr = display.getText().toString();
        if (s < 0 || e > curr.length() || s > e) return;

        String segment = curr.substring(s, e);
        if (segment.contains(".")) return;
        setTextSafe(curr + ".");
    }

    private void toggleSign() {
        int[] range = currentNumberRange();
        int s = range[0];
        int e = range[1];
        String curr = display.getText().toString();
        if (s >= e) return;

        String seg = curr.substring(s, e);
        String newSeg;
        if (seg.startsWith("-")) {
            newSeg = seg.substring(1);
        } else {
            newSeg = "-" + seg;
        }
        String newText = curr.substring(0, s) + newSeg + curr.substring(e);
        setTextSafe(newText);
    }

    private void applyToCurrentNumber(DoubleUnaryOp f) {
        Double x = currentNumber();
        if (x == null) return;
        try {
            double res = f.apply(x);
            replaceCurrentNumber(formatResult(res));
        } catch (Exception e) {
            toast("Error: " + e.getMessage());
        }
    }

    private void replaceCurrentNumber(String repl) {
        int[] range = currentNumberRange();
        int s = range[0];
        int e = range[1];
        String curr = display.getText().toString();
        if (s < 0 || e > curr.length() || s > e) return;

        String newText = curr.substring(0, s) + repl + curr.substring(e);
        setTextSafe(newText);
    }

    private Double currentNumber() {
        int[] range = currentNumberRange();
        int s = range[0];
        int e = range[1];
        if (s >= e) return null;
        String txt = display.getText().toString();
        if (e > txt.length()) return null;

        String seg = txt.substring(s, e);
        try {
            return Double.parseDouble(seg);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private int[] currentNumberRange() {
        String txt = display.getText().toString();
        if (txt.isEmpty()) return new int[]{0, 0};

        int end = txt.length();
        int i = end - 1;

        while (i >= 0) {
            char c = txt.charAt(i);
            if (c == '+' || c == '×' || c == '÷') break;
            if (c == '-') {
                boolean unary = (i == 0) || isBinaryOperator(txt.charAt(i - 1));
                if (!unary) break;
            }
            i--;
        }
        int start = i + 1;
        return new int[]{start, end};
    }

    private double totalValueOrZero() {
        if (display.getText() == null ||
                display.getText().toString().trim().isEmpty()) {
            return 0.0;
        }
        try {
            return eval(display.getText().toString());
        } catch (Exception e) {
            return 0.0;
        }
    }

    private String formatResult(double x) {
        long asLong = (long) x;
        if (x == (double) asLong) {
            return Long.toString(asLong);
        } else {
            return Double.toString(x);
        }
    }

    private double eval(String exprRaw) {
        if (exprRaw == null || exprRaw.trim().isEmpty()) return 0.0;

        String s = exprRaw.replace("×", "*")
                .replace("÷", "/")
                .replaceAll("\\s+", "");

        if (s.isEmpty()) return 0.0;

        // normalize leading unary minus
        if (s.charAt(0) == '-') {
            s = "0" + s;
        }

        // tokenize
        List<String> tokens = new ArrayList<>();
        StringBuilder number = new StringBuilder();

        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (Character.isDigit(ch) || ch == '.') {
                number.append(ch);
            } else if (ch == '+' || ch == '-' || ch == '*' || ch == '/') {
                if (number.length() > 0) {
                    tokens.add(number.toString());
                    number.setLength(0);
                }
                tokens.add(String.valueOf(ch));
            } else {
                throw new IllegalArgumentException("Bad char");
            }
        }
        if (number.length() > 0) {
            tokens.add(number.toString());
        }

        if (tokens.isEmpty()) return 0.0;

        List<String> md = new ArrayList<>();
        int i = 0;
        while (i < tokens.size()) {
            String t = tokens.get(i);
            if (t.equals("*") || t.equals("/")) {
                double left = Double.parseDouble(md.remove(md.size() - 1));
                double right = Double.parseDouble(tokens.get(i + 1));
                double res;
                if (t.equals("*")) {
                    res = left * right;
                } else {
                    if (right == 0.0) {
                        throw new ArithmeticException("Div by zero");
                    }
                    res = left / right;
                }
                md.add(Double.toString(res));
                i += 2;
            } else {
                md.add(t);
                i += 1;
            }
        }

        double result = Double.parseDouble(md.get(0));
        i = 1;
        while (i < md.size()) {
            String op = md.get(i);
            double num = Double.parseDouble(md.get(i + 1));
            if (op.equals("+")) {
                result += num;
            } else if (op.equals("-")) {
                result -= num;
            } else {
                throw new IllegalStateException("Unexpected token");
            }
            i += 2;
        }
        return result;
    }

    private interface DoubleUnaryOp {
        double apply(double x) throws Exception;
    }
}
