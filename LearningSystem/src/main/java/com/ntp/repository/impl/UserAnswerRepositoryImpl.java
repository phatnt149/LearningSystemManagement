/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;
import com.ntp.pojo.UserAnswers;
import com.ntp.repository.UserAnswerRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
/**
 *
 * @author Lenovo
 */
@Repository
@Transactional
public class UserAnswerRepositoryImpl
        implements UserAnswerRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public void add(UserAnswers ua) {

        Session s = factory.getObject().getCurrentSession();

        s.persist(ua);
    }
}
