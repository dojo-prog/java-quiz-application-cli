package com.doj0.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import com.doj0.domain.enums.QuizSessionStatus;
import com.doj0.domain.model.Question;
import com.doj0.domain.model.QuizResult;
import com.doj0.domain.model.QuizSession;
import com.doj0.exception.QuestionNotFoundException;
import com.doj0.repository.QuestionRepository;
import com.doj0.validation.AnswerValidator;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor 
public class QuizService {

    private final QuestionRepository questionRepository;
    private final AnswerValidator answerValidator;
    private final QuizScorerService quizScorerService;
    private final QuizResultService quizResultService;

    private QuizSession currentSession;

    public QuizSession startQuiz() {

        if (currentSession != null &&
            currentSession.getStatus() == QuizSessionStatus.IN_PROGRESS
        ) {
            throw new IllegalArgumentException(
                "A quiz session is already in progress"
            );
        }

        List<Question> questions = questionRepository.loadQuestions();

        if (questions.size() == 0) {
            throw new IllegalArgumentException(
                "No questions are available"
            );
        }

        currentSession = new QuizSession(
            generateSessionId(), 
            questions,
            new HashMap<>(), 
            LocalDateTime.now(), 
            null, 
            QuizSessionStatus.IN_PROGRESS
        );

        return currentSession;
    }

    public void submitAnswer(String questionId, String answer) {
        
        if (currentSession == null || 
            currentSession.getStatus() == QuizSessionStatus.COMPLETED
        ) {
            throw new IllegalArgumentException(
                "There is no active quiz session"
            );
        }

        Question question = currentSession.getQuestions()
            .stream()
            .filter(q -> q.getId().equals(questionId))
            .findFirst()
            .orElseThrow(() -> 
                new QuestionNotFoundException()    
            );

        if (currentSession.getAnswers().containsKey(questionId)) {
            throw new IllegalArgumentException(
                "This question has already been answered"
            );
        }

        answerValidator.validateAnswer(question, answer);

        currentSession.addAnswer(questionId, answer);
    }

    public QuizResult completeQuiz() {
        
        if (currentSession == null || 
            currentSession.getStatus() == QuizSessionStatus.COMPLETED
        ) {
            throw new IllegalArgumentException(
                "There is no active quiz session"
            );
        }

        currentSession.complete();

        QuizResult result = quizScorerService.calculateResult(
            currentSession
        );

        quizResultService.saveResult(result);

        return result;
    }

    public QuizSession getCurrentSession() {
        return currentSession;
    }

    // Helper

    public String generateSessionId() {
        return "S-" + UUID.randomUUID();
    }
}
