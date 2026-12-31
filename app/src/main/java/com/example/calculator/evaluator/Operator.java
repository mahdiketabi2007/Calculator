package com.example.calculator.evaluator;

public class Operator {
    public static boolean isOperator(String s) {

        if (s != null && (s.equals("*") || s.equals("/") || s.equals("-") || s.equals("+") || s.equals("^")))
            return true;
        return false;
    }

    public static int precedence(String operator) {
        if(operator == null)
            return -1;
        else if (operator.equals("+") || operator.equals("-"))
            return 1;
        else if (operator.equals("*") || operator.equals("/"))
            return 2;
        else if (operator.equals("^"))
            return 3;

        return -1;
    }

    public static double apply(String operator, double left, double right) {
        double temp =0;
        if (operator == null)
            throw new IllegalArgumentException("Operator cannot be null");
        else if (operator.equals("/")) {
            if (right == 0)
                throw new ArithmeticException("Division by zero");
            temp = left / right;
        } else if (operator.equals("*")) {
            temp = left * right;
        }else if (operator.equals("+")) {
            temp = left + right;
        }else if (operator.equals("-")) {
            temp = left - right;
        } else if (operator.equals("^")) {
            temp = Math.pow(left, right);
        } else {
            throw new IllegalArgumentException("Unknown operator");
        }
        return temp;
    }
}
