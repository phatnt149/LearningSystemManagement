/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;

import com.ntp.pojo.Lessons;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface LessonService {

    void save(String name, int sectionId, int documentId);

    Lessons getById(int id);

    void delete(int id);

    List<Lessons> getBySection(int sectionId);
}
