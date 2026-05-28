/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Posts;
import java.util.List;
/**
 *
 * @author Lenovo
 */
public interface PostsRepository {

    List<Posts> getPosts();

    Posts getPostById(int id);

    Posts addOrUpdate(Posts post);

    void deletePost(int id);
}
