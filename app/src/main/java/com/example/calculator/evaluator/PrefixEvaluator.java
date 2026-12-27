package com.example.calculator.evaluator;

import java.util.Stack;

public class PrefixEvaluator implements ExpressionEvaluator{
    @Override
    public double evaluate(String expression) {
        String[] tokens = expression.trim().split("\\s+");
        double temp;

        Stack<Double> stackNumber = new Stack<>();
        for (int i = tokens.length - 1 ;  i >=0 ; i--){
            if (Operator.isOperator(tokens[i])){
                double left = stackNumber.pop();
                double right = stackNumber.pop();
                temp = Operator.apply(tokens[i], left, right);
                stackNumber.push(temp);
            }else {
                stackNumber.push(Double.valueOf(tokens[i]));
            }
        }
        return stackNumber.pop();
    }
}
