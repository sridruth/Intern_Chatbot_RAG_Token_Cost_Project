package com.example.policybot;

public class BudgetExceededException extends RuntimeException {
    public BudgetExceededException(String message) { super(message); }
}
