/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Payments;
import java.math.BigDecimal;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface PaymentsRepository {

    void save(Payments p);

    Payments getById(int id);

    List<Payments> getAll();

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
