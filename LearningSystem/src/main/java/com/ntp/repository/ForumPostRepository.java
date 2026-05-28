/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.ForumPosts;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface ForumPostRepository {

    List<ForumPosts> getBySection(int sectionId);

    ForumPosts getById(int id);

    void save(ForumPosts post);

    void delete(int id);
}
