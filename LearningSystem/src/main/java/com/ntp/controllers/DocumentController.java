/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.Documents;
import com.ntp.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.ntp.pojo.Users;

/**
 *
 * @author Lenovo
 */
@Controller
@RequestMapping("/admin/documents")
public class DocumentController {

    @Autowired
    private DocumentService documentService;
    @Autowired
    private SubjectService subjectService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private LevelService levelService;
    @Autowired
    private UserService userService;

    @GetMapping
    public String list(
            Model model,
            @RequestParam(value = "kw", required = false) String kw) {

        if (kw != null && !kw.trim().isEmpty()) {
            model.addAttribute(
                    "documents",
                    documentService.filterDocuments(
                            kw,
                            null,
                            null,
                            null,
                            1,
                            1000
                    )
            );
        } else {
            model.addAttribute("documents", documentService.getDocuments());
        }

        model.addAttribute("kw", kw);

        return "documents";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("document", new Documents());

        model.addAttribute("subjects", subjectService.getAll());
        model.addAttribute("categories", categoryService.getAll());
        model.addAttribute("levels", levelService.getAll());

        return "document-form";
    }

    @PostMapping(value = "/save", consumes = "multipart/form-data")
    public String save(
            @RequestParam(value = "id", required = false) Integer id,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("type") String type,
            @RequestParam("subjectId") int subjectId,
            @RequestParam("categoryId") int categoryId,
            @RequestParam("levelId") int levelId,
            @RequestParam("file") MultipartFile file
    ) {

        Documents d;

        if (id != null) {
            d = documentService.getById(id); 
        } else {
            d = new Documents(); 
        }
        d.setTitle(title);
        d.setDescription(description);
        d.setType(type);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Users user = userService.getUserByUsername(auth.getName());

        documentService.save(d, file, subjectId, categoryId, levelId, user.getId());

        return "redirect:/admin/documents";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") int id) {
        documentService.delete(id);
        return "redirect:/admin/documents";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable("id") int id, Model model) {
        model.addAttribute("document", documentService.getById(id));

        model.addAttribute("subjects", subjectService.getAll());
        model.addAttribute("categories", categoryService.getAll());
        model.addAttribute("levels", levelService.getAll());

        return "document-form";
    }
}
