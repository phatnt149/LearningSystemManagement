/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Lessons;
import com.ntp.repository.LessonRepository;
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
public class LessonRepositoryImpl implements LessonRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public void save(Lessons l) {
        Session s = factory.getObject().getCurrentSession();
        if (l.getId() == null) {
            s.persist(l);
        } else {
            s.merge(l);
        }
    }

    @Override
    public Lessons getById(int id) {
        Session s = factory.getObject().getCurrentSession();
        return s.get(Lessons.class, id);
    }

    @Override
    public void delete(int id) {
        Session s = factory.getObject().getCurrentSession();
        Lessons l = s.get(Lessons.class, id);
        if (l != null) {
            s.remove(l);
        }
    }

    @Override
    public List<Lessons> getBySection(int sectionId) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Lessons> q = b.createQuery(Lessons.class);
        Root<Lessons> root = q.from(Lessons.class);

        root.fetch("documentId", JoinType.LEFT);

        q.select(root).where(
                b.equal(root.get("sectionId").get("id"), sectionId)
        ).distinct(true);

        return s.createQuery(q).getResultList();
    }
}
