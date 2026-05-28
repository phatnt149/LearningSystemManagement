/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.ntp.pojo.Answers;
import com.ntp.pojo.Courses;
import com.ntp.pojo.Questions;
import com.ntp.pojo.Quizzes;
import com.ntp.pojo.Results;
import com.ntp.pojo.Subjects;
import com.ntp.pojo.UserAnswers;
import com.ntp.pojo.Users;
import com.ntp.repository.CourseRepository;
import com.ntp.repository.QuestionRepository;
import com.ntp.repository.QuizRepository;
import com.ntp.repository.ResultRepository;
import com.ntp.repository.SubjectRepository;
import com.ntp.repository.UserAnswerRepository;
import com.ntp.service.QuizService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class QuizServiceImpl implements QuizService {

    @Autowired
    private QuizRepository quizRepo;
    @Autowired
    private QuestionRepository questionRepo;
    @Autowired
    private SubjectRepository subjectRepo;
    @Autowired
    private CourseRepository courseRepo;
    @Autowired
    private ResultRepository resultRepo;

    @Autowired
    private UserAnswerRepository userAnswerRepo;

    @Override
    public List<Quizzes> getAll() {
        return quizRepo.getAll();
    }

    @Override
    public Quizzes getById(int id) {
        return quizRepo.getById(id);
    }

    @Override
    public void addOrUpdate(Quizzes quiz) {
        if (quiz.getStartTime() != null
                && quiz.getDuration() != null) {

            long end
                    = quiz.getStartTime().getTime()
                    + (quiz.getDuration() * 60L * 1000L);

            quiz.setEndTime(new java.util.Date(end));
        }

        quizRepo.addOrUpdate(quiz);
    }

    @Override
    public void delete(int id) {
        quizRepo.delete(id);
    }

    @Override
    public List<Subjects> getSubjects() {
        return subjectRepo.getAll();
    }

    @Override
    public List<Courses> getCourses() {
        return courseRepo.getAll();
    }

    @Override
    public void importQuestions(MultipartFile file, int quizId) {
        try {
            Workbook wb = new XSSFWorkbook(file.getInputStream());
            Sheet sheet = wb.getSheetAt(0);

            Quizzes quiz = quizRepo.getById(quizId);
            if (quiz == null) {
                throw new RuntimeException("Quiz not found!");
            }

            for (Row row : sheet) {
                if (row.getRowNum() == 0) {
                    continue;
                }
                if (row.getCell(0) == null) {
                    continue;
                }

                Questions q = new Questions();
                q.setContent(row.getCell(0).toString());
                q.setQuizId(quiz);
                q.setScore(1.0f);
                q.setOrderIndex(row.getRowNum());

                int correctIndex = (int) row.getCell(5).getNumericCellValue();

                List<Answers> answers = new ArrayList<>();

                for (int i = 1; i <= 4; i++) {
                    if (row.getCell(i) == null) {
                        continue;
                    }

                    Answers a = new Answers();
                    a.setContent(row.getCell(i).toString());
                    a.setOrderIndex(i - 1);
                    a.setIsCorrect((i - 1) == correctIndex);
                    a.setQuestionId(q);

                    answers.add(a);
                }

                q.setAnswersSet(answers);

                questionRepo.add(q);
            }

            wb.close();

        } catch (Exception e) {
            throw new RuntimeException("Import failed: " + e.getMessage());
        }
    }

    @Override
    public void addManualQuestion(int quizId, String content, String a, String b, String c, String d, int correct) {
        Quizzes quiz = quizRepo.getById(quizId);

        Questions q = new Questions();
        q.setContent(content);
        q.setQuizId(quiz);
        q.setScore(1.0f);

        List<Answers> answers = new ArrayList<>();

        String[] arr = {a, b, c, d};

        for (int i = 0; i < arr.length; i++) {
            Answers ans = new Answers();
            ans.setContent(arr[i]);
            ans.setOrderIndex(i);
            ans.setIsCorrect(i == correct);
            ans.setQuestionId(q);

            answers.add(ans);
        }

        q.setAnswersSet(answers);

        questionRepo.add(q);
    }

    @Override
    public void addMultipleQuestions(int quizId, List<String> contents, List<String> aList, List<String> bList, List<String> cList, List<String> dList, List<Integer> correctList) {
        Quizzes quiz = quizRepo.getById(quizId);

        int total = contents.size();
        float scorePerQuestion = 10.0f / total;

        for (int i = 0; i < total; i++) {
            Questions q = new Questions();
            q.setContent(contents.get(i));
            q.setQuizId(quiz);
            q.setScore(scorePerQuestion);
            q.setOrderIndex(i + 1);

            List<Answers> answers = new ArrayList<>();

            String[] arr = {
                aList.get(i),
                bList.get(i),
                cList.get(i),
                dList.get(i)
            };

            for (int j = 0; j < 4; j++) {
                Answers ans = new Answers();
                ans.setContent(arr[j]);
                ans.setOrderIndex(j);
                ans.setIsCorrect(j == correctList.get(i));
                ans.setQuestionId(q);

                answers.add(ans);
            }

            q.setAnswersSet(answers);

            questionRepo.add(q);
        }
    }

    @Override
    public Questions getQuestionById(int id) {
        return questionRepo.getById(id);
    }

    @Override
    public void updateQuestion(int id, String content, String[] answers, int correct) {
        Questions q = questionRepo.getById(id);

        q.setContent(content);

        List<Answers> ansList = q.getAnswersSet();

        ansList.sort(Comparator.comparing(Answers::getOrderIndex));

        for (int i = 0; i < ansList.size(); i++) {
            Answers a = ansList.get(i);
            a.setContent(answers[i]);
            a.setIsCorrect(i == correct);
        }

        questionRepo.update(q);
    }

    @Override
    public void addQuestionApi(
            int quizId,
            String content,
            List<String> answers,
            int correctIndex
    ) {

        Quizzes quiz = quizRepo.getById(quizId);

        if (quiz == null) {
            throw new RuntimeException("Quiz not found");
        }

        int current
                = quiz.getQuestionsSet() != null
                ? quiz.getQuestionsSet().size()
                : 0;

        if (quiz.getQuestionLimit() != null
                && current >= quiz.getQuestionLimit()) {

            throw new RuntimeException(
                    "Question limit exceeded"
            );
        }

        if (answers == null || answers.size() < 2) {
            throw new RuntimeException("Answers required");
        }

        Questions q = new Questions();

        q.setContent(content);

        q.setQuizId(quiz);

        q.setScore(1.0f);

        List<Answers> ansList
                = new ArrayList<>();

        for (int i = 0; i < answers.size(); i++) {

            Answers a = new Answers();

            a.setContent(answers.get(i));

            a.setOrderIndex(i);

            a.setIsCorrect(i == correctIndex);

            a.setQuestionId(q);

            ansList.add(a);
        }

        q.setAnswersSet(ansList);

        questionRepo.add(q);
    }

    @Override
    public void deleteQuestion(int id) {
        questionRepo.delete(id);
    }

    @Override
    public void submitExam(
            int quizId,
            Users user,
            List<Map<String, Object>> answersReq
    ) {

        Quizzes quiz = quizRepo.getById(quizId);

        if (quiz == null) {
            throw new RuntimeException("Quiz not found");
        }

        Results old = resultRepo.findByUserAndQuiz(
                user.getId(),
                quizId
        );

        if (old != null) {
            throw new RuntimeException("You already submitted");
        }

        Results result = new Results();

        result.setQuizId(quiz);

        result.setUserId(user);

        result.setCreatedAt(new Date());

        result.setStartTime(new Date());

        result.setStatus("COMPLETED");

        result.setScore(0.0f);

        resultRepo.add(result);

        int correct = 0;

        int total = quiz.getQuestionsSet().size();

        for (Map<String, Object> item : answersReq) {

            Integer questionId
                    = (Integer) item.get("questionId");

            Integer answerId
                    = (Integer) item.get("answerId");

            Questions q
                    = questionRepo.getById(questionId);

            if (q == null) {
                continue;
            }

            Answers selected = null;

            boolean isCorrect = false;

            for (Answers a : q.getAnswersSet()) {

                if (a.getId().equals(answerId)) {

                    selected = a;

                    if (Boolean.TRUE.equals(a.getIsCorrect())) {

                        correct++;

                        isCorrect = true;
                    }

                    break;
                }
            }

            UserAnswers ua = new UserAnswers();

            ua.setResultId(result);

            ua.setUserId(user);

            ua.setQuestionId(q);

            ua.setAnswerId(selected);

            ua.setIsCorrect(isCorrect);

            userAnswerRepo.add(ua);
        }

        float score
                = ((float) correct / total) * 10;

        result.setScore(score);

        result.setCorrectAnswers(correct);

        result.setTotalQuestions(total);

        result.setEndTime(new Date());

        resultRepo.update(result);
    }

    @Override
    public List<Results> getMyResults(int userId) {
        return resultRepo.getByUser(userId);
    }

    @Override
    public Results getResultById(int resultId) {
        return resultRepo.getById(resultId);
    }

    @Override
    public List<Results> getResultsByQuiz(int quizId) {
        return quizRepo.getResultsByQuiz(quizId);
    }

}
