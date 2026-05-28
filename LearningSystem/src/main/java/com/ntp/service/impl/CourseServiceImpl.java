/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.ntp.pojo.*;
import com.ntp.repository.*;
import com.ntp.service.CourseService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository courseRepo;

    @Override
    public List<Courses> getAll() {
        return courseRepo.getAll();
    }

    @Override
    public Courses getById(int id) {
        return courseRepo.getById(id);
    }

    @Override
    public void save(Courses c) {
        courseRepo.save(c);
    }

    @Override
    public void delete(int id) {
        courseRepo.delete(id);
    }

    @Override
    public List<Courses> searchCourses(String kw, Integer subjectId) {
        return courseRepo.searchCourses(kw, subjectId);
    }

}
