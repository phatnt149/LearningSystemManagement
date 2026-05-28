/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;

import java.util.List;
import com.ntp.pojo.Subjects;
import com.ntp.pojo.Courses;


/**
 *
 * @author Lenovo
 */
public interface SubjectService {

    List<Subjects> getAll();

    Subjects getById(int id);

    void save(Subjects s);

    void delete(int id);
}
