/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.StudySession;
import com.ntp.service.StudySessionService;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author Lenovo
 */
@RestController
@RequestMapping("/api/secure")
@CrossOrigin
public class ApiStudySessionController {

    @Autowired
    private StudySessionService studyService;

    @PostMapping("/study-sessions/start")
    public ResponseEntity<?> startSession(
            @RequestBody Map<String, Integer> body,
            Principal principal) {

        int lessonId = body.get("lessonId");

        StudySession ss = studyService.startSession(
                lessonId,
                principal.getName()
        );

        Map<String, Object> res = new HashMap<>();

        res.put("id", ss.getId());
        res.put("startTime", ss.getStartTime());
        res.put("endTime", ss.getEndTime());
        res.put("durationMinutes", ss.getDurationMinutes());

        return ResponseEntity.ok(res);
    }

    @PostMapping("/study-sessions/end/{id}")
    public ResponseEntity<?> endSession(@PathVariable("id") int id) {

        StudySession ss = studyService.endSession(id);

        Map<String, Object> res = new HashMap<>();

        res.put("id", ss.getId());
        res.put("startTime", ss.getStartTime());
        res.put("endTime", ss.getEndTime());
        res.put("durationMinutes", ss.getDurationMinutes());

        return ResponseEntity.ok(res);
    }

    @GetMapping("/lessons/{id}/progress")
    public ResponseEntity<?> getProgress(
            @PathVariable("id") int lessonId,
            Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        return ResponseEntity.ok(
                studyService.getLessonProgress(
                        lessonId,
                        principal.getName()
                )
        );
    }
}
