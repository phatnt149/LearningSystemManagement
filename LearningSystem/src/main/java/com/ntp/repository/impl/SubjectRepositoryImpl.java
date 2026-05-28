/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Courses;
import com.ntp.pojo.Subjects;
import com.ntp.repository.SubjectRepository;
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
public class SubjectRepositoryImpl implements SubjectRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public List<Subjects> getAll() {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Subjects> q = b.createQuery(Subjects.class);
        Root<Subjects> root = q.from(Subjects.class);

        q.select(root);

        return s.createQuery(q).getResultList();
    }

    @Override
    public Subjects getById(int id) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Subjects> q = b.createQuery(Subjects.class);
        Root<Subjects> root = q.from(Subjects.class);

        q.select(root).where(b.equal(root.get("id"), id));

        List<Subjects> rs = s.createQuery(q).getResultList();
        return rs.isEmpty() ? null : rs.get(0);
    }

    @Override
    public Subjects save(Subjects sObj) {
        Session s = factory.getObject().getCurrentSession();

        if (sObj.getId() == null) {
            s.persist(sObj);
        } else {
            s.merge(sObj);
        }

        return sObj;
    }

    @Override
    public void delete(int id) {
        Session s = factory.getObject().getCurrentSession();
        Subjects obj = s.get(Subjects.class, id);
        if (obj != null) {
            s.remove(obj);
        }
    }

   
}
