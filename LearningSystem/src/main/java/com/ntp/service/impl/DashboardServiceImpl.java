/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.ntp.repository.DashboardRepository;
import com.ntp.service.DashboardService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private DashboardRepository dashboardRepository;

    @Override
    public Map<String, Object> getStudentDashboard(int userId) {

        Map<String, Object> data = new HashMap<>();

        long documentsViewed =
                dashboardRepository.countViewedDocuments(userId);

        long totalMinutes =
                dashboardRepository.getTotalStudyMinutes(userId);

        double progress =
                (totalMinutes / 90.0) * 100;

        if (progress > 100)
            progress = 100;

        long quizCount =
                dashboardRepository.countQuizDone(userId);

        Double avgScore =
                dashboardRepository.getAverageQuizScore(userId);

        Map<String, Object> latestQuiz =
                dashboardRepository.getLatestQuiz(userId);

        List<Map<String, Object>> chart =
                dashboardRepository.getStudyChart(userId);

        data.put("documentsViewed", documentsViewed);

        data.put("totalStudyMinutes", totalMinutes);

        data.put("progressPercent", progress);

        data.put("quizCount", quizCount);

        data.put("averageScore", avgScore);

        data.put("latestQuiz", latestQuiz);

        data.put("studyChart", chart);

        return data;
    }
}
