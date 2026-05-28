/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.repository.EnrollmentsRepository;
import com.ntp.pojo.Enrollments;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import java.util.List;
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
public class EnrollmentsRepositoryImpl implements EnrollmentsRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public long countByCourse(int courseId) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Long> q = b.createQuery(Long.class);

        Root<Enrollments> root = q.from(Enrollments.class);

        q.select(b.count(root));

        q.where(
                b.equal(root.get("courseId").get("id"), courseId)
        );

        return s.createQuery(q).getSingleResult();
    }

    @Override
    public void save(Enrollments e) {
        Session s = factory.getObject().getCurrentSession();
        s.persist(e);
    }

    @Override
    public boolean exists(int userId, int courseId) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Long> q = b.createQuery(Long.class);

        Root<Enrollments> root = q.from(Enrollments.class);

        q.select(b.count(root));

        q.where(
                b.and(
                        b.equal(root.get("userId").get("id"), userId),
                        b.equal(root.get("courseId").get("id"), courseId)
                )
        );

        Long count = s.createQuery(q).getSingleResult();

        return count != null && count > 0;
    }

    @Override
    public void delete(int userId, int courseId) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Enrollments> q = b.createQuery(Enrollments.class);

        Root<Enrollments> root = q.from(Enrollments.class);

        q.select(root);
        q.where(
                b.and(
                        b.equal(root.get("userId").get("id"), userId),
                        b.equal(root.get("courseId").get("id"), courseId)
                )
        );

        List<Enrollments> rs = s.createQuery(q).getResultList();

        for (Enrollments e : rs) {
            s.remove(e);
        }
    }

    @Override
    public List<Enrollments> getByUser(int userId) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Enrollments> q = b.createQuery(Enrollments.class);

        Root<Enrollments> root = q.from(Enrollments.class);

        root.fetch("courseId", JoinType.LEFT);

        q.select(root);

        q.where(
                b.equal(root.get("userId").get("id"), userId)
        );

        return s.createQuery(q).getResultList();
    }

    @Override
    public List<Enrollments> getByCourse(int courseId) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Enrollments> q
                = b.createQuery(Enrollments.class);

        Root<Enrollments> root
                = q.from(Enrollments.class);

        q.select(root);

        q.where(
                b.equal(
                        root.get("courseId").get("id"),
                        courseId
                )
        );

        return s.createQuery(q).getResultList();
    }
}
