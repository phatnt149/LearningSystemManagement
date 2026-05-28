/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.Users;
import com.ntp.service.DashboardService;
import com.ntp.service.UserService;
import java.security.Principal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Lenovo
 */
@RestController
@RequestMapping("/api/secure")
public class ApiDashboardController {

    @Autowired
    private DashboardService dashboardService;
    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(
            Principal principal
    ) {

        Users user = userService.getUserByUsername(
                principal.getName()
        );

        return ResponseEntity.ok(
                dashboardService.getStudentDashboard(user.getId())
        );
    }
}
