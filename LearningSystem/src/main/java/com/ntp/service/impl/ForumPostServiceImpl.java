/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.ntp.pojo.ForumPosts;
import com.ntp.pojo.Sections;
import com.ntp.pojo.Users;
import com.ntp.repository.ForumPostRepository;
import com.ntp.repository.SectionRepository;
import com.ntp.repository.UserRepository;
import com.ntp.service.ForumPostService;
import java.util.Date;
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
public class ForumPostServiceImpl
        implements ForumPostService {

    @Autowired
    private ForumPostRepository forumPostRepo;

    @Override
    public void save(
            String title,
            String content,
            int sectionId,
            int userId
    ) {

        ForumPosts p = new ForumPosts();

        p.setTitle(title);

        p.setContent(content);

        p.setCreatedDate(new Date());

        Sections s = new Sections();
        s.setId(sectionId);

        Users u = new Users();
        u.setId(userId);

        p.setSectionId(s);

        p.setUserId(u);

        forumPostRepo.save(p);
    }

    @Override
    public List<ForumPosts> getBySection(
            int sectionId
    ) {

        return forumPostRepo.getBySection(
                sectionId
        );
    }

    @Override
    public ForumPosts getById(int id) {

        return forumPostRepo.getById(id);
    }

    @Override
    public void delete(int id) {

        forumPostRepo.delete(id);
    }
}