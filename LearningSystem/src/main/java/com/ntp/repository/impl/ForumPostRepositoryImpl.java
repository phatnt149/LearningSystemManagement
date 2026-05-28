/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.ForumPosts;
import com.ntp.repository.ForumPostRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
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
public class ForumPostRepositoryImpl
        implements ForumPostRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public List<ForumPosts> getBySection(int sectionId) {

        Session s = factory.getObject()
                .getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<ForumPosts> q
                = b.createQuery(ForumPosts.class);

        Root<ForumPosts> root
                = q.from(ForumPosts.class);
        
        root.fetch("userId", jakarta.persistence.criteria.JoinType.LEFT);
        root.fetch("sectionId", jakarta.persistence.criteria.JoinType.LEFT);

        q.select(root).where(
                b.equal(
                        root.get("sectionId")
                                .get("id"),
                        sectionId
                )
        );

        return s.createQuery(q)
                .getResultList();
    }

    @Override
    public ForumPosts getById(int id) {

        Session s = factory.getObject()
                .getCurrentSession();

        return s.get(ForumPosts.class, id);
    }

    @Override
    public void save(ForumPosts post) {

        Session s = factory.getObject()
                .getCurrentSession();

        if (post.getId() == null)
            s.persist(post);
        else
            s.merge(post);
    }

    @Override
    public void delete(int id) {

        Session s = factory.getObject()
                .getCurrentSession();

        ForumPosts p = s.get(
                ForumPosts.class,
                id
        );

        if (p != null)
            s.remove(p);
    }
}
