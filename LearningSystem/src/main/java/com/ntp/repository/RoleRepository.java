/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Roles;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface RoleRepository {

    List<Roles> getRoles();
    Roles getRoleById(int id);
}
