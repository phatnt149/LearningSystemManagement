/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;
import com.ntp.pojo.Posts;
import com.ntp.repository.PostsRepository;
import com.ntp.service.PostsService;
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
public class PostsServiceImpl implements PostsService {

    @Autowired
    private PostsRepository postsRepo;

    @Override
    public List<Posts> getPosts() {
        return postsRepo.getPosts();
    }

    @Override
    public Posts getPostById(int id) {
        return postsRepo.getPostById(id);
    }

    @Override
    public Posts addOrUpdate(Posts post) {
        return postsRepo.addOrUpdate(post);
    }

    @Override
    public void deletePost(int id) {
        postsRepo.deletePost(id);
    }
}