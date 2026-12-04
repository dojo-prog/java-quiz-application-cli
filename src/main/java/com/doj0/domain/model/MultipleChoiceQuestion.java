package com.doj0.domain.model;

import com.doj0.domain.enums.QuestionType;

import lombok.Getter;

@Getter 
public class MultipleChoiceQuestion extends Question {

    private  String correctOption;

    public MultipleChoiceQuestion(
        String id, 
        String prompt, 
        int points, 
        String correctOption
    ) {
        super(id, prompt, points, QuestionType.MULTIPLE_CHOICE);
        this.correctOption = correctOption;
    }

    @Override 
    public boolean isCorrect(String answer) {
        return correctOption.equalsIgnoreCase(answer);
    }
}
