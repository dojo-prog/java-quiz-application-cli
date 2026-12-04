package com.doj0.domain.model;

import com.doj0.domain.enums.QuestionType;

public class TrueFalseQuestion extends Question {

    private boolean correctAnswer; 

    public TrueFalseQuestion(
        String id, 
        String promt,
        int points, 
        boolean correctAnswer
    ) {
        super(id, promt, points, QuestionType.TRUE_FALSE);
        this.correctAnswer = correctAnswer;
    }

    @Override 
    public boolean isCorrect(String answer) {
        return Boolean.parseBoolean(answer) == correctAnswer;
    }
}
