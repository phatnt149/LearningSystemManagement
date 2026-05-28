/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Courses;
import com.ntp.repository.CourseRepository;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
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
public class CourseRepositoryImpl implements CourseRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public List<Courses> getAll() {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Courses> q = b.createQuery(Courses.class);
        Root<Courses> root = q.from(Courses.class);

        root.fetch("subjectId", JoinType.LEFT);
        root.fetch("lecturerId", JoinType.LEFT);

        q.select(root).distinct(true);

        return s.createQuery(q).getResultList();
    }

    @Override
    public Courses getById(int id) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Courses> q = b.createQuery(Courses.class);
        Root<Courses> root = q.from(Courses.class);

        root.fetch("subjectId", JoinType.LEFT);
        root.fetch("lecturerId", JoinType.LEFT);

        q.select(root)
                .distinct(true)
                .where(b.equal(root.get("id"), id));

        List<Courses> rs = s.createQuery(q).getResultList();

        return rs.isEmpty() ? null : rs.get(0);
    }

    @Override
    public void save(Courses c) {
        Session s = factory.getObject().getCurrentSession();

        if (c.getId() == null) {
            s.persist(c);
        } else {
            s.merge(c);
        }
    }

    @Override
    public void delete(int id) {
        Session s = factory.getObject().getCurrentSession();
        Courses c = s.get(Courses.class, id);
        if (c != null) {
            s.remove(c);
        }
    }

    @Override
    public List<Courses> searchCourses(String kw, Integer subjectId) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Courses> q = b.createQuery(Courses.class);
        Root<Courses> root = q.from(Courses.class);

        root.fetch("subjectId", JoinType.LEFT);
        root.fetch("lecturerId", JoinType.LEFT);

        Predicate p = b.conjunction();

        if (kw != null && !kw.trim().isEmpty()) {
            p = b.and(p,
                    b.like(
                            b.lower(root.get("name")),
                            "%" + kw.trim().toLowerCase() + "%"
                    )
            );
        }

        if (subjectId != null) {
            p = b.and(p,
                    b.equal(root.get("subjectId").get("id"), subjectId)
            );
        }

        q.where(p);
        q.select(root).distinct(true);

        return s.createQuery(q).getResultList();
    }

}
