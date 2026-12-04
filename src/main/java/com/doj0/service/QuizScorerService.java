package com.doj0.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import com.doj0.domain.model.Question;
import com.doj0.domain.model.QuizResult;
import com.doj0.domain.model.QuizSession;

public class QuizScorerService {

    public QuizResult calculateResult(QuizSession session) {

        int totalQuestions = session.getQuestions().size();

        int correctAnswers = 0;
        int incorrectAnswers = 0; 

        int maxPoints = 0;
        int earnedPoints = 0; 

        Map<String, String> answers = session.getAnswers();

        for (Question question : session.getQuestions()) {

            maxPoints += question.getPoints();

            String submittedAnswer = answers.get(question.getId());

            if (submittedAnswer != null &&
                question.isCorrect(submittedAnswer)
            ) {
                correctAnswers++; 
                earnedPoints += question.getPoints();
            }
            else {
                incorrectAnswers++;
            }
        }

        BigDecimal percentage = calculatePercentage(
            earnedPoints, 
            maxPoints
        );

        return new QuizResult(
            session.getSessionId(), 
            totalQuestions, 
            correctAnswers, 
            incorrectAnswers, 
            maxPoints, 
            earnedPoints, 
            percentage, 
            session.getCompletedAt()
        );
    }

    // Helper

    private BigDecimal calculatePercentage(
        int earnedPoints, 
        int maxPoints
    ) {
        if (maxPoints == 0) {
            return BigDecimal.ZERO;
        }

        return BigDecimal.valueOf(earnedPoints)
            .multiply(BigDecimal.valueOf(100))
            .divide(
                BigDecimal.valueOf(maxPoints),
                2,
                RoundingMode.HALF_UP
            );
    }
}
