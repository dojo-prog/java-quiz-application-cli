package com.doj0.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.doj0.domain.enums.QuizSessionStatus;
import com.doj0.domain.model.IdentificationQuestion;
import com.doj0.domain.model.MultipleChoiceQuestion;
import com.doj0.domain.model.Question;
import com.doj0.domain.model.QuizResult;
import com.doj0.domain.model.QuizSession;
import com.doj0.domain.model.TrueFalseQuestion;
import com.doj0.exception.InvalidAnswerException;
import com.doj0.exception.QuestionNotFoundException;
import com.doj0.repository.QuestionRepository;
import com.doj0.validation.AnswerValidator;

public class QuizServiceTest {

    private FakeQuestionRepository questionRepository;
    private StubQuizScorerService quizScorerService;
    private StubQuizResultService quizResultService;
    private QuizService quizService;

    @BeforeEach
    void setup() {
        questionRepository = new FakeQuestionRepository();
        quizScorerService = new StubQuizScorerService();
        quizResultService = new StubQuizResultService();
        quizService = new QuizService(
            questionRepository,
            new AnswerValidator(),
            quizScorerService,
            quizResultService
        );
    }

    // startQuiz

    @Test
    public void startQuiz_shouldCreateInProgressSessionUsingRepositoryQuestions() {
        Question multipleChoice = multipleChoiceQuestion("Q1");
        Question trueFalse = trueFalseQuestion("Q2");
        Question identification = identificationQuestion("Q3");
        List<Question> questions = List.of(
            multipleChoice,
            trueFalse,
            identification
        );
        questionRepository.setQuestions(questions);

        QuizSession session = quizService.startQuiz();

        assertNotNull(session);
        assertEquals(QuizSessionStatus.IN_PROGRESS, session.getStatus());
        assertEquals(questions, session.getQuestions());
        assertNotNull(session.getStartedAt());
        assertNotNull(session.getAnswers());
        assertTrue(session.getAnswers().isEmpty());
        assertTrue(session.getSessionId().startsWith("S-"));
        assertSame(session, quizService.getCurrentSession());
    }

    @Test
    public void startQuiz_shouldThrowWhenNoQuestionsAvailable() {
        questionRepository.setQuestions(List.of());

        assertThrows(
            IllegalArgumentException.class,
            () -> quizService.startQuiz()
        );
    }

    @Test
    public void startQuiz_shouldThrowWhenSessionAlreadyInProgress() {
        questionRepository.setQuestions(
            List.of(multipleChoiceQuestion("Q1"))
        );
        quizService.startQuiz();

        assertThrows(
            IllegalArgumentException.class,
            () -> quizService.startQuiz()
        );
    }

    // submitAnswer

    @Test
    public void submitAnswer_shouldRecordValidAnswer() {
        questionRepository.setQuestions(
            List.of(multipleChoiceQuestion("Q1"))
        );
        quizService.startQuiz();

        quizService.submitAnswer("Q1", "a");

        assertEquals(
            "a",
            quizService.getCurrentSession().getAnswers().get("Q1")
        );
    }

    @Test
    public void submitAnswer_shouldThrowWhenNoActiveSession() {
        assertThrows(
            IllegalArgumentException.class,
            () -> quizService.submitAnswer("Q1", "a")
        );
    }

    @Test
    public void submitAnswer_shouldThrowQuestionNotFoundForUnknownQuestionId() {
        questionRepository.setQuestions(
            List.of(multipleChoiceQuestion("Q1"))
        );
        quizService.startQuiz();

        assertThrows(
            QuestionNotFoundException.class,
            () -> quizService.submitAnswer("UNKNOWN", "a")
        );
    }

    @Test
    public void submitAnswer_shouldThrowWhenQuestionAlreadyAnswered() {
        questionRepository.setQuestions(
            List.of(multipleChoiceQuestion("Q1"))
        );
        quizService.startQuiz();
        quizService.submitAnswer("Q1", "a");

        assertThrows(
            IllegalArgumentException.class,
            () -> quizService.submitAnswer("Q1", "b")
        );
    }

