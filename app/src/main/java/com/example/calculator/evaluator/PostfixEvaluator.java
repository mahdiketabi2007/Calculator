package com.example.calculator.evaluator;

import java.util.Stack;

public class PostfixEvaluator implements ExpressionEvaluator {

    @Override
    public double evaluate(String expression) {
        String[] tokens = expression.trim().split("\\s+");
        double temp;

        Stack<Double> stackNumber = new Stack<>();
        for (String token : tokens){
            if (Operator.isOperator(token)){
                double right = stackNumber.pop();
                double left = stackNumber.pop();
                temp = Operator.apply(token, left, right );
                stackNumber.push(temp);
            }else {
                stackNumber.push(Double.valueOf(token));
            }

        }
        return stackNumber.pop();
    }
}