/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.service.UserService;
import com.ntp.pojo.Users;
import com.ntp.service.RoleService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author admin
 */
@Controller
public class UserController {

    @GetMapping("/admin/login")
    public String loginView() {
        return "login";
    }

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @GetMapping("/admin/users")
    public String list(
            Model model,
            @RequestParam(value = "kw", required = false) String kw) {

        List<Users> users;

        if (kw != null && !kw.trim().isEmpty()) {
            users = userService.searchUsers(kw);
        } else {
            users = userService.getUsers();
        }

        model.addAttribute("users", users);
        model.addAttribute("kw", kw);

        return "users";
    }

    @GetMapping("/admin/users/create")
    public String create(Model model) {
        model.addAttribute("user", new Users());
        model.addAttribute("roles", roleService.getRoles());
        return "user-form";
    }

    @PostMapping(value = "/admin/users/save", consumes = "multipart/form-data")
    public String save(@ModelAttribute("user") Users user,
            @RequestParam("file") MultipartFile file,
            @RequestParam("roleIdParam") int roleId) {

        userService.save(user, file, roleId);
        return "redirect:/admin/users";
    }

    @GetMapping("/admin/users/edit/{id}")
    public String edit(@PathVariable("id") int id, Model model) {
        Users u = userService.getUserById(id);

        if (u == null) {
            return "redirect:/admin/users";
        }
        model.addAttribute("user", userService.getUserById(id));
        model.addAttribute("roles", roleService.getRoles());
        return "user-form";
    }

    @GetMapping("/admin/users/delete/{id}")
    public String delete(@PathVariable("id") int id) {
        userService.delete(id);
        return "redirect:/admin/users";
    }

}
