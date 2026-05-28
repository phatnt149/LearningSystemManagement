/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Courses;
import com.ntp.pojo.Questions;
import com.ntp.pojo.Quizzes;
import com.ntp.pojo.Results;
import com.ntp.pojo.Subjects;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface QuizRepository {

    List<Quizzes> getAll();

    Quizzes getById(int id);

    void addOrUpdate(Quizzes quiz);

    void delete(int id);

    List<Subjects> getSubjects();

    List<Courses> getCourses();
    
    List<Results> getResultsByQuiz(int quizId);
    
}
