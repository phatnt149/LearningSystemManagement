/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.repository;

import com.ntp.pojo.Documents;
import java.util.List;

/**
 *
 * @author Lenovo
 */
public interface DocumentRepository {

    List<Documents> getDocuments();

    Documents getById(int id);

    void save(Documents d);

    void delete(int id);

    List<Documents> getBySubject(int subjectId);

    List<Documents> filterDocuments(
            String kw,
            Integer subjectId,
            Integer categoryId,
            Integer levelId,
            int page,
            int size
    );

    long countDocuments(
            String kw,
            Integer subjectId,
            Integer categoryId,
            Integer levelId
    );
}
