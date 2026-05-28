/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;

/**
 *
 * @author Lenovo
 */
public interface EnrollmentsService {

    long countEnrollments(int courseId);

    void enroll(int userId, int courseId);

    void unenroll(int userId, int courseId);
}
