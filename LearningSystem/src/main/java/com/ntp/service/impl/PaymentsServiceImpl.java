/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.ntp.pojo.Courses;
import com.ntp.pojo.Payments;
import com.ntp.pojo.Users;
import com.ntp.repository.CourseRepository;
import com.ntp.repository.PaymentsRepository;
import com.ntp.repository.UserRepository;
import com.ntp.service.EnrollmentsService;
import com.ntp.service.PaymentsService;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class PaymentsServiceImpl implements PaymentsService {

    @Autowired
    private PaymentsRepository paymentsRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private CourseRepository courseRepo;

    @Autowired
    private EnrollmentsService enrollmentsService;

    @Autowired
    private Cloudinary cloudinary;

    @Override
    public void createPayment(
            int userId,
            int courseId,
            BigDecimal amount,
            String method,
            MultipartFile image
    ) {

        Users user = userRepo.getUserById(userId);

        Courses course = courseRepo.getById(courseId);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        if (course == null) {
            throw new RuntimeException("Course not found");
        }

        Payments p = new Payments();

        p.setUserId(user);

        p.setCourseId(course);

        p.setAmount(amount);

        p.setMethod(method);

        p.setStatus("PENDING");

        p.setCreatedAt(new Date());

        if (image != null && !image.isEmpty()) {

            try {

                Map res = cloudinary.uploader().upload(
                        image.getBytes(),
                        ObjectUtils.asMap(
                                "resource_type", "image",
                                "folder", "learning-system/payments"
                        )
                );

                p.setPaymentImage(
                        res.get("secure_url").toString()
                );

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        paymentsRepo.save(p);
    }

    @Override
    public void confirmPayment(int paymentId) {

        Payments p = paymentsRepo.getById(paymentId);

        if (p == null) {
            throw new RuntimeException("Payment not found");
        }

        if ("PAID".equals(p.getStatus())) {
            throw new RuntimeException("Already confirmed");
        }

        p.setStatus("PAID");

        paymentsRepo.save(p);

        enrollmentsService.enroll(
                p.getUserId().getId(),
                p.getCourseId().getId()
        );
    }

    @Override
    public List<Payments> getAll() {
        return paymentsRepo.getAll();
    }

    @Override
    public Payments getById(int id) {
        return paymentsRepo.getById(id);
    }

    @Override
    public List<Payments> getByUser(int userId) {
        return paymentsRepo.getByUser(userId);
    }

    @Override
    public List<Object[]> revenueByMonth(
            Integer month,
            Integer year,
            Integer quarter
    ) {

        return paymentsRepo.revenueByMonth(
                month,
                year,
                quarter
        );
    }

    @Override
    public BigDecimal totalRevenue() {
        return paymentsRepo.totalRevenue();
    }

    @Override
    public Long totalPayments() {
        return paymentsRepo.totalPayments();
    }

    @Override
    public Long totalPaidPayments() {
        return paymentsRepo.totalPaidPayments();
    }

    @Override
    public Long totalPendingPayments() {
        return paymentsRepo.totalPendingPayments();
    }

}
