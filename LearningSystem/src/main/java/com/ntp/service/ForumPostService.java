/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;

import java.util.List;
import com.ntp.pojo.ForumPosts;

/**
 *
 * @author Lenovo
 */
public interface ForumPostService {

    List<ForumPosts> getBySection(int sectionId);

    ForumPosts getById(int id);

    void save(
            String title,
            String content,
            int sectionId,
            int userId
    );

    void delete(int id);
}
