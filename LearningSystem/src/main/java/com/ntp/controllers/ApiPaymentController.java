/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.Payments;
import com.ntp.pojo.Users;
import com.ntp.service.PaymentsService;
import com.ntp.service.UserService;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author Lenovo
 */
@RestController
@RequestMapping("/api")
@CrossOrigin
public class ApiPaymentController {

    @Autowired
    private PaymentsService paymentsService;

    @Autowired
    private UserService userService;

    @PostMapping(
            value = "/secure/payments",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<?> createPayment(
            Principal principal,
            @RequestParam("courseId") int courseId,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("method") String method,
            @RequestParam("image") MultipartFile image
    ) {

        Users u = userService.getUserByUsername(
                principal.getName()
        );

        paymentsService.createPayment(
                u.getId(),
                courseId,
                amount,
                method,
                image
        );

        return ResponseEntity.ok("Payment created");
    }

    @GetMapping("/admin/payments")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Payments> getPayments() {

        return paymentsService.getAll();
    }

    @PostMapping("/admin/payments/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> confirmPayment(
            @PathVariable("id") int id
    ) {

        paymentsService.confirmPayment(id);

        return ResponseEntity.ok("Payment confirmed");
    }

    @GetMapping("/secure/payments/my")
    public List<Payments> getMyPayments(
            Principal principal
    ) {

        Users u = userService.getUserByUsername(
                principal.getName()
        );

        return paymentsService.getByUser(
                u.getId()
        );
    }
}
