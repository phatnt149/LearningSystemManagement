/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.Users;
import com.ntp.service.UserService;
import com.ntp.utils.JwtUtils;
import java.security.Principal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

/**
 *
 * @author huu-thanhduong
 */
@RestController
@RequestMapping("/api")
public class ApiUserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Users u) {

        if (this.userService.authenticate(u.getUsername(), u.getPassword())) {
            try {
                Users user = userService.getUserByUsername(u.getUsername());

                String role = user.getRoleId().getName();

                String token = JwtUtils.generateToken(user.getUsername(), role);
                Map<String, Object> res = new HashMap<>();
                res.put("token", token);
                res.put("username", user.getUsername());
                res.put("role", role);

                return ResponseEntity.ok(res);
            } catch (Exception e) {
                return ResponseEntity.status(500).body("Lỗi khi tạo JWT");
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Sai thông tin đăng nhập");
    }

    @RequestMapping("/secure/profile")
    @ResponseBody
    public ResponseEntity<?> getProfile(Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Unauthorized");
        }

        Users user = this.userService
                .getUserByUsername(principal.getName());

        return ResponseEntity.ok(user);
    }

    @PostMapping(
            value = "/register",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> register(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("email") String email,
            @RequestParam("fullName") String fullName,
            @RequestParam(
                    value = "avatar",
                    required = false
            ) MultipartFile avatar
    ) {

        try {

            if (userService.existsByUsername(username)) {

                return ResponseEntity.badRequest().body(
                        "Tên đăng nhập đã tồn tại"
                );
            }

            Users user = new Users();

            user.setUsername(username);
            user.setPassword(password);
            user.setEmail(email);
            user.setFullName(fullName);

            userService.register(user, avatar);

            return ResponseEntity.ok(
                    "Đăng ký thành công"
            );

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi server");
        }
    }

    @PostMapping("/secure/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody Map<String, String> body,
            Principal principal
    ) {

        if (principal == null) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Unauthorized");
        }

        String oldPassword = body.get("oldPassword");

        String newPassword = body.get("newPassword");

        if (oldPassword == null || newPassword == null
                || oldPassword.isEmpty()
                || newPassword.isEmpty()) {

            return ResponseEntity
                    .badRequest()
                    .body("Thiếu mật khẩu");
        }

        boolean success
                = userService.changePassword(
                        principal.getName(),
                        oldPassword,
                        newPassword
                );

        if (!success) {

            return ResponseEntity
                    .badRequest()
                    .body("Mật khẩu cũ không đúng");
        }

        return ResponseEntity.ok(
                "Đổi mật khẩu thành công"
        );
    }
}
