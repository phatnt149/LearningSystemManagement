/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ntp.pojo.Sections;
import com.ntp.repository.CourseRepository;
import com.ntp.repository.SectionRepository;
import com.ntp.service.SectionService;

/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class SectionServiceImpl implements SectionService {

    @Autowired
    private SectionRepository sectionRepo;
    @Autowired
    private CourseRepository courseRepo;

    @Override
    public List<Sections> getByCourse(int courseId) {
        return sectionRepo.getByCourse(courseId);
    }

    @Override
    public void save(String name, int courseId) {
        Sections s = new Sections();
        s.setName(name);
        s.setCourseId(courseRepo.getById(courseId));
        sectionRepo.save(s);
    }

    @Override
    public void update(Sections s) {
        sectionRepo.save(s);
    }

    @Override
    public void delete(int id) {
        sectionRepo.delete(id);
    }
}
