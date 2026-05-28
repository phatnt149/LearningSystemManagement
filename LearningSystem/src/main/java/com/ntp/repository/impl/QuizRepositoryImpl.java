/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Courses;
import com.ntp.pojo.Questions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.ntp.pojo.Quizzes;
import com.ntp.pojo.Results;
import com.ntp.pojo.Subjects;
import com.ntp.repository.QuizRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaDelete;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Lenovo
 */
@Repository
@Transactional
public class QuizRepositoryImpl implements QuizRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public List<Quizzes> getAll() {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();
        CriteriaQuery<Quizzes> cq = cb.createQuery(Quizzes.class);

        Root<Quizzes> root = cq.from(Quizzes.class);

        cq.select(root);

        Query<Quizzes> query = s.createQuery(cq);

        return query.getResultList();
    }

    @Override
    public Quizzes getById(int id) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();
        CriteriaQuery<Quizzes> cq = cb.createQuery(Quizzes.class);
        Root<Quizzes> root = cq.from(Quizzes.class);

        cq.select(root)
                .where(cb.equal(root.get("id"), id));

        return s.createQuery(cq).uniqueResult();
    }

    @Override
    public void addOrUpdate(Quizzes quiz) {
        Session s = factory.getObject().getCurrentSession();
        if (quiz.getId() == null) {
            s.persist(quiz);
        } else {
            s.merge(quiz);
        }
    }

    @Override
    public void delete(int id) {
        Session s = factory.getObject().getCurrentSession();

        Quizzes quiz = s.get(Quizzes.class, id);
        if (quiz != null) {
            s.remove(quiz);
        }
    }

    @Override
    public List<Subjects> getSubjects() {
        Session session = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Subjects> cq = cb.createQuery(Subjects.class);
        Root<Subjects> root = cq.from(Subjects.class);

        cq.select(root);

        return session.createQuery(cq).getResultList();
    }

    @Override
    public List<Courses> getCourses() {
        Session session = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Courses> cq = cb.createQuery(Courses.class);
        Root<Courses> root = cq.from(Courses.class);

        cq.select(root);

        return session.createQuery(cq).getResultList();
    }

    @Override
    public List<Results> getResultsByQuiz(int quizId) {
        Session session = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Results> cq = cb.createQuery(Results.class);
        Root<Results> root = cq.from(Results.class);

        cq.select(root)
                .where(cb.equal(root.get("quizId").get("id"), quizId))
                .orderBy(cb.desc(root.get("createdAt")));

        return session.createQuery(cq).getResultList();
    }

}
