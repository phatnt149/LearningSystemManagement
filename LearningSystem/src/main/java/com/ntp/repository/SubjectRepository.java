/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Courses;
import com.ntp.pojo.Subjects;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface SubjectRepository {

    List<Subjects> getAll();

    Subjects getById(int id);

    Subjects save(Subjects s);

    void delete(int id);

}
