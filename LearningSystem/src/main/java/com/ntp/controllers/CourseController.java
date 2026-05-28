/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.ntp.pojo.Courses;
import com.ntp.pojo.Sections;
import com.ntp.pojo.Users;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 *
 * @author Lenovo
 */
@Controller
@RequestMapping("/admin/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;
    @Autowired
    private SubjectService subjectService;
    @Autowired
    private SectionService sectionService;
    @Autowired
    private DocumentService documentService;
    @Autowired
    private LessonService lessonService;
    @Autowired
    private UserService userService;
    @Autowired
    private EnrollmentsService enrollmentsService;

    @GetMapping
    public String list(
            Model model,
            @RequestParam(value = "kw", required = false) String kw,
            @RequestParam(value = "subjectId", required = false) Integer subjectId) {

        List<Courses> courses;

        if ((kw != null && !kw.trim().isEmpty()) || subjectId != null) {
            courses = courseService.searchCourses(kw, subjectId);
        } else {
            courses = courseService.getAll();
        }

        model.addAttribute("courses", courses);

        Map<Integer, Long> enrollmentCounts = new HashMap<>();
        for (Courses c : courses) {
            enrollmentCounts.put(c.getId(),
                    enrollmentsService.countEnrollments(c.getId()));
        }

        model.addAttribute("enrollmentCounts", enrollmentCounts);

        model.addAttribute("kw", kw);
        model.addAttribute("subjectId", subjectId);
        model.addAttribute("subjects", subjectService.getAll());

        return "course-list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("course", new Courses());
        model.addAttribute("subjects", subjectService.getAll());
        model.addAttribute("lecturers", userService.getLecturers());
        return "course-form";
    }

    @PostMapping("/save")
    public String save(
            @RequestParam(value = "id", required = false) Integer id,
            @RequestParam("name") String name,
            @RequestParam("subjectId") int subjectId,
            @RequestParam("startDate") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") Date startDate,
            @RequestParam("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") Date endDate,
            @RequestParam(value = "lecturerId", required = false) Integer lecturerId,
            @RequestParam(value = "isOpen", required = false) Boolean isOpen,
            @RequestParam(value = "price", required = false) BigDecimal price,
            @RequestParam(value = "maxStudents", required = false) Integer maxStudents) {

        Courses c;

        if (id != null) {
            c = courseService.getById(id);
        } else {
            c = new Courses();
        }

        c.setName(name);
        c.setSubjectId(subjectService.getById(subjectId));
        c.setStartDate(startDate);
        c.setEndDate(endDate);
        c.setIsOpen(isOpen != null ? isOpen : false);
        c.setPrice(price != null ? price : BigDecimal.ZERO);
        c.setMaxStudents(maxStudents != null ? maxStudents : 50);
        Users lecturer;

        if (lecturerId != null) {
            lecturer = userService.getUserById(lecturerId);

            if (!lecturer.getRoleId().getName().equals("LECTURER")) {
                throw new RuntimeException("Invalid lecturer");
            }

        } else {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            lecturer = userService.getUserByUsername(auth.getName());
        }

        c.setLecturerId(lecturer);
        courseService.save(c);

        return "redirect:/admin/courses";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") int id) {
        courseService.delete(id);
        return "redirect:/admin/courses";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") int id, Model model) {
        model.addAttribute("course", courseService.getById(id));
        model.addAttribute("subjects", subjectService.getAll());
        model.addAttribute("lecturers", userService.getLecturers());
        return "course-form";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") int id, Model model) {

        Courses course = courseService.getById(id);

        model.addAttribute("course", course);
        model.addAttribute("sections", sectionService.getByCourse(id));

        model.addAttribute("documents",
                documentService.getBySubject(course.getSubjectId().getId())
        );

        return "course-detail";
    }

    @PostMapping("/section/add")
    public String addSection(
            @RequestParam("name") String name,
            @RequestParam("courseId") int courseId) {

        sectionService.save(name, courseId);
        return "redirect:/admin/courses/" + courseId;
    }

    @PostMapping("/section/update")
    public String updateSection(
            @RequestParam("id") int id,
            @RequestParam("name") String name,
            @RequestParam("courseId") int courseId) {

        Sections s = new Sections();
        s.setId(id);
        s.setName(name);

        Courses c = new Courses();
        c.setId(courseId);
        s.setCourseId(c);

        sectionService.update(s);

        return "redirect:/admin/courses/" + courseId;
    }

    @GetMapping("/section/delete/{id}")
    public String deleteSection(
            @PathVariable("id") int id,
            @RequestParam("courseId") int courseId) {

        sectionService.delete(id);
        return "redirect:/admin/courses/" + courseId;
    }

    @PostMapping("/lesson/add")
    public String addLesson(
            @RequestParam("name") String name,
            @RequestParam("sectionId") int sectionId,
            @RequestParam("documentId") int documentId,
            @RequestParam("courseId") int courseId) {

        lessonService.save(name, sectionId, documentId);
        return "redirect:/admin/courses/" + courseId;
    }
}
