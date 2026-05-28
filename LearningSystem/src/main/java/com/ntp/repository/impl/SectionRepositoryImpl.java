/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Sections;
import com.ntp.repository.SectionRepository;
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
public class SectionRepositoryImpl implements SectionRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public List<Sections> getByCourse(int courseId) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Sections> q = b.createQuery(Sections.class);
        Root<Sections> root = q.from(Sections.class);

        root.fetch("lessonsSet", JoinType.LEFT);

        q.select(root)
                .where(b.equal(root.get("courseId").get("id"), courseId))
                .distinct(true);

        return s.createQuery(q).getResultList();
    }

    @Override
    public void save(Sections sct) {
        Session s = factory.getObject().getCurrentSession();
        if (sct.getId() == null) {
            s.persist(sct);
        } else {
            s.merge(sct);
        }
    }

    @Override
    public void delete(int id) {
        Session s = factory.getObject().getCurrentSession();
        Sections sec = s.get(Sections.class, id);
        if (sec != null) {
            s.remove(sec);
        }
    }
}
