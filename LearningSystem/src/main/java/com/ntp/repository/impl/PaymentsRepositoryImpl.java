/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.Payments;
import com.ntp.repository.PaymentsRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.math.BigDecimal;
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
public class PaymentsRepositoryImpl implements PaymentsRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public void save(Payments p) {

        Session s = factory.getObject().getCurrentSession();

        if (p.getId() == null) {
            s.persist(p);
        } else {
            s.merge(p);
        }
    }

    @Override
    public Payments getById(int id) {

        Session s = factory.getObject().getCurrentSession();

        return s.get(Payments.class, id);
    }

    @Override
    public List<Payments> getAll() {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();

        CriteriaQuery<Payments> cq
                = cb.createQuery(Payments.class);

        Root<Payments> root
                = cq.from(Payments.class);

        cq.select(root);

        return s.createQuery(cq)
                .getResultList();
    }

    @Override
    public List<Payments> getByUser(int userId) {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();

        CriteriaQuery<Payments> cq
                = cb.createQuery(Payments.class);

        Root<Payments> root
                = cq.from(Payments.class);

        cq.where(
                cb.equal(
                        root.get("userId").get("id"),
                        userId
                )
        );

        cq.orderBy(
                cb.desc(root.get("createdAt"))
        );

        return s.createQuery(cq)
                .getResultList();
    }

    @Override
    public BigDecimal totalRevenue() {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();

        CriteriaQuery<BigDecimal> cq
                = cb.createQuery(BigDecimal.class);

        Root<Payments> root
                = cq.from(Payments.class);

        cq.select(
                cb.coalesce(
                        cb.sum(root.get("amount")),
                        BigDecimal.ZERO
                )
        );

        cq.where(
                cb.equal(root.get("status"), "PAID")
        );

        return s.createQuery(cq)
                .getSingleResult();
    }

    @Override
    public Long totalPayments() {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();

        CriteriaQuery<Long> cq
                = cb.createQuery(Long.class);

        Root<Payments> root
                = cq.from(Payments.class);

        cq.select(
                cb.count(root)
        );

        return s.createQuery(cq)
                .getSingleResult();
    }

    @Override
    public Long totalPaidPayments() {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();

        CriteriaQuery<Long> cq
                = cb.createQuery(Long.class);

        Root<Payments> root
                = cq.from(Payments.class);

        cq.select(
                cb.count(root)
        );

        cq.where(
                cb.equal(root.get("status"), "PAID")
        );

        return s.createQuery(cq)
                .getSingleResult();
    }

    @Override
    public Long totalPendingPayments() {
        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();

        CriteriaQuery<Long> cq
                = cb.createQuery(Long.class);

        Root<Payments> root
                = cq.from(Payments.class);

        cq.select(
                cb.count(root)
        );

        cq.where(
                cb.equal(root.get("status"), "PENDING")
        );

        return s.createQuery(cq)
                .getSingleResult();
    }

    @Override
    public List<Object[]> revenueByMonth(
            Integer month,
            Integer year,
            Integer quarter
    ) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder cb = s.getCriteriaBuilder();

        CriteriaQuery<Object[]> cq
                = cb.createQuery(Object[].class);

        Root<Payments> root = cq.from(Payments.class);

        Expression<Integer> monthExp
                = cb.function(
                        "MONTH",
                        Integer.class,
                        root.get("createdAt")
                );

        Expression<Integer> yearExp
                = cb.function(
                        "YEAR",
                        Integer.class,
                        root.get("createdAt")
                );

        List<Predicate> predicates
                = new ArrayList<>();

        predicates.add(
                cb.equal(
                        root.get("status"),
                        "PAID"
                )
        );

        if (month != null) {

            predicates.add(
                    cb.equal(monthExp, month)
            );
        }

        if (year != null) {

            predicates.add(
                    cb.equal(yearExp, year)
            );
        }

        if (quarter != null) {

            switch (quarter) {

                case 1:

                    predicates.add(
                            monthExp.in(1, 2, 3)
                    );

                    break;

                case 2:

                    predicates.add(
                            monthExp.in(4, 5, 6)
                    );

                    break;

                case 3:

                    predicates.add(
                            monthExp.in(7, 8, 9)
                    );

                    break;

                case 4:

                    predicates.add(
                            monthExp.in(10, 11, 12)
                    );

                    break;
            }
        }

        cq.multiselect(
                monthExp,
                yearExp,
                cb.sum(root.get("amount"))
        );

        cq.where(
                predicates.toArray(new Predicate[0])
        );

        cq.groupBy(
                yearExp,
                monthExp
        );

        cq.orderBy(
                cb.desc(yearExp),
                cb.desc(monthExp)
        );

        return s.createQuery(cq)
                .getResultList();
    }
}
