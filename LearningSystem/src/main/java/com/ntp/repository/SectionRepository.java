/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Sections;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface SectionRepository {
    List<Sections> getByCourse(int courseId);
    void save(Sections s);
    void delete(int id);
}
