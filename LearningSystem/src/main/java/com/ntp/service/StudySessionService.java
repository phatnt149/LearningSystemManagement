/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;
import com.ntp.pojo.StudySession;
/**
 *
 * @author Lenovo
 */


public interface StudySessionService {

    StudySession startSession(int lessonId, String username);

    StudySession endSession(int sessionId);

    Object getLessonProgress(int lessonId, String username);
}
