/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Results;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface ResultRepository {

    void add(Results r);

    void update(Results r);

    Results getById(int id);

    Results findByUserAndQuiz(int userId, int quizId);

    List<Results> getByUser(int userId);

    Double getAverageScore(int userId, int courseId);

    long countQuizAttempts(int userId, int courseId);

}
