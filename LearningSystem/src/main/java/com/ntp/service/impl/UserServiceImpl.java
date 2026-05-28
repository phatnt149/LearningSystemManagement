/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.ntp.pojo.Roles;
import com.ntp.pojo.Users;
import com.ntp.repository.RoleRepository;
import com.ntp.repository.UserRepository;
import com.ntp.service.UserService;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private RoleRepository roleRepo;

    @Autowired
    private Cloudinary cloudinary;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users u = this.getUserByUsername(username);

        if (u == null) {
            throw new UsernameNotFoundException("User not found");
        }

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + u.getRoleId().getName()));

        return new org.springframework.security.core.userdetails.User(
                u.getUsername(),
                u.getPassword(),
                authorities
        );
    }

    @Override
    public Users getUserByUsername(String username) {
        return userRepo.getUserByUsername(username);
    }

    @Override
    public List<Users> getUsers() {
        return userRepo.getUsers();
    }

    @Override
    public Users getUserById(int id) {
        return userRepo.getUserById(id);
    }

    @Override
    public void save(Users user, MultipartFile file, int roleId) {
        Roles role = roleRepo.getRoleById(roleId);
        user.setRoleId(role);

        if (user.getId() == null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            Users oldUser = userRepo.getUserById(user.getId());
            user.setPassword(oldUser.getPassword());
        }

        if (file != null && !file.isEmpty()) {
            try {
                Map res = cloudinary.uploader().upload(
                        file.getBytes(),
                        ObjectUtils.asMap(
                                "resource_type", "image",
                                "folder", "learning-system",
                                "use_filename", true,
                                "unique_filename", true,
                                "access_mode", "public"
                        )
                );

                user.setAvatar(res.get("secure_url").toString());

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        userRepo.save(user);
    }

    @Override
    public void delete(int id) {
        userRepo.deleteUser(id);
    }

    @Override
    public boolean authenticate(String username, String password) {
        return this.userRepo.authenticate(username, password);
    }

    @Override
    public List<Users> searchUsers(String keyword) {
        return userRepo.searchUsers(keyword);
    }

    @Override
    public List<Users> getLecturers() {
        return userRepo.getLecturers();
    }

    @Override
    public void register(Users user, MultipartFile avatar) {
        Roles role = roleRepo.getRoleById(3);

        user.setRoleId(role);

        user.setPassword(
                passwordEncoder.encode(
                        user.getPassword()
                )
        );

        user.setCreatedAt(new Date());

        if (avatar != null && !avatar.isEmpty()) {

            try {

                Map res = cloudinary.uploader().upload(
                        avatar.getBytes(),
                        ObjectUtils.asMap(
                                "resource_type", "image",
                                "folder", "learning-system",
                                "use_filename", true,
                                "unique_filename", true
                        )
                );

                user.setAvatar(
                        res.get("secure_url").toString()
                );

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        userRepo.save(user);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepo.existsByUsername(username);
    }

    @Override
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        return userRepo.changePassword(
                username,
                oldPassword,
                newPassword
        );
    }
}
