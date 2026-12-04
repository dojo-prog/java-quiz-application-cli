package com.doj0.validation;

import com.doj0.domain.model.Question;
import com.doj0.exception.InvalidAnswerException;

public class AnswerValidator {

    public void validateAnswer(Question question, String answer) {
        switch (question.getType()) {
            case MULTIPLE_CHOICE -> validateMultipleChoiceAnswer(answer);
            case TRUE_FALSE -> validateTrueFalseAnswer(answer);
            case IDENTIFICATION -> validateIdentificationAnswer(answer);
        }
    }

    public void validateMultipleChoiceAnswer(String answer) {
        if (!answer.equalsIgnoreCase("a") &&
            !answer.equalsIgnoreCase("b") &&
            !answer.equalsIgnoreCase("c") &&
            !answer.equalsIgnoreCase("d") 
        ) {
            throw new InvalidAnswerException(
                "Answer should be between A-D"
            );
        }
    }

    public void validateTrueFalseAnswer(String answer) {
        if (answer == null ||
            (!answer.equalsIgnoreCase("true") &&
            !answer.equalsIgnoreCase("false"))
        ) {
            throw new InvalidAnswerException(
                "Answer should either be true or false"
            );
        }
    }

    public void validateIdentificationAnswer(String answer) {
        if (answer == null || 
            answer.isBlank()
        ) {
            throw new InvalidAnswerException(
                "Answer should not be blank"
            );
        }
    }

}
