package com.doj0.exception;

public class QuestionFormatException extends RuntimeException {

    public QuestionFormatException() {
        super("Invalid question format");
    }

    public QuestionFormatException(String message) {
        super(message);
    }
}
