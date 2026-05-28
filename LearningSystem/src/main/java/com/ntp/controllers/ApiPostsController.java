/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;
import com.ntp.pojo.Posts;
import com.ntp.pojo.Users;
import com.ntp.service.PostsService;
import com.ntp.service.UserService;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
/**
 *
 * @author Lenovo
 */
@RestController
@RequestMapping("/api/secure/posts")
@CrossOrigin(origins = "*")
public class ApiPostsController  {

    @Autowired
    private PostsService postsService;

    @Autowired
    private UserService userService;

    @GetMapping(
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> getPosts() {

        try {

            return ResponseEntity.ok(
                    postsService.getPosts()
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Load posts failed!"
            );
        }
    }

    @GetMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> getPostById(
            @PathVariable("id") int id
    ) {

        try {

            Posts p = postsService.getPostById(id);

            if (p == null) {

                return ResponseEntity.badRequest().body(
                        "Post not found!"
                );
            }

            return ResponseEntity.ok(p);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Load post failed!"
            );
        }
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasAnyAuthority('LECTURER','ADMIN','STUDENT')")
    public ResponseEntity<?> createPost(
            @RequestBody Posts post,
            Principal principal
    ) {

        try {

            Users user = userService.getUserByUsername(
                    principal.getName()
            );

            if (user == null) {

                return ResponseEntity.badRequest().body(
                        "User not found!"
                );
            }

            post.setUserId(user);

            postsService.addOrUpdate(post);

            return ResponseEntity.ok(post);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Create post failed!"
            );
        }
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasAnyAuthority('LECTURER','ADMIN','STUDENT')")
    public ResponseEntity<?> updatePost(
            @PathVariable("id") int id,
            @RequestBody Posts post
    ) {

        try {

            Posts p = postsService.getPostById(id);

            if (p == null) {

                return ResponseEntity.badRequest().body(
                        "Post not found!"
                );
            }

            p.setTitle(post.getTitle());
            p.setContent(post.getContent());

            postsService.addOrUpdate(p);

            return ResponseEntity.ok(p);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Update post failed!"
            );
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('LECTURER','ADMIN','STUDENT')")
    public ResponseEntity<?> deletePost(
            @PathVariable("id") int id
    ) {

        try {

            Posts p = postsService.getPostById(id);

            if (p == null) {

                return ResponseEntity.badRequest().body(
                        "Post not found!"
                );
            }

            postsService.deletePost(id);

            return ResponseEntity.ok(
                    "Delete success!"
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Delete failed!"
            );
        }
    }
}
