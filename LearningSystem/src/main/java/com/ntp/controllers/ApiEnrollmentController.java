/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.service.EnrollmentsService;
import com.ntp.service.UserService;
import com.ntp.repository.EnrollmentsRepository;
import com.ntp.pojo.Users;
import com.ntp.pojo.Enrollments;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Lenovo
 */
@RestController
@RequestMapping("/api/secure/enrollments")
public class ApiEnrollmentController {

    @Autowired
    private EnrollmentsService enrollService;

    @Autowired
    private UserService userService;

    @Autowired
    private EnrollmentsRepository enrollRepo;

    @PostMapping("/enroll")
    public ResponseEntity<?> enroll(
            @RequestParam("courseId") int courseId,
            Authentication auth
    ) {

        try {
            String username = auth.getName();
            Users u = userService.getUserByUsername(username);

            enrollService.enroll(u.getId(), courseId);

            return ResponseEntity.ok("Enroll success");

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/unenroll")
    public ResponseEntity<?> unenroll(
            @RequestParam("courseId") int courseId,
            Authentication auth
    ) {

        try {
            String username = auth.getName();
            Users u = userService.getUserByUsername(username);

            enrollService.unenroll(u.getId(), courseId);

            return ResponseEntity.ok("Unenroll success");

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/my")
    public List<Enrollments> myCourses(Authentication auth) {
        String username = auth.getName();
        Users u = userService.getUserByUsername(username);

        return enrollRepo.getByUser(u.getId());
    }
}