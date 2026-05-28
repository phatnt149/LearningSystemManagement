/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Results;
import com.ntp.repository.ResultRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.query.Query;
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
public class ResultRepositoryImpl implements ResultRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public void add(Results r) {

        Session s = factory.getObject().getCurrentSession();

        s.persist(r);
    }

    @Override
    public void update(Results r) {

        Session s = factory.getObject().getCurrentSession();

        s.merge(r);
    }

    @Override
    public Results getById(int id) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();

        CriteriaQuery<Results> cq
                = cb.createQuery(Results.class);

        Root<Results> root = cq.from(Results.class);

        cq.select(root)
                .where(cb.equal(root.get("id"), id));

        Query<Results> q = s.createQuery(cq);

        return q.uniqueResult();
    }

    @Override
    public Results findByUserAndQuiz(
            int userId,
            int quizId
    ) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();

        CriteriaQuery<Results> cq
                = cb.createQuery(Results.class);

        Root<Results> root = cq.from(Results.class);

        Predicate p1 = cb.equal(
                root.get("userId").get("id"),
                userId
        );

        Predicate p2 = cb.equal(
                root.get("quizId").get("id"),
                quizId
        );

        cq.select(root)
                .where(cb.and(p1, p2));

        Query<Results> q = s.createQuery(cq);

        List<Results> list = q.getResultList();

        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Results> getByUser(int userId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();

        CriteriaQuery<Results> cq
                = cb.createQuery(Results.class);

        Root<Results> root = cq.from(Results.class);

        cq.select(root)
                .where(
                        cb.equal(
                                root.get("userId").get("id"),
                                userId
                        )
                )
                .orderBy(
                        cb.desc(root.get("createdAt"))
                );

        Query<Results> q = s.createQuery(cq);

        return q.getResultList();
    }

    @Override
    public Double getAverageScore(int userId, int courseId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Double> q
                = b.createQuery(Double.class);

        Root<Results> root
                = q.from(Results.class);

        q.select(
                b.coalesce(
                        b.avg(
                                root.get("score")
                        ),
                        0.0
                )
        );

        q.where(
                b.and(
                        b.equal(
                                root.get("userId").get("id"),
                                userId
                        ),
                        b.equal(
                                root.get("quizId")
                                        .get("courseId")
                                        .get("id"),
                                courseId
                        ),
                        b.equal(
                                root.get("status"),
                                "COMPLETED"
                        )
                )
        );

        return s.createQuery(q)
                .getSingleResult();
    }

    @Override
    public long countQuizAttempts(int userId, int courseId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Long> q
                = b.createQuery(Long.class);

        Root<Results> root
                = q.from(Results.class);

        q.select(
                b.count(root.get("id"))
        );

        q.where(
                b.and(
                        b.equal(
                                root.get("userId").get("id"),
                                userId
                        ),
                        b.equal(
                                root.get("quizId")
                                        .get("courseId")
                                        .get("id"),
                                courseId
                        )
                )
        );

        return s.createQuery(q)
                .getSingleResult();
    }

}
