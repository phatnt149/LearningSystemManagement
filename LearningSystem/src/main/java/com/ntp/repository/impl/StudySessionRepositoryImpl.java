/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;
import com.ntp.pojo.StudySession;
import com.ntp.repository.StudySessionRepository;
import jakarta.persistence.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
/**
 *
 * @author Lenovo
 */


@Repository
@Transactional
public class StudySessionRepositoryImpl implements StudySessionRepository {

    @Autowired
    private SessionFactory factory;

    @Override
    public StudySession addStudySession(StudySession sessionObj) {
        Session session = factory.getCurrentSession();
        session.persist(sessionObj);
        return sessionObj;
    }

    @Override
    public StudySession getById(int id) {
        Session session = factory.getCurrentSession();
        return session.get(StudySession.class, id);
    }

    @Override
    public void updateStudySession(StudySession sessionObj) {
        Session session = factory.getCurrentSession();
        session.merge(sessionObj);
    }
}
