/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.DocumentViews;

/**
 *
 * @author Lenovo
 */

public interface DocumentViewRepository {

    void save(DocumentViews dv);
    
    long countViews(int userId, int courseId);

}
