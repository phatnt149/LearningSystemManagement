/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.Courses;
import com.ntp.pojo.Documents;
import com.ntp.pojo.Lessons;
import com.ntp.pojo.Sections;
import com.ntp.service.LessonService;
import com.ntp.service.SectionService;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author Lenovo
 */
@RestController
@RequestMapping("/api/secure/course-content")
@CrossOrigin(origins = "*")
public class ApiCourseContentController {

    @Autowired
    private SectionService sectionService;

    @Autowired
    private LessonService lessonService;

    @PreAuthorize("hasAnyAuthority('LECTURER','STUDENT')")
    @GetMapping("/sections/course/{courseId}")
    public ResponseEntity<?> getSectionsByCourse(
            @PathVariable("courseId") int courseId
    ) {

        try {

            List<Sections> sections
                    = sectionService.getByCourse(courseId);

            return ResponseEntity.ok(sections);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Load sections failed!"
            );
        }
    }

    @PreAuthorize("hasAuthority('LECTURER')")
    @PostMapping("/sections")
    public ResponseEntity<?> createSection(
            @RequestBody Sections s
    ) {

        try {

            if (s.getName() == null
                    || s.getName().trim().isEmpty()
                    || s.getCourseId() == null) {

                return ResponseEntity.badRequest().body(
                        "Invalid section data!"
                );
            }

            sectionService.save(
                    s.getName(),
                    s.getCourseId().getId()
            );

            return ResponseEntity.ok(s);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Create section failed!"
            );
        }
    }

    @PreAuthorize("hasAuthority('LECTURER')")
    @PutMapping("/sections/{id}")
    public ResponseEntity<?> updateSection(
            @PathVariable("id") int id,
            @RequestBody Sections s
    ) {

        try {

            List<Sections> sections
                    = sectionService.getByCourse(
                            s.getCourseId().getId()
                    );

            Sections existing = sections.stream()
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

            sectionService.update(existing);

            return ResponseEntity.ok(existing);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Update section failed!"
            );
        }
    }

    @PreAuthorize("hasAuthority('LECTURER')")
    @DeleteMapping("/sections/{id}")
    public ResponseEntity<?> deleteSection(
            @PathVariable("id") int id
    ) {

        try {

            sectionService.delete(id);

            return ResponseEntity.ok(
                    "Delete section success!"
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Delete section failed!"
            );
        }
    }

    @PreAuthorize("hasAnyAuthority('LECTURER','STUDENT')")
    @GetMapping("/lessons/section/{sectionId}")
    public ResponseEntity<?> getLessonsBySection(
            @PathVariable("sectionId") int sectionId
    ) {

        try {

            List<Lessons> lessons
                    = lessonService.getBySection(sectionId);

            return ResponseEntity.ok(lessons);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Load lessons failed!"
            );
        }
    }

    @PreAuthorize("hasAnyAuthority('LECTURER','STUDENT')")
    @GetMapping("/lessons/{id}")
    public ResponseEntity<?> getLessonById(
            @PathVariable("id") int id
    ) {

        try {

            Lessons lesson = lessonService.getById(id);

            if (lesson == null) {

                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(lesson);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Load lesson failed!"
            );
        }
    }

    @PreAuthorize("hasAuthority('LECTURER')")
    @PostMapping("/lessons")
    public ResponseEntity<?> createLesson(
            @RequestBody Lessons l
    ) {

        try {

            if (l.getName() == null
                    || l.getName().trim().isEmpty()
                    || l.getSectionId() == null) {

                return ResponseEntity.badRequest().body(
                        "Invalid lesson data!"
                );
            }

            int docId = 0;

            if (l.getDocumentId() != null) {

                docId = l.getDocumentId().getId();
            }

            lessonService.save(
                    l.getName(),
                    l.getSectionId().getId(),
                    docId
            );

            return ResponseEntity.ok(l);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Create lesson failed!"
            );
        }
    }

    @PreAuthorize("hasAuthority('LECTURER')")
    @PutMapping("/lessons/{id}")
    public ResponseEntity<?> updateLesson(
            @PathVariable("id") int id,
            @RequestBody Lessons l
    ) {

        try {

            Lessons existing = lessonService.getById(id);

            if (existing == null) {

                return ResponseEntity.notFound().build();
            }

            existing.setName(l.getName());

            if (l.getSectionId() != null) {

                Courses c = new Courses();

                c.setId(
                        l.getSectionId()
                                .getCourseId()
                                .getId()
                );

                Sections s = new Sections();

                s.setId(l.getSectionId().getId());
                s.setCourseId(c);

                existing.setSectionId(s);
            }

            if (l.getDocumentId() != null) {

                Documents d = new Documents();

                d.setId(l.getDocumentId().getId());

                existing.setDocumentId(d);
            }

            lessonService.save(
                    existing.getName(),
                    existing.getSectionId().getId(),
                    existing.getDocumentId() != null
                    ? existing.getDocumentId().getId()
                    : 0
            );

            return ResponseEntity.ok(existing);

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Update lesson failed!"
            );
        }
    }

    @PreAuthorize("hasAuthority('LECTURER')")
    @DeleteMapping("/lessons/{id}")
    public ResponseEntity<?> deleteLesson(
            @PathVariable("id") int id
    ) {

        try {

            lessonService.delete(id);

            return ResponseEntity.ok(
                    "Delete lesson success!"
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            return ResponseEntity.badRequest().body(
                    "Delete lesson failed!"
            );
        }
    }
}
