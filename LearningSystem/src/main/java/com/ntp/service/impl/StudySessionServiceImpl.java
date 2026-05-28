/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.ntp.pojo.*;
import com.ntp.repository.*;
import com.ntp.service.StudySessionService;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class StudySessionServiceImpl implements StudySessionService {

    @Autowired
    private StudySessionRepository studyRepo;

    @Autowired
    private LessonProgressRepository progressRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private LessonRepository lessonRepo;

    @Override
    public StudySession startSession(int lessonId, String username) {

        Users user = userRepo.getUserByUsername(username);
        Lessons lesson = lessonRepo.getById(lessonId);

        if (lesson == null) {
            throw new RuntimeException("Lesson not found");
        }
        StudySession ss = new StudySession();

        ss.setUser(user);
        ss.setLesson(lesson);
        ss.setStartTime(new Date());

        return studyRepo.addStudySession(ss);
    }

    @Override
    public StudySession endSession(int sessionId) {

        StudySession ss = studyRepo.getById(sessionId);
        if (ss == null) {
            throw new RuntimeException("Session not found");
        }

        Date end = new Date();

        ss.setEndTime(end);

        long diff = end.getTime() - ss.getStartTime().getTime();

        int minutes = Math.max(
                1,
                (int) TimeUnit.MILLISECONDS.toMinutes(diff)
        );

        ss.setDurationMinutes(minutes);

        studyRepo.updateStudySession(ss);

        LessonProgress progress = progressRepo.getByUserAndLesson(
                ss.getUser().getId(),
                ss.getLesson().getId()
        );

        if (progress == null) {
            progress = new LessonProgress();

            progress.setUser(ss.getUser());
            progress.setLesson(ss.getLesson());

            progress.setCompleted(false);
            progress.setStudyMinutes(0);
        }

        int oldMinutes = progress.getStudyMinutes() == null
                ? 0
                : progress.getStudyMinutes();

        progress.setStudyMinutes(oldMinutes + minutes);

        if (progress.getStudyMinutes() >= 30) {
            progress.setCompleted(true);
            progress.setCompletedAt(new Date());
        }

        progressRepo.save(progress);

        return ss;
    }

    @Override
    public Object getLessonProgress(int lessonId, String username) {

        Users user = userRepo.getUserByUsername(username);

        LessonProgress progress = progressRepo.getByUserAndLesson(
                user.getId(),
                lessonId
        );

        Map<String, Object> res = new HashMap<>();

        if (progress == null) {
            res.put("completed", false);
            res.put("studyMinutes", 0);
            res.put("progressPercent", 0);
        } else {

            int minutes = progress.getStudyMinutes();

            int percent = Math.min((minutes * 100) / 30, 100);

            res.put("completed", progress.getCompleted());
            res.put("studyMinutes", minutes);
            res.put("progressPercent", percent);
        }

        return res;
    }
}
