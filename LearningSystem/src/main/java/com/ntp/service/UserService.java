/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;

import com.ntp.pojo.Users;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author Lenovo
 */
public interface UserService extends org.springframework.security.core.userdetails.UserDetailsService {

    Users getUserByUsername(String username);

    List<Users> getUsers();

    Users getUserById(int id);

    void save(Users user, MultipartFile file, int roleId);

    void delete(int id);

    boolean authenticate(String username, String password);

    List<Users> searchUsers(String keyword);

    List<Users> getLecturers();

    void register(Users user, MultipartFile avatar);

    boolean existsByUsername(String username);

    public boolean changePassword(
            String username,
            String oldPassword,
            String newPassword
    );
}
