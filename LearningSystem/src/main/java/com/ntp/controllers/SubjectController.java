/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.service.SubjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import com.ntp.pojo.Subjects;
/**
 *
 * @author Lenovo
 */
@Controller
public class SubjectController {

    @Autowired
    private SubjectService service;

    @GetMapping("/admin/subjects")
    public String list(Model model) {
        model.addAttribute("subjects", service.getAll());
        return "subjects";
    }

    @GetMapping("/admin/subjects/create")
    public String create(Model model) {
        model.addAttribute("subject", new Subjects());
        return "subject-form";
    }

    @PostMapping("/admin/subjects/save")
    public String save(@ModelAttribute("subject") Subjects s) {
        service.save(s);
        return "redirect:/admin/subjects";
    }

    @GetMapping("/admin/subjects/edit/{id}")
    public String edit(@PathVariable("id") int id, Model model) {
        model.addAttribute("subject", service.getById(id));
        return "subject-form";
    }

    @GetMapping("/admin/subjects/delete/{id}")
    public String delete(@PathVariable("id") int id) {
        service.delete(id);
        return "redirect:/admin/subjects";
    }
}
