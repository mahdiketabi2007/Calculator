package com.example.calculator.evaluator;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("1) Infix  2) Prefix  3) Postfix");
        String choice = scanner.nextLine().trim();

        ExpressionEvaluator evaluator;
        if (choice.equals("1"))
            evaluator = new InfixEvaluator();
        else if (choice.equals("2"))
            evaluator = new PrefixEvaluator();
        else if (choice.equals("3"))
            evaluator = new PostfixEvaluator();
        else {
            System.out.println("Invalid choice");
            return;
        }

        System.out.println("Expression:");
        String expression = scanner.nextLine();
        try {
            System.out.println(evaluator.evaluate(expression));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}