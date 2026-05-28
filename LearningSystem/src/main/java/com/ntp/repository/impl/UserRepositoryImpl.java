/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Users;
import com.ntp.repository.UserRepository;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Lenovo
 */
@Repository
@Transactional
public class UserRepositoryImpl implements UserRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public Users getUserByUsername(String username) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Users> q = b.createQuery(Users.class);
        Root<Users> root = q.from(Users.class);

        root.fetch("roleId", JoinType.LEFT);

        q.select(root).where(b.equal(root.get("username"), username));

        try {
            return s.createQuery(q).getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Users save(Users u) {
        Session s = factory.getObject().getCurrentSession();

        if (u.getId() == null) {
            s.persist(u);
        } else {
            s.merge(u);
        }

        return u;
    }

    @Override
    public List<Users> getUsers() {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Users> q = b.createQuery(Users.class);
        Root<Users> root = q.from(Users.class);

        root.fetch("roleId", JoinType.LEFT);

        q.select(root).distinct(true);

        return s.createQuery(q).getResultList();
    }

    @Override
    public void deleteUser(int id) {
        Session s = factory.getObject().getCurrentSession();
        Users u = s.get(Users.class, id);
        if (u != null) {
            s.remove(u);
        }
    }

    @Override
    public Users getUserById(int id) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Users> q = b.createQuery(Users.class);
        Root<Users> root = q.from(Users.class);

        root.fetch("roleId", JoinType.LEFT);

        q.select(root).where(b.equal(root.get("id"), id));

        List<Users> results = s.createQuery(q).getResultList();

        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public boolean authenticate(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        Users u = this.getUserByUsername(username);

        if (u == null) {
            return false;
        }

        return this.passwordEncoder.matches(password, u.getPassword());
    }

    @Override
    public List<Users> searchUsers(String keyword) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Users> q = b.createQuery(Users.class);
        Root<Users> root = q.from(Users.class);

        root.fetch("roleId", JoinType.LEFT);

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim().toLowerCase() + "%";

            Predicate p1 = b.like(b.lower(root.get("username")), kw);
            Predicate p2 = b.like(b.lower(root.get("fullName")), kw);
            Predicate p3 = b.like(b.lower(root.get("email")), kw);

            q.where(b.or(p1, p2, p3));
        }

        q.select(root);

        return s.createQuery(q).getResultList();
    }

    @Override
    public List<Users> getLecturers() {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();
        CriteriaQuery<Users> q = b.createQuery(Users.class);
        Root<Users> root = q.from(Users.class);

        root.fetch("roleId", JoinType.LEFT);

        Predicate p = b.equal(root.get("roleId").get("name"), "LECTURER");

        q.select(root).where(p);

        return s.createQuery(q).getResultList();
    }

    @Override
    public boolean existsByUsername(String username) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Long> q = b.createQuery(Long.class);

        Root<Users> root = q.from(Users.class);

        q.select(b.count(root));

        q.where(
                b.equal(root.get("username"), username)
        );

        Long count = s.createQuery(q).getSingleResult();

        return count > 0;
    }

    @Override
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        Users user = this.getUserByUsername(username);

        if (user == null) {
            return false;
        }

        boolean matched = passwordEncoder.matches(
                oldPassword,
                user.getPassword()
        );

        if (!matched) {
            return false;
        }

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        this.save(user);

        return true;
    }
}
