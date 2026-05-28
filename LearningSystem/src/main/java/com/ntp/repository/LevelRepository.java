/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Levels;
import java.util.List;

/**
 *
 * @author Lenovo
 */

public interface LevelRepository {

    List<Levels> getAll();

    Levels getById(int id);

    Levels save(Levels l);

    void delete(int id);
}
