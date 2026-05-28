/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;

import com.ntp.pojo.Categories;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface CategoryService {

    List<Categories> getAll();

    Categories getById(int id);

    void save(Categories c);

    void delete(int id);
}
