/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;

import java.util.List;
import com.ntp.pojo.Quizzes;
import com.ntp.pojo.Subjects;
import com.ntp.pojo.Courses;
import com.ntp.pojo.Questions;
import com.ntp.pojo.Results;
import com.ntp.pojo.Users;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author Lenovo
 */
public interface QuizService {

    List<Quizzes> getAll();

    Quizzes getById(int id);

    void addOrUpdate(Quizzes quiz);

    void delete(int id);

    List<Subjects> getSubjects();

    List<Courses> getCourses();

    void importQuestions(MultipartFile file, int quizId);

    void addManualQuestion(int quizId, String content,
            String a, String b, String c, String d, int correct);

    void addMultipleQuestions(
            int quizId,
            List<String> contents,
            List<String> aList,
            List<String> bList,
            List<String> cList,
            List<String> dList,
            List<Integer> correctList);

    Questions getQuestionById(int id);

    void updateQuestion(int id, String content, String[] answers, int correct);

    void addQuestionApi(int quizId, String content, List<String> answers, int correctIndex);

    void deleteQuestion(int id);

    void submitExam(
            int quizId,
            Users user,
            List<Map<String, Object>> answersReq
    );

    List<Results> getMyResults(int userId);

    Results getResultById(int resultId);
    
    List<Results> getResultsByQuiz(int quizId);

}
