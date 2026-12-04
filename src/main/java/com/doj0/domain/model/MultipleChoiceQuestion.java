package com.doj0.domain.model;

import java.util.List;

import com.doj0.domain.enums.QuestionType;

import lombok.Getter;

@Getter 
public class MultipleChoiceQuestion extends Question {

    List<String> choices;
    private  String correctOption;

    public MultipleChoiceQuestion(
        String id, 
        String prompt, 
        int points,
        List<String> choices, 
        String correctOption
    ) {
        super(id, prompt, points, QuestionType.MULTIPLE_CHOICE);
        this.choices = choices;
        this.correctOption = correctOption;
    }

    @Override 
    public boolean isCorrect(String answer) {
        return correctOption.equalsIgnoreCase(answer);
    }
}
