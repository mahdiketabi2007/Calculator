package com.example.calculator.evaluator;

import com.example.calculator.evaluator.ExpressionEvaluator;

import java.util.Stack;

public class InfixEvaluator implements ExpressionEvaluator {

    @Override
    public double evaluate(String expression) {
        Stack<Double> stackNumber = new Stack<>();
        Stack<String> stackOperator = new Stack<>();
        StringBuilder number = new StringBuilder();

        boolean isOperatorLastPushStack = true;
        boolean isCurrentPower = false;

        for (int i = 0; i < expression.length(); i++) {
            char current = expression.charAt(i);
            isCurrentPower = false;

            if (Character.isDigit(current) || current == '.') {
                number.append(current);
                isOperatorLastPushStack = false;
            }
            else if (Operator.isOperator(String.valueOf(current))) {
                if (isOperatorLastPushStack && (String.valueOf(current).equals("+") || String.valueOf(current).equals("-"))){
                    number.setLength(0);
                    number.append(current);
                    continue;
                }
                isOperatorLastPushStack = true;
                if (number.length() > 0){
                    stackNumber.push(Double.parseDouble(String.valueOf(number)));
                }
                number.setLength(0);
                if((String.valueOf(current)).equals("^"))
                    isCurrentPower = true;
                if (!stackOperator.empty() ) {
                    while (!stackOperator.empty() &&
                            ((Operator.precedence(stackOperator.peek()) >= Operator.precedence(String.valueOf(current)) && !isCurrentPower)
                                    || (Operator.precedence(stackOperator.peek()) > Operator.precedence(String.valueOf(current)) && isCurrentPower)) ) {

                        checkPriorityOperationAndCalculate(stackNumber, stackOperator);
                    }
                    stackOperator.push(String.valueOf(current));
                }else
                    stackOperator.push(String.valueOf(current));
            } else if (current == '(') {

                if (number.toString().equals("-")){
                    stackNumber.push(-1d);
                    stackOperator.push("*");
                    number.setLength(0);
                } else if (number.length() > 0 && Character.isDigit(number.charAt(number.length() - 1))) { //ex: we have 2(2+1)
                    stackNumber.push(Double.parseDouble(String.valueOf(number)));
                    number.setLength(0);
                    while(!stackOperator.empty() &&
                            Operator.precedence(stackOperator.peek()) >= Operator.precedence("*")){ //ex: we have 2^2(3)= 12 != 64
                        checkPriorityOperationAndCalculate(stackNumber, stackOperator);
                    }
                    stackOperator.push("*");
                }else if (i > 0 && expression.charAt(i - 1) == ')') {
                    // (2)(3)
                    // push '*' between ')' , '('
                    stackOperator.push("*");
                }
                stackOperator.push(String.valueOf(current));
                isOperatorLastPushStack = true;

            }else if (current == ')') {
                if (number.length() > 0){
                    stackNumber.push(Double.parseDouble(String.valueOf(number)));
                }
                number.setLength(0);
                while (!stackOperator.empty() && !stackOperator.peek().equals("(")){
                    checkPriorityOperationAndCalculate(stackNumber, stackOperator);
                }
                if (stackOperator.empty()) {
                    throw new IllegalArgumentException("Missing (");
                }
                stackOperator.pop();
            }
        }
        if (stackOperator.contains("(")) {
            throw new IllegalArgumentException("Missing )");
        }
        if (number.length() > 0)
            stackNumber.push(Double.parseDouble(String.valueOf(number)));
        while(!stackOperator.empty()){
            checkPriorityOperationAndCalculate(stackNumber, stackOperator);
        }
        return stackNumber.pop();
    }

    private void checkPriorityOperationAndCalculate(Stack<Double> stackNumber, Stack<String> stackOperator) {
        double temp = 0;
        if (stackNumber.size() < 2) {
            throw new IllegalArgumentException("Not enough operands");
        }
        double right = stackNumber.pop();
        double left = stackNumber.pop();
        temp = Operator.apply(stackOperator.pop(), left, right);
        stackNumber.push(temp);
    }
}