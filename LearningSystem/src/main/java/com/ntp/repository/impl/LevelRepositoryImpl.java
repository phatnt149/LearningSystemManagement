/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Levels;
import com.ntp.repository.LevelRepository;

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
public class LevelRepositoryImpl implements LevelRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public List<Levels> getAll() {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Levels> q = b.createQuery(Levels.class);
        Root<Levels> root = q.from(Levels.class);

        q.select(root);

        return s.createQuery(q).getResultList();
    }

    @Override
    public Levels getById(int id) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Levels> q = b.createQuery(Levels.class);
        Root<Levels> root = q.from(Levels.class);

        q.select(root).where(b.equal(root.get("id"), id));

        List<Levels> rs = s.createQuery(q).getResultList();
        return rs.isEmpty() ? null : rs.get(0);
    }

    @Override
    public Levels save(Levels l) {
        Session s = factory.getObject().getCurrentSession();

        if (l.getId() == null) {
            s.persist(l);
        } else {
            s.merge(l);
        }

        return l;
    }

    @Override
    public void delete(int id) {
        Session s = factory.getObject().getCurrentSession();
        Levels l = s.get(Levels.class, id);
        if (l != null) {
            s.remove(l);
        }
    }
}
