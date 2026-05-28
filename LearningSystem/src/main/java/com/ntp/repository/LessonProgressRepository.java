/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.LessonProgress;

/**
 *
 * @author Lenovo
 */

public interface LessonProgressRepository {

    LessonProgress getByUserAndLesson(int userId, int lessonId);

    LessonProgress save(LessonProgress progress);

    long countCompletedLessons(int userId, int courseId);

    long countTotalLessons(int courseId);

    Integer sumStudyMinutes(int userId, int courseId);
}
