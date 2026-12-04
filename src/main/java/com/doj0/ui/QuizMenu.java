package com.doj0.ui;

import java.util.List;
import java.util.Scanner;

import com.doj0.domain.model.MultipleChoiceQuestion;
import com.doj0.domain.model.Question;
import com.doj0.domain.model.QuizResult;
import com.doj0.domain.model.QuizSession;
import com.doj0.exception.InvalidAnswerException;
import com.doj0.exception.QuestionNotFoundException;
import com.doj0.service.QuizService;

public class QuizMenu {

    private final QuizService quizService;
    private final Scanner scanner;

    public QuizMenu(QuizService quizService, Scanner scanner) {
        this.quizService = quizService;
        this.scanner = scanner;
    }

    public void startQuiz() {
        QuizSession session;

        try {
            session = quizService.startQuiz();
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return;
        }

        List<Question> questions = session.getQuestions();

        for (int i = 0; i < questions.size(); i++) {
            askQuestion(i + 1, questions.get(i));
        }

        QuizResult result = quizService.completeQuiz();
        printResult(result);
    }

    private void askQuestion(int number, Question question) {
        while (true) {
            printQuestion(number, question);

            if (!scanner.hasNextLine()) {
                return;
            }

            String answer = scanner.nextLine().trim();

            try {
                quizService.submitAnswer(question.getId(), answer);
                return;
            } catch (InvalidAnswerException e) {
                System.out.println(e.getMessage());
            } catch (QuestionNotFoundException e) {
                System.out.println(e.getMessage());
                return;
            }
        }
    }

    private void printQuestion(int number, Question question) {
        System.out.println();
        System.out.println(
            "Question " + number + ": " + question.getPrompt()
        );

        switch (question.getType()) {
            case MULTIPLE_CHOICE -> printChoices(
                (MultipleChoiceQuestion) question
            );
            case TRUE_FALSE -> System.out.println("(true/false)");
            case IDENTIFICATION -> System.out.println(
                "(type your answer)"
            );
        }

        System.out.print("Answer: ");
    }

    private void printChoices(MultipleChoiceQuestion question) {
        List<String> choices = question.getChoices();
        char option = 'A';

        for (String choice : choices) {
            System.out.println(option + ") " + choice);
            option++;
        }
    }

    private void printResult(QuizResult result) {
        System.out.println();
        System.out.println("=== Quiz Result ===");
        System.out.println(
            "Total questions: " + result.getTotalQuestions()
        );
        System.out.println(
            "Correct answers: " + result.getCorrectAnswers()
        );
        System.out.println(
            "Incorrect answers: " + result.getIncorrectAnswers()
        );
        System.out.println(
            "Points: " + result.getEarnedPoints() +
            "/" + result.getMaxPoints()
        );
        System.out.println(
            "Percentage: " + result.getPercentage() + "%"
        );
    }
}
