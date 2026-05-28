/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.service.LecturerAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Lenovo
 */
@RestController
@RequestMapping("/api/secure/lesson-comments")
@CrossOrigin
public class ApiLecturerAnalyticsController {
    @Autowired
    private LecturerAnalyticsService lecturerAnalyticsService; 

    @GetMapping("/lecturer/courses/{courseId}/analytics")
    public ResponseEntity<?> getAnalytics(
           @PathVariable("courseId") int courseId
    ) {

        return ResponseEntity.ok(
                lecturerAnalyticsService.getCourseAnalytics(courseId)
        );
    }

}
