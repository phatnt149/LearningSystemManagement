/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.ntp.pojo.Levels;
import com.ntp.repository.LevelRepository;
import com.ntp.service.LevelService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class LevelServiceImpl implements LevelService {

    @Autowired
    private LevelRepository repo;

    @Override
    public List<Levels> getAll() {
        return repo.getAll();
    }

    @Override
    public Levels getById(int id) {
        return repo.getById(id);
    }

    @Override
    public void save(Levels l) {
        repo.save(l);
    }

    @Override
    public void delete(int id) {
        repo.delete(id);
    }
}
