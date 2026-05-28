/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository.impl;

import com.ntp.pojo.DocumentViews;
import com.ntp.pojo.LessonProgress;
import com.ntp.pojo.Results;
import com.ntp.repository.DashboardRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class DashboardRepositoryImpl implements DashboardRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public long countViewedDocuments(int userId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Long> q = b.createQuery(Long.class);

        Root<DocumentViews> root = q.from(DocumentViews.class);

        q.select(b.count(root));

        q.where(
                b.equal(root.get("userId").get("id"), userId)
        );

        Long result = s.createQuery(q).getSingleResult();

        return result != null ? result : 0;
    }

    @Override
    public long getTotalStudyMinutes(int userId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Long> q
                = b.createQuery(Long.class);

        Root<LessonProgress> root
                = q.from(LessonProgress.class);

        Expression<Long> sumExpr
                = b.sum(root.get("studyMinutes"))
                        .as(Long.class);

        q.select(
                b.coalesce(
                        sumExpr,
                        0L
                )
        );

        q.where(
                b.equal(
                        root.get("user").get("id"),
                        userId
                )
        );

        Long result
                = s.createQuery(q)
                        .getSingleResult();

        return result != null ? result : 0;
    }

    @Override
    public long countQuizDone(int userId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Long> q = b.createQuery(Long.class);

        Root<Results> root = q.from(Results.class);

        q.select(b.count(root));

        q.where(
                b.and(
                        b.equal(root.get("userId").get("id"), userId),
                        b.equal(root.get("status"), "COMPLETED")
                )
        );

        Long result = s.createQuery(q).getSingleResult();

        return result != null ? result : 0;
    }

    @Override
    public Double getAverageQuizScore(int userId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Double> q = b.createQuery(Double.class);

        Root<Results> root = q.from(Results.class);

        q.select(
                b.coalesce(
                        b.avg(root.get("score")),
                        0.0
                )
        );

        q.where(
                b.and(
                        b.equal(root.get("userId").get("id"), userId),
                        b.equal(root.get("status"), "COMPLETED")
                )
        );

        Double result = s.createQuery(q).getSingleResult();

        return result != null ? result : 0.0;
    }

    @Override
    public Map<String, Object> getLatestQuiz(int userId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Results> q = b.createQuery(Results.class);

        Root<Results> root = q.from(Results.class);

        q.select(root);

        q.where(
                b.and(
                        b.equal(root.get("userId").get("id"), userId),
                        b.equal(root.get("status"), "COMPLETED")
                )
        );

        q.orderBy(
                b.desc(root.get("createdAt"))
        );

        Results r = s.createQuery(q)
                .setMaxResults(1)
                .uniqueResult();

        if (r == null) {
            return null;
        }

        Map<String, Object> data = new HashMap<>();

        data.put(
                "quizTitle",
                r.getQuizId() != null
                ? r.getQuizId().getTitle()
                : "Unknown Quiz"
        );

        data.put("score", r.getScore());

        data.put("createdAt", r.getCreatedAt());

        return data;
    }

    @Override
    public List<Map<String, Object>> getStudyChart(int userId) {

        Session s = factory.getObject().getCurrentSession();

        CriteriaBuilder b = s.getCriteriaBuilder();

        CriteriaQuery<Object[]> q
                = b.createQuery(Object[].class);

        Root<LessonProgress> root
                = q.from(LessonProgress.class);

        Expression<Date> dateExpr = b.function(
                "DATE",
                Date.class,
                root.get("completedAt")
        );

        Expression<Long> totalMinutes
                = b.sum(root.get("studyMinutes"))
                        .as(Long.class);

        q.multiselect(
                dateExpr,
                totalMinutes
        );

        List<Predicate> predicates = new ArrayList<>();

       
        predicates.add(
                b.equal(
                        root.get("user").get("id"),
                        userId
                )
        );

      
        predicates.add(
                b.isNotNull(root.get("completedAt"))
        );

        q.where(
                predicates.toArray(new Predicate[0])
        );

        q.groupBy(dateExpr);

        q.orderBy(
                b.asc(dateExpr)
        );

        List<Object[]> rows
                = s.createQuery(q).getResultList();

        List<Map<String, Object>> result
                = new ArrayList<>();

        SimpleDateFormat sdf
                = new SimpleDateFormat("dd/MM");

        for (Object[] row : rows) {

            Map<String, Object> item
                    = new HashMap<>();

            Date d = (Date) row[0];

            item.put(
                    "date",
                    d != null ? sdf.format(d) : ""
            );

            item.put(
                    "minutes",
                    row[1] != null
                            ? ((Number) row[1]).longValue()
                            : 0
            );

            result.add(item);
        }

        return result;
    }
}
