/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Questions;
import com.ntp.repository.QuestionRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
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
public class QuestionRepositoryImpl implements QuestionRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public void add(Questions q) {
        Session s = factory.getObject().getCurrentSession();
        s.persist(q);
    }

    @Override
    public void update(Questions q) {
        Session s = factory.getObject().getCurrentSession();
        s.merge(q);
    }

    @Override
    public Questions getById(int id) {
        Session s = factory.getObject().getCurrentSession();
        CriteriaBuilder cb = s.getCriteriaBuilder();

        CriteriaQuery<Questions> cq
                = cb.createQuery(Questions.class);

        Root<Questions> root
                = cq.from(Questions.class);

        root.fetch("answersSet", JoinType.LEFT);

        cq.select(root).distinct(true);

        cq.where(
                cb.equal(root.get("id"), id)
        );

        return s.createQuery(cq).uniqueResult();
    }

    @Override
    public void delete(int id) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();

        CriteriaQuery<Questions> cq
                = cb.createQuery(Questions.class);

        Root<Questions> root
                = cq.from(Questions.class);

        root.fetch("answersSet", JoinType.LEFT);
        root.fetch("quizId", JoinType.LEFT);

        cq.select(root).distinct(true);

        cq.where(
                cb.equal(root.get("id"), id)
        );

        Questions q
                = s.createQuery(cq).uniqueResult();

        if (q != null) {

            if (q.getQuizId() != null
                    && q.getQuizId().getQuestionsSet() != null) {

                q.getQuizId()
                        .getQuestionsSet()
                        .remove(q);
            }

            s.remove(q);
        }
    }
}
