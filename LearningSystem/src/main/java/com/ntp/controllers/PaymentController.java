/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.service.PaymentsService;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author Lenovo
 */
@Controller
@RequestMapping("/admin/payments")
public class PaymentController {

    @Autowired
    private PaymentsService paymentsService;


    @GetMapping
    public String payments(
            Model model
    ) {

        model.addAttribute(
                "payments",
                paymentsService.getAll()
        );

        return "payments";
    }

    @GetMapping("/{id}/confirm")
    public String confirmPayment(
            @PathVariable("id") int id
    ) {

        paymentsService.confirmPayment(id);

        return "redirect:/admin/payments";
    }

    @GetMapping("/reports")
    public String paymentStats(
            Model model,
            @RequestParam(name = "month", required = false) Integer month,
            @RequestParam(name = "year", required = false) Integer year,
            @RequestParam(name = "quarter", required = false) Integer quarter
    ) {

        model.addAttribute(
                "revenueStats",
                paymentsService.revenueByMonth(
                        month,
                        year,
                        quarter
                )
        );

        return "payment-stats";
    }

    @GetMapping("/reports/excel")
    public void exportExcel(
            HttpServletResponse response,
            @RequestParam(name = "month", required = false) Integer month,
            @RequestParam(name = "year", required = false) Integer year,
            @RequestParam(name = "quarter", required = false) Integer quarter
    ) throws Exception {

        response.setContentType(
                "application/octet-stream"
        );

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=revenue.xlsx"
        );

        List<Object[]> stats
                = paymentsService.revenueByMonth(
                        month,
                        year,
                        quarter
                );

        Workbook workbook
                = new XSSFWorkbook();

        Sheet sheet
                = workbook.createSheet("Revenue");

        Row header
                = sheet.createRow(0);

        header.createCell(0)
                .setCellValue("Month");

        header.createCell(1)
                .setCellValue("Year");

        header.createCell(2)
                .setCellValue("Revenue");

        int rowNum = 1;

        for (Object[] r : stats) {

            Row row
                    = sheet.createRow(rowNum++);

            row.createCell(0)
                    .setCellValue(
                            Integer.parseInt(
                                    r[0].toString()
                            )
                    );

            row.createCell(1)
                    .setCellValue(
                            Integer.parseInt(
                                    r[1].toString()
                            )
                    );

            row.createCell(2)
                    .setCellValue(
                            Double.parseDouble(
                                    r[2].toString()
                            )
                    );
        }

        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
        sheet.autoSizeColumn(2);

        workbook.write(
                response.getOutputStream()
        );

        workbook.close();
    }
}
