/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;

import com.ntp.pojo.Levels;
import java.util.List;

/**
 *
 * @author Lenovo
 */

public interface LevelService {

    List<Levels> getAll();

    Levels getById(int id);

    void save(Levels l);

    void delete(int id);
}
