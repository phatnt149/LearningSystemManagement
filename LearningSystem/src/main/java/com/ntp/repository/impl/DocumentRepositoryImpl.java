/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Categories;
import com.ntp.pojo.Documents;
import com.ntp.pojo.Levels;
import com.ntp.pojo.Subjects;
import com.ntp.repository.DocumentRepository;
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
public class DocumentRepositoryImpl implements DocumentRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public List<Documents> getDocuments() {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Documents> q = b.createQuery(Documents.class);
        Root<Documents> root = q.from(Documents.class);

        root.fetch("subjectId", JoinType.LEFT);
        root.fetch("categoryId", JoinType.LEFT);
        root.fetch("levelId", JoinType.LEFT);
        root.fetch("uploadedBy", JoinType.LEFT);

        q.select(root).distinct(true);

        return s.createQuery(q).getResultList();
    }

    @Override
    public Documents getById(int id) {
        Session s = factory.getObject().getCurrentSession();
        return s.get(Documents.class, id);
    }

    @Override
    public void save(Documents d) {
        Session s = factory.getObject().getCurrentSession();

        if (d.getId() == null) {
            s.persist(d);
        } else {
            s.merge(d);
        }
    }

    @Override
    public void delete(int id) {
        Session s = factory.getObject().getCurrentSession();
        Documents d = s.get(Documents.class, id);
        if (d != null) {
            s.remove(d);
        }
    }

    @Override
    public List<Documents> getBySubject(int subjectId) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Documents> q = b.createQuery(Documents.class);
        Root<Documents> root = q.from(Documents.class);

        q.select(root).where(
                b.equal(root.get("subjectId").get("id"), subjectId)
        );

        return s.createQuery(q).getResultList();
    }

  

    @Override
    public List<Documents> filterDocuments(String kw, Integer subjectId, Integer categoryId, Integer levelId, int page, int size) {
        Session s = factory.getObject().getCurrentSession();
        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Documents> q = b.createQuery(Documents.class);
        Root<Documents> root = q.from(Documents.class);

        Join<Documents, Subjects> subjectJoin = root.join("subjectId", JoinType.LEFT);
        Join<Documents, Categories> categoryJoin = root.join("categoryId", JoinType.LEFT);
        Join<Documents, Levels> levelJoin = root.join("levelId", JoinType.LEFT);

        List<Predicate> predicates = new ArrayList<>();

        if (kw != null && !kw.trim().isEmpty()) {
            String k = "%" + kw.toLowerCase() + "%";
            predicates.add(
                    b.or(
                            b.like(b.lower(root.get("title")), k),
                            b.like(root.get("description"), "%" + kw + "%"),
                            b.like(b.lower(root.get("type")), k)
                    )
            );
        }

        if (subjectId != null && subjectId > 0) {
            predicates.add(b.equal(subjectJoin.get("id"), subjectId));
        }

        if (categoryId != null && categoryId > 0) {
            predicates.add(b.equal(categoryJoin.get("id"), categoryId));
        }

        if (levelId != null && levelId > 0) {
            predicates.add(b.equal(levelJoin.get("id"), levelId));
        }

        q.select(root).distinct(true);

        if (!predicates.isEmpty()) {
            q.where(b.and(predicates.toArray(new Predicate[0])));
        }

        return s.createQuery(q)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public long countDocuments(
            String kw,
            Integer subjectId,
            Integer categoryId,
            Integer levelId
    ) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Long> q = b.createQuery(Long.class);

        Root<Documents> root = q.from(Documents.class);

        Join<Documents, Subjects> subjectJoin
                = root.join("subjectId", JoinType.LEFT);

        Join<Documents, Categories> categoryJoin
                = root.join("categoryId", JoinType.LEFT);

        Join<Documents, Levels> levelJoin
                = root.join("levelId", JoinType.LEFT);

        List<Predicate> predicates = new ArrayList<>();

        if (kw != null && !kw.trim().isEmpty()) {
            String k = "%" + kw.toLowerCase() + "%";

            predicates.add(
                    b.or(
                            b.like(b.lower(root.get("title")), k),
                            b.like(root.get("description"), "%" + kw + "%"),
                            b.like(b.lower(root.get("type")), k)
                    )
            );
        }

        if (subjectId != null && subjectId > 0) {
            predicates.add(
                    b.equal(subjectJoin.get("id"), subjectId)
            );
        }

        if (categoryId != null && categoryId > 0) {
            predicates.add(
                    b.equal(categoryJoin.get("id"), categoryId)
            );
        }

        if (levelId != null && levelId > 0) {
            predicates.add(
                    b.equal(levelJoin.get("id"), levelId)
            );
        }

        q.select(b.countDistinct(root));

        if (!predicates.isEmpty()) {
            q.where(b.and(predicates.toArray(new Predicate[0])));
        }

        return s.createQuery(q).getSingleResult();
    }
}
