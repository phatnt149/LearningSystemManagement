/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.StudySession;

/**
 *
 * @author Lenovo
 */
public interface StudySessionRepository {
    StudySession addStudySession(StudySession session);

    StudySession getById(int id);

    void updateStudySession(StudySession session);
}
