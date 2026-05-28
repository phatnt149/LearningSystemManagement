/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.Levels;
import com.ntp.service.LevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author Lenovo
 */

@Controller
public class LevelController {

    @Autowired
    private LevelService service;

    @GetMapping("/admin/levels")
    public String list(Model model) {
        model.addAttribute("levels", service.getAll());
        return "levels";
    }

    @GetMapping("/admin/levels/create")
    public String create(Model model) {
        model.addAttribute("level", new Levels());
        return "level-form";
    }

    @PostMapping("/admin/levels/save")
    public String save(@ModelAttribute("level") Levels l) {
        service.save(l);
        return "redirect:/admin/levels";
    }

    @GetMapping("/admin/levels/edit/{id}")
    public String edit(@PathVariable("id") int id, Model model) {
        model.addAttribute("level", service.getById(id));
        return "level-form";
    }

    @GetMapping("/admin/levels/delete/{id}")
    public String delete(@PathVariable("id") int id) {
        service.delete(id);
        return "redirect:/admin/levels";
    }
}
