/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.ntp.pojo.LessonComments;
import com.ntp.repository.LessonCommentRepository;
import com.ntp.service.LessonCommentService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author Lenovo
 */

@Service
public class LessonCommentServiceImpl implements LessonCommentService {

    @Autowired
    private LessonCommentRepository lessonCommentRepository;

    @Override
    public List<LessonComments> getCommentsByLesson(int lessonId) {
        return this.lessonCommentRepository.getCommentsByLesson(lessonId);
    }

    @Override
    public LessonComments addComment(LessonComments comment) {
        return this.lessonCommentRepository.addComment(comment);
    }

    @Override
    public void deleteComment(int id) {
        this.lessonCommentRepository.deleteComment(id);
    }
}
