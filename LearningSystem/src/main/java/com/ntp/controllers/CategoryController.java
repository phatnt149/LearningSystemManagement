/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.Categories;
import com.ntp.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author Lenovo
 */
@Controller
public class CategoryController {

    @Autowired
    private CategoryService service;

    @GetMapping("/admin/categories")
    public String list(Model model) {
        model.addAttribute("categories", service.getAll());
        return "categories";
    }

    @GetMapping("/admin/categories/create")
    public String create(Model model) {
        model.addAttribute("category", new Categories());
        return "category-form";
    }

    @PostMapping("/admin/categories/save")
    public String save(@ModelAttribute("category") Categories c) {
        service.save(c);
        return "redirect:/admin/categories";
    }

    @GetMapping("/admin/categories/edit/{id}")
    public String edit(@PathVariable("id") int id, Model model) {
        model.addAttribute("category", service.getById(id));
        return "category-form";
    }

    @GetMapping("/admin/categories/delete/{id}")
    public String delete(@PathVariable("id") int id) {
        service.delete(id);
        return "redirect:/admin/categories";
    }
}
