/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.ntp.service.LecturerAnalyticsService;
import com.ntp.pojo.Enrollments;
import com.ntp.pojo.Users;
import com.ntp.repository.DocumentViewRepository;
import com.ntp.repository.EnrollmentsRepository;
import com.ntp.repository.LessonProgressRepository;
import com.ntp.repository.ResultRepository;
import java.util.ArrayList;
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
public class LecturerAnalyticsServiceImpl implements LecturerAnalyticsService {

    @Autowired
    private EnrollmentsRepository enrollmentRepo;
    
    @Autowired
    private LessonProgressRepository lessonProgressRepo;
    
    @Autowired
    private ResultRepository resultRepo;
    @Autowired
    private DocumentViewRepository documentViewRepo;
    @Override
    public List<Map<String, Object>> getCourseAnalytics(int courseId) {
        List<Enrollments> enrollments
                = enrollmentRepo.getByCourse(courseId);

        long totalLessons
                = lessonProgressRepo.countTotalLessons(courseId);

        List<Map<String, Object>> data
                = new ArrayList<>();

        for (Enrollments e : enrollments) {

            Users u = e.getUserId();

            Double avgScore
                    = resultRepo.getAverageScore(
                            u.getId(),
                            courseId
                    );

            long completedLessons
                    = lessonProgressRepo.countCompletedLessons(
                            u.getId(),
                            courseId
                    );

            Integer studyMinutes
                    = lessonProgressRepo.sumStudyMinutes(
                            u.getId(),
                            courseId
                    );

            long quizCount
                    = resultRepo.countQuizAttempts(
                            u.getId(),
                            courseId
                    );

            long views
                    = documentViewRepo.countViews(
                            u.getId(),
                            courseId
                    );

            double completionRate = 0;

            if (totalLessons > 0) {
                completionRate
                        = (completedLessons * 100.0)
                        / totalLessons;
            }

            String level;
            String recommendation;

            if (avgScore >= 8 && completionRate >= 80) {

                level = "EXCELLENT";

                recommendation
                        = "Tiếp tục duy trì phong độ";

            } else if (avgScore >= 6.5) {

                level = "GOOD";

                recommendation
                        = "Nên luyện thêm quiz khó";

            } else if (avgScore >= 5) {

                level = "AVERAGE";

                recommendation
                        = "Cần xem lại tài liệu";

            } else {

                level = "WEAK";

                recommendation
                        = "Nên học lại các bài cơ bản";
            }

            Map<String, Object> item
                    = new HashMap<>();

            item.put("studentId", u.getId());
            item.put("studentName", u.getFullName());
            item.put("avgScore", avgScore);
            item.put("quizCount", quizCount);
            item.put("completionRate", completionRate);
            item.put("studyMinutes", studyMinutes);
            item.put("documentViews", views);
            item.put("level", level);
            item.put("recommendation", recommendation);

            data.add(item);
        }

        return data;
    }

}
