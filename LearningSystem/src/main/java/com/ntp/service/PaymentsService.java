/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service;

import com.ntp.pojo.Payments;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author Lenovo
 */
public interface PaymentsService {

    void createPayment(
            int userId,
            int courseId,
            BigDecimal amount,
            String method,
            MultipartFile image
    );

    void confirmPayment(int paymentId);

    List<Payments> getAll();

    Payments getById(int id);

    List<Payments> getByUser(int userId);

    List<Object[]> revenueByMonth(
            Integer month,
            Integer year,
            Integer quarter
    );

    BigDecimal totalRevenue();

    Long totalPayments();

    Long totalPaidPayments();

    Long totalPendingPayments();
}
