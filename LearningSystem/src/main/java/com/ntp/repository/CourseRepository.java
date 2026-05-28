/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Courses;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface CourseRepository {

    List<Courses> getAll();

    Courses getById(int id);

    void save(Courses c);

    void delete(int id);

    List<Courses> searchCourses(String kw, Integer subjectId);
}
