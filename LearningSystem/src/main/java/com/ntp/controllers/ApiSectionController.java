/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.Sections;
import com.ntp.pojo.Courses;
import com.ntp.service.SectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 *
 * @author Lenovo
 */
@RestController
@RequestMapping("/api/secure/sections")
public class ApiSectionController {

    @Autowired
    private SectionService service;

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Sections>> getByCourse(@PathVariable("courseId") int courseId) {
        return ResponseEntity.ok(service.getByCourse(courseId));
    }

    @PostMapping
    public ResponseEntity<Sections> create(@RequestBody Sections s) {

        if (s.getName() == null || s.getCourseId() == null) {
            return ResponseEntity.badRequest().build();
        }

        service.save(s.getName(), s.getCourseId().getId());

        return ResponseEntity.ok(s);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Sections> update(@PathVariable("id") int id,
            @RequestBody Sections s) {

        Sections existing = service.getByCourse(s.getCourseId().getId())
                .stream()
                .filter(sec -> sec.getId() == id)
                .findFirst()
                .orElse(null);

        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        existing.setName(s.getName());

        Courses c = new Courses();
        c.setId(s.getCourseId().getId());
        existing.setCourseId(c);

        service.update(existing);

        return ResponseEntity.ok(existing);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id) {

        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
