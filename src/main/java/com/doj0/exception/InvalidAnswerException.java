package com.doj0.exception;

public class InvalidAnswerException extends RuntimeException {

    public InvalidAnswerException() {
        super("Invalid answer");
    }

    public InvalidAnswerException(String message) {
        super(message);
    }
}
