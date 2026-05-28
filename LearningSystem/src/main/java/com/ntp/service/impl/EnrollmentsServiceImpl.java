/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.ntp.repository.EnrollmentsRepository;
import com.ntp.service.EnrollmentsService;
import com.ntp.service.CourseService;
import com.ntp.pojo.Courses;
import com.ntp.pojo.Users;
import com.ntp.pojo.Enrollments;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class EnrollmentsServiceImpl implements EnrollmentsService {

    @Autowired
    private EnrollmentsRepository enrollmentsRepo;

    @Autowired
    private CourseService courseService;

    @Override
    public long countEnrollments(int courseId) {
        return enrollmentsRepo.countByCourse(courseId);
    }

    @Override
    public void enroll(int userId, int courseId) {

        Courses c = courseService.getById(courseId);

        if (c == null) {
            throw new RuntimeException("Course not found");
        }

        if (!Boolean.TRUE.equals(c.getIsOpen())) {
            throw new RuntimeException("Course is not open");
        }

        long current = enrollmentsRepo.countByCourse(courseId);
        if (c.getMaxStudents() != null && c.getMaxStudents() > 0
                && current >= c.getMaxStudents()) {
            throw new RuntimeException("Course is full");
        }

        if (enrollmentsRepo.exists(userId, courseId)) {
            throw new RuntimeException("Already enrolled");
        }

        Enrollments e = new Enrollments();

        Users u = new Users();
        u.setId(userId);

        Courses course = new Courses();
        course.setId(courseId);

        e.setUserId(u);
        e.setCourseId(course);

        enrollmentsRepo.save(e);
    }

    @Override
    public void unenroll(int userId, int courseId) {
        if (!enrollmentsRepo.exists(userId, courseId)) {
            throw new RuntimeException("You are not enrolled in this course");
        }

        enrollmentsRepo.delete(userId, courseId);
    }
}
