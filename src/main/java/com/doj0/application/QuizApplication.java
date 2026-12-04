package com.doj0.application;

import java.util.Scanner;

import com.doj0.repository.FileQuestionRepository;
import com.doj0.repository.QuestionRepository;
import com.doj0.service.QuizResultService;
import com.doj0.service.QuizScorerService;
import com.doj0.service.QuizService;
import com.doj0.ui.MainMenu;
import com.doj0.ui.QuizMenu;
import com.doj0.validation.AnswerValidator;
import com.doj0.writer.FileQuizResultWriter;

public class QuizApplication {

    public static void start() {
        QuestionRepository questionRepository = new FileQuestionRepository();
        AnswerValidator answerValidator = new AnswerValidator();
        QuizScorerService quizScorerService = new QuizScorerService();
        QuizResultService quizResultService =
            new QuizResultService(new FileQuizResultWriter());

        QuizService quizService = new QuizService(
            questionRepository,
            answerValidator,
            quizScorerService,
            quizResultService
        );

        Scanner scanner = new Scanner(System.in);
        QuizMenu quizMenu = new QuizMenu(quizService, scanner);
        MainMenu mainMenu = new MainMenu(scanner, quizMenu);

        mainMenu.start();
    }
}
