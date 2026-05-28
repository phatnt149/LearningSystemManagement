/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.ntp.pojo.*;
import com.ntp.repository.*;
import com.ntp.service.DocumentService;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 *
 * @author Lenovo
 */
@Service
@Transactional
public class DocumentServiceImpl implements DocumentService {

    @Autowired
    private DocumentRepository docRepo;
    @Autowired
    private SubjectRepository subjectRepo;
    @Autowired
    private CategoryRepository categoryRepo;
    @Autowired
    private LevelRepository levelRepo;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private Cloudinary cloudinary;

    @Override
    public List<Documents> getDocuments() {
        return docRepo.getDocuments();
    }

    @Override
    public Documents getById(int id) {
        return docRepo.getById(id);
    }

    @Override
    public void save(Documents d,
            MultipartFile file,
            int subjectId,
            int categoryId,
            int levelId,
            int userId) {

        d.setSubjectId(subjectRepo.getById(subjectId));
        d.setCategoryId(categoryRepo.getById(categoryId));
        d.setLevelId(levelRepo.getById(levelId));
        d.setUploadedBy(userRepo.getUserById(userId));

        // upload file
        if (file != null && !file.isEmpty()) {
            try {
                Map res = cloudinary.uploader().upload(
                        file.getBytes(),
                        ObjectUtils.asMap(
                                "resource_type", "auto",
                                "folder", "learning-system",
                                "use_filename", true,
                                "unique_filename", true,
                                "access_mode", "public"
                        )
                );

                d.setFileUrl(res.get("secure_url").toString());

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            // giữ file cũ khi edit
            if (d.getId() != null) {
                Documents old = docRepo.getById(d.getId());
                d.setFileUrl(old.getFileUrl());
            }
        }

        docRepo.save(d);
    }

    @Override
    public void delete(int id) {
        docRepo.delete(id);
    }

    @Override
    public List<Documents> getBySubject(int subjectId) {
        return docRepo.getBySubject(subjectId);
    }


    @Override
    public List<Documents> filterDocuments(
            String kw,
            Integer subjectId,
            Integer categoryId,
            Integer levelId,
            int page,
            int size
    ) {
        return docRepo.filterDocuments(
                kw,
                subjectId,
                categoryId,
                levelId,
                page,
                size
        );
    }

    @Override
    public long countDocuments(
            String kw,
            Integer subjectId,
            Integer categoryId,
            Integer levelId
    ) {
        return docRepo.countDocuments(
                kw,
                subjectId,
                categoryId,
                levelId
        );
    }
}
