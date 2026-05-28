/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Lessons;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface LessonRepository {

    void save(Lessons l);

    Lessons getById(int id);

    void delete(int id);

    List<Lessons> getBySection(int sectionId);
}
