/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.LessonProgress;
import com.ntp.pojo.Lessons;
import com.ntp.repository.LessonProgressRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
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
public class LessonProgressRepositoryImpl implements LessonProgressRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public LessonProgress getByUserAndLesson(int userId, int lessonId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<LessonProgress> q = b.createQuery(LessonProgress.class);

        Root<LessonProgress> root = q.from(LessonProgress.class);

        q.select(root);

        q.where(
                b.and(
                        b.equal(root.get("user").get("id"), userId),
                        b.equal(root.get("lesson").get("id"), lessonId)
                )
        );

        return s.createQuery(q)
                .uniqueResult();
    }

    @Override
    public LessonProgress save(LessonProgress progress) {

        Session s = factory.getObject().getCurrentSession();

        if (progress.getId() == null) {
            s.persist(progress);
        } else {
            s.merge(progress);
        }

        return progress;
    }

    @Override
    public long countCompletedLessons(int userId, int courseId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Long> q
                = b.createQuery(Long.class);

        Root<LessonProgress> root
                = q.from(LessonProgress.class);

        q.select(
                b.count(root.get("id"))
        );

        q.where(
                b.and(
                        b.equal(
                                root.get("user").get("id"),
                                userId
                        ),
                        b.equal(
                                root.get("lesson")
                                        .get("sectionId")
                                        .get("courseId")
                                        .get("id"),
                                courseId
                        ),
                        b.isTrue(
                                root.get("completed")
                        )
                )
        );

        return s.createQuery(q)
                .getSingleResult();
    }

    @Override
    public long countTotalLessons(int courseId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Long> q
                = b.createQuery(Long.class);

        Root<Lessons> root
                = q.from(Lessons.class);

        q.select(
                b.count(root.get("id"))
        );

        q.where(
                b.equal(
                        root.get("sectionId")
                                .get("courseId")
                                .get("id"),
                        courseId
                )
        );

        return s.createQuery(q)
                .getSingleResult();
    }

    @Override
    public Integer sumStudyMinutes(int userId, int courseId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Integer> q
                = b.createQuery(Integer.class);

        Root<LessonProgress> root
                = q.from(LessonProgress.class);

        q.select(
                b.coalesce(
                        b.sum(
                                root.get("studyMinutes")
                        ),
                        0
                )
        );

        q.where(
                b.and(
                        b.equal(
                                root.get("user").get("id"),
                                userId
                        ),
                        b.equal(
                                root.get("lesson")
                                        .get("sectionId")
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
