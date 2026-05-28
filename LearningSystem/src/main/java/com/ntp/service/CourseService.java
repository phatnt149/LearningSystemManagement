/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;

import java.util.List;
import com.ntp.pojo.Courses;

/**
 *
 * @author Lenovo
 */
public interface CourseService {

    List<Courses> getAll();

    Courses getById(int id);

    void save(Courses c);

    void delete(int id);

    List<Courses> searchCourses(String kw, Integer subjectId);
}
