/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.LessonComments;
import com.ntp.pojo.Lessons;
import com.ntp.pojo.Users;
import com.ntp.service.LessonCommentService;
import com.ntp.service.LessonService;
import com.ntp.service.UserService;
import java.security.Principal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author Lenovo
 */
@RestController
@RequestMapping("/api/secure/lesson-comments")
@CrossOrigin
public class ApiLessonCommentController {

    @Autowired
    private LessonCommentService lessonCommentService;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private UserService userService;

    @GetMapping("/lesson/{lessonId}")
    public List<LessonComments> getCommentsByLesson(
            @PathVariable(value = "lessonId") int lessonId
    ) {

        return this.lessonCommentService.getCommentsByLesson(lessonId);
    }

    @DeleteMapping("/{commentId}")
    public void deleteComment(
            @PathVariable(value = "commentId") int commentId
    ) {
        this.lessonCommentService.deleteComment(commentId);
    }

    @PostMapping("")
    public LessonComments addComment(
            @RequestBody Map<String, String> params,
            Principal principal
    ) {

        try {

            Users user = this.userService.getUserByUsername(
                    principal.getName()
            );

            int lessonId = Integer.parseInt(
                    params.get("lessonId")
            );

            Lessons lesson = this.lessonService.getById(lessonId);

            LessonComments c = new LessonComments();

            c.setContent(params.get("content"));

            c.setCreatedAt(new Date());

            c.setLessonId(lesson);

            c.setUserId(user);

            if (params.get("parentId") != null
                    && !params.get("parentId").isEmpty()) {

                LessonComments parent = new LessonComments();

                parent.setId(
                        Integer.valueOf(params.get("parentId"))
                );

                c.setParentId(parent);
            }

            return this.lessonCommentService.addComment(c);

        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
