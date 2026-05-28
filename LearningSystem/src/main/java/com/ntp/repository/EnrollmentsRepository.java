/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Enrollments;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface EnrollmentsRepository {

    long countByCourse(int courseId);

    void save(Enrollments e);

    boolean exists(int userId, int courseId);

    void delete(int userId, int courseId);
    
    List<Enrollments> getByUser(int userId);
    
    List<Enrollments> getByCourse(int courseId);
}