    @Test
    public void submitAnswer_shouldPropagateInvalidAnswerException() {
        questionRepository.setQuestions(
            List.of(multipleChoiceQuestion("Q1"))
        );
        quizService.startQuiz();

        assertThrows(
            InvalidAnswerException.class,
            () -> quizService.submitAnswer("Q1", "z")
        );
        assertTrue(quizService.getCurrentSession().getAnswers().isEmpty());
    }

    // completeQuiz

    @Test
    public void completeQuiz_shouldCompleteSessionAndReturnScorerResult() {
        questionRepository.setQuestions(
            List.of(multipleChoiceQuestion("Q1"))
        );
        QuizSession session = quizService.startQuiz();
        QuizResult expected = result();
        quizScorerService.setResultToReturn(expected);

        QuizResult result = quizService.completeQuiz();

        assertSame(expected, result);
        assertEquals(QuizSessionStatus.COMPLETED, session.getStatus());
        assertNotNull(session.getCompletedAt());
        assertSame(session, quizScorerService.getReceivedSession());
        assertSame(expected, quizResultService.getSavedResult());
    }

    @Test
    public void completeQuiz_shouldThrowWhenNoActiveSession() {
        assertThrows(
            IllegalArgumentException.class,
            () -> quizService.completeQuiz()
        );
    }

    @Test
    public void completeQuiz_shouldThrowWhenAlreadyCompleted() {
        questionRepository.setQuestions(
            List.of(multipleChoiceQuestion("Q1"))
        );
        quizService.startQuiz();
        quizScorerService.setResultToReturn(result());
        quizService.completeQuiz();

        assertThrows(
            IllegalArgumentException.class,
            () -> quizService.completeQuiz()
        );
    }

    // getCurrentSession

    @Test
    public void getCurrentSession_shouldReturnNullBeforeStartAndSessionAfterStart() {
        assertNull(quizService.getCurrentSession());

        questionRepository.setQuestions(
            List.of(multipleChoiceQuestion("Q1"))
        );
        QuizSession session = quizService.startQuiz();

        assertSame(session, quizService.getCurrentSession());
    }

    // Helpers

    private MultipleChoiceQuestion multipleChoiceQuestion(String id) {
        return new MultipleChoiceQuestion(
            id,
            "Prompt " + id,
            5,
            List.of("A", "B", "C", "D"),
            "A"
        );
    }

    private TrueFalseQuestion trueFalseQuestion(String id) {
        return new TrueFalseQuestion(
            id,
            "Prompt " + id,
            2,
            true
        );
    }

    private IdentificationQuestion identificationQuestion(String id) {
        return new IdentificationQuestion(
            id,
            "Prompt " + id,
            3,
            "answer"
        );
    }

    private QuizResult result() {
        return new QuizResult(
            "S-result",
            1,
            1,
            0,
            5,
            5,
            new BigDecimal("100.00"),
            LocalDateTime.now()
        );
    }

    private static class FakeQuestionRepository implements QuestionRepository {

        private List<Question> questions = new ArrayList<>();

        void setQuestions(List<Question> questions) {
            this.questions = questions;
        }

        @Override
        public List<Question> loadQuestions() {
            return questions;
        }
    }

    private static class StubQuizScorerService extends QuizScorerService {

        private QuizSession receivedSession;
        private QuizResult resultToReturn;

        void setResultToReturn(QuizResult resultToReturn) {
            this.resultToReturn = resultToReturn;
        }

        QuizSession getReceivedSession() {
            return receivedSession;
        }

        @Override
        public QuizResult calculateResult(QuizSession session) {
            this.receivedSession = session;
            return resultToReturn;
        }
    }

    private static class StubQuizResultService extends QuizResultService {

        private QuizResult savedResult;

        StubQuizResultService() {
            super(result -> { });
        }

        QuizResult getSavedResult() {
            return savedResult;
        }

        @Override
        public void saveResult(QuizResult result) {
            this.savedResult = result;
        }
    }
}
