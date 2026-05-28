/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;

import java.util.List;
import java.util.Map;

/**
 *
 * @author Lenovo
 */
public interface LecturerAnalyticsService {
    List<Map<String, Object>> getCourseAnalytics(int courseId);
}
