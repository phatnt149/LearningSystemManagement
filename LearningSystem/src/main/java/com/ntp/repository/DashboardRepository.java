/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import java.util.List;
import java.util.Map;
/**
 *
 * @author Lenovo
 */


public interface DashboardRepository {

    long countViewedDocuments(int userId);

    long getTotalStudyMinutes(int userId);

    long countQuizDone(int userId);

    Double getAverageQuizScore(int userId);

    Map<String, Object> getLatestQuiz(int userId);

    List<Map<String, Object>> getStudyChart(int userId);
}
