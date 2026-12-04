package com.doj0.domain.model;

import com.doj0.domain.enums.QuestionType;

public class IdentificationQuestion extends Question {

    private String correctAnswer;

    public IdentificationQuestion(
        String id, 
        String prompt,
        int points,
        String correctAnswer
    ) {
        super(id, prompt, points, QuestionType.IDENTIFICATION);
        this.correctAnswer = correctAnswer;
    }

    @Override 
    public boolean isCorrect(String answer) {
        return correctAnswer.equalsIgnoreCase(answer.trim());
    }
}
