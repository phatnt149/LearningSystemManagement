/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;

import java.util.List;
import com.ntp.pojo.Sections;

/**
 *
 * @author Lenovo
 */
public interface SectionService {

    List<Sections> getByCourse(int courseId);

    void save(String name, int courseId);

    void update(Sections s);

    void delete(int id);
}
