/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.LessonComments;
import com.ntp.repository.LessonCommentRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.List;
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
public class LessonCommentRepositoryImpl implements LessonCommentRepository {

    @Autowired
    private SessionFactory factory;

    @Override
    public List<LessonComments> getCommentsByLesson(int lessonId) {

        Session s = this.factory.getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<LessonComments> q = b.createQuery(LessonComments.class);

        Root<LessonComments> root = q.from(LessonComments.class);

        q.select(root)
                .where(
                        b.equal(root.get("lessonId").get("id"), lessonId)
                )
                .orderBy(
                        b.asc(root.get("createdAt"))
                );

        return s.createQuery(q).getResultList();
    }

    @Override
    public LessonComments addComment(LessonComments comment) {

        Session s = this.factory.getCurrentSession();

        if (comment.getId() == null) {
            s.persist(comment);
        } else {
            s.merge(comment);
        }

        return comment;
    }

    @Override
    public void deleteComment(int id) {

        Session s = this.factory.getCurrentSession();

        LessonComments c = s.get(LessonComments.class, id);

        if (c != null) {
            s.remove(c);
        }
    }
}
