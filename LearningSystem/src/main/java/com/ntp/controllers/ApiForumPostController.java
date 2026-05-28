/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.ForumPosts;
import com.ntp.pojo.Users;

import com.ntp.service.ForumPostService;
import com.ntp.service.UserService;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author Lenovo
 */

@RestController
@RequestMapping("/api/secure/forums")
@CrossOrigin(origins = "*")
public class ApiForumPostController {

    @Autowired
    private ForumPostService forumPostService;

    @Autowired
    private UserService userService;

    @GetMapping("/section/{sectionId}")
    public ResponseEntity<?> getBySection(
            @PathVariable("sectionId") int sectionId
    ) {

        try {

            return ResponseEntity.ok(
                    forumPostService.getBySection(
                            sectionId
                    )
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest()
                    .body("Load forums failed!");
        }
    }

    @PreAuthorize("hasAuthority('LECTURER')")
    @PostMapping
    public ResponseEntity<?> createPost(
            @RequestBody ForumPosts p,
            Principal principal
    ) {

        try {

            Users u
                    = userService.getUserByUsername(
                            principal.getName()
                    );

            forumPostService.save(
                    p.getTitle(),
                    p.getContent(),
                    p.getSectionId().getId(),
                    u.getId()
            );

            return ResponseEntity.ok(
                    "Create forum success!"
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest()
                    .body("Create forum failed!");
        }
    }
    @PreAuthorize("hasAuthority('LECTURER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @PathVariable("id") int id
    ) {

        try {

            forumPostService.delete(id);

            return ResponseEntity.ok(
                    "Delete success!"
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest()
                    .body("Delete failed!");
        }
    }
}
