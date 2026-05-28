/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.service.DocumentService;
import com.ntp.service.SubjectService;
import com.ntp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 *
 * @author Lenovo
 */
@Controller
public class HomeController {

    @Autowired
    private UserService userService;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private SubjectService subjectService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("totalUsers", userService.getUsers().size());
        model.addAttribute("totalDocuments", documentService.getDocuments().size());
        model.addAttribute("totalSubjects", subjectService.getAll().size());

        model.addAttribute("totalRevenue", 0);

        model.addAttribute("recentUsers",
                userService.getUsers().stream().limit(5).toList()
        );

        model.addAttribute("recentDocs",
                documentService.getDocuments().stream().limit(5).toList()
        );
        return "index";
    }

    @GetMapping("/admin")
    public String admin(Model model) {

        model.addAttribute("totalUsers", userService.getUsers().size());
        model.addAttribute("totalDocuments", documentService.getDocuments().size());
        model.addAttribute("totalSubjects", subjectService.getAll().size());

        model.addAttribute("totalRevenue", 0);

        model.addAttribute("recentUsers",
                userService.getUsers().stream().limit(5).toList()
        );

        model.addAttribute("recentDocs",
                documentService.getDocuments().stream().limit(5).toList()
        );

        return "dashboard";
    }
}
