/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.ntp.repository.SubjectRepository;
import com.ntp.service.SubjectService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ntp.pojo.Subjects;

/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class SubjectServiceImpl implements SubjectService {

    @Autowired
    private SubjectRepository repo;

    @Override
    public List<Subjects> getAll() {
        return repo.getAll();
    }

    @Override
    public Subjects getById(int id) {
        return repo.getById(id);
    }

    @Override
    public void save(Subjects s) {
        repo.save(s);
    }

    @Override
    public void delete(int id) {
        repo.delete(id);
    }
}
