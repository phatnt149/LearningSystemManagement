/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.ntp.pojo.Lessons;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ntp.pojo.Sections;
import com.ntp.repository.DocumentRepository;
import com.ntp.repository.LessonRepository;
import com.ntp.repository.SectionRepository;
import com.ntp.service.LessonService;
import java.util.List;

/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class LessonServiceImpl implements LessonService {

    @Autowired
    private LessonRepository lessonRepo;
    @Autowired
    private SectionRepository sectionRepo;
    @Autowired
    private DocumentRepository docRepo;

    @Override
    public void save(String name, int sectionId, int documentId) {
        Lessons l = new Lessons();
        l.setName(name);

        Sections s = new Sections();
        s.setId(sectionId);
        l.setSectionId(s);

        l.setDocumentId(docRepo.getById(documentId));

        lessonRepo.save(l);
    }

    @Override
    public Lessons getById(int id) {
        return lessonRepo.getById(id);
    }

    @Override
    public void delete(int id) {
        lessonRepo.delete(id);
    }

    @Override
    public List<Lessons> getBySection(int sectionId) {
        return lessonRepo.getBySection(sectionId);
    }
}
