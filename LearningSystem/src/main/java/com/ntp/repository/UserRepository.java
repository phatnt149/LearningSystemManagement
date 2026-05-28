/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Users;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author Lenovo
 */
public interface UserRepository {

    Users getUserByUsername(String username);

    List<Users> getUsers();

    Users getUserById(int id);

    Users save(Users u);

    void deleteUser(int id);

    boolean authenticate(String username, String password);

    List<Users> searchUsers(String keyword);

    List<Users> getLecturers();
    
    boolean existsByUsername(String username);
    
    boolean changePassword(
        String username,
        String oldPassword,
        String newPassword
);
}
