/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Categories;
import com.ntp.repository.CategoryRepository;

import jakarta.persistence.criteria.*;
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
public class CategoryRepositoryImpl implements CategoryRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public List<Categories> getAll() {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Categories> q = b.createQuery(Categories.class);
        Root<Categories> root = q.from(Categories.class);

        q.select(root);

        return s.createQuery(q).getResultList();
    }

    @Override
    public Categories getById(int id) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Categories> q = b.createQuery(Categories.class);
        Root<Categories> root = q.from(Categories.class);

        q.select(root).where(b.equal(root.get("id"), id));

        List<Categories> rs = s.createQuery(q).getResultList();
        return rs.isEmpty() ? null : rs.get(0);
    }

    @Override
    public Categories save(Categories c) {
        Session s = factory.getObject().getCurrentSession();

        if (c.getId() == null) {
            s.persist(c);
        } else {
            s.merge(c);
        }

        return c;
    }

    @Override
    public void delete(int id) {
        Session s = factory.getObject().getCurrentSession();
        Categories c = s.get(Categories.class, id);
        if (c != null) {
            s.remove(c);
        }
    }
}
