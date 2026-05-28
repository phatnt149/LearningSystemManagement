/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;
import com.ntp.pojo.DocumentViews;
import com.ntp.pojo.Documents;
import com.ntp.pojo.Users;
import com.ntp.repository.DocumentViewRepository;
import com.ntp.service.DocumentService;
import com.ntp.service.DocumentViewService;
import com.ntp.service.UserService;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class DocumentViewServiceImpl
        implements DocumentViewService {

    @Autowired
    private DocumentViewRepository documentViewRepo;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private UserService userService;

    @Override
    public void addView(
            int documentId,
            String username
    ) {

        Documents d = documentService.getById(documentId);

        if (d == null) {
            throw new RuntimeException("Document not found");
        }

        Users u = userService
                .getUserByUsername(username);

        if (u == null) {
            throw new RuntimeException("User not found");
        }

        DocumentViews dv = new DocumentViews();

        dv.setDocumentId(d);

        dv.setUserId(u);

        dv.setViewedAt(new Date());

        documentViewRepo.save(dv);
    }
}
