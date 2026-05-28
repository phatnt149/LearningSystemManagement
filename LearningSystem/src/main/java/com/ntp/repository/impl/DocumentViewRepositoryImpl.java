/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.DocumentViews;
import com.ntp.repository.DocumentViewRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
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
public class DocumentViewRepositoryImpl
        implements DocumentViewRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public void save(DocumentViews dv) {

        Session s = factory.getObject().getCurrentSession();

        s.persist(dv);
    }

    @Override
    public long countViews(int userId, int courseId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);

        Root<DocumentViews> root = cq.from(DocumentViews.class);

        cq.select(cb.count(root));

        Predicate p1 = cb.equal(
                root.get("userId").get("id"),
                userId
        );

        Predicate p2 = cb.equal(
                root.get("documentId")
                        .get("subjectId")
                        .get("coursesSet")
                        .get("id"),
                courseId
        );

        cq.where(cb.and(p1, p2));

        return s.createQuery(cq).getSingleResult();
    }
}
