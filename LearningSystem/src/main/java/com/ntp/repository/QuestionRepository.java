/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Questions;

/**
 *
 * @author Lenovo
 */
public interface QuestionRepository {

    void add(Questions q);
    Questions getById(int id);
    void update(Questions q);
    void delete(int id);
}
