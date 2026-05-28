/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Posts;
import com.ntp.repository.PostsRepository;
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
public class PostsRepositoryImpl implements PostsRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public List<Posts> getPosts() {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Posts> q = b.createQuery(Posts.class);

        Root<Posts> root = q.from(Posts.class);

        q.select(root);

        return s.createQuery(q).getResultList();
    }

    @Override
    public Posts getPostById(int id) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Posts> q = b.createQuery(Posts.class);

        Root<Posts> root = q.from(Posts.class);

        q.select(root);

        q.where(b.equal(root.get("id"), id));

        List<Posts> results = s.createQuery(q).getResultList();

        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public Posts addOrUpdate(Posts post) {

        Session s = factory.getObject().getCurrentSession();

        if (post.getId() == null) {
            s.persist(post);
        } else {
            s.merge(post);
        }

        return post;
    }

    @Override
    public void deletePost(int id) {

        Session s = factory.getObject().getCurrentSession();

        Posts p = s.get(Posts.class, id);

        if (p != null) {
            s.remove(p);
        }
    }
}
