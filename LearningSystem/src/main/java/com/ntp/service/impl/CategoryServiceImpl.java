/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.ntp.pojo.Categories;
import com.ntp.repository.CategoryRepository;
import com.ntp.service.CategoryService;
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
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository repo;

    @Override
    public List<Categories> getAll() {
        return repo.getAll();
    }

    @Override
    public Categories getById(int id) {
        return repo.getById(id);
    }

    @Override
    public void save(Categories c) {
        repo.save(c);
    }

    @Override
    public void delete(int id) {
        repo.delete(id);
    }
}
