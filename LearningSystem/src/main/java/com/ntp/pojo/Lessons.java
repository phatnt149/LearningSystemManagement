/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.pojo;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Set;

/**
 *
 * @author Lenovo
 */
@Entity
@Table(name = "lessons")
public class Lessons implements Serializable {

    /**
     * @return the lessonCommentsSet
     */
    public Set<LessonComments> getLessonCommentsSet() {
        return lessonCommentsSet;
    }

    /**
     * @param lessonCommentsSet the lessonCommentsSet to set
     */
    public void setLessonCommentsSet(Set<LessonComments> lessonCommentsSet) {
        this.lessonCommentsSet = lessonCommentsSet;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @ManyToOne
    @JoinColumn(name = "section_id")
    @JsonBackReference
    private Sections sectionId;

    @ManyToOne
    @JoinColumn(name = "document_id")
    private Documents documentId;

    @OneToMany(mappedBy = "lessonId")
    @JsonIgnore
    private Set<LessonComments> lessonCommentsSet;

    /**
     * @return the id
     */
    public Integer getId() {
        return id;
    }

    /**
     * @param id the id to set
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return the sectionId
     */
    public Sections getSectionId() {
        return sectionId;
    }

    /**
     * @param sectionId the sectionId to set
     */
    public void setSectionId(Sections sectionId) {
        this.sectionId = sectionId;
    }

    /**
     * @return the documentId
     */
    public Documents getDocumentId() {
        return documentId;
    }

    /**
     * @param documentId the documentId to set
     */
    public void setDocumentId(Documents documentId) {
        this.documentId = documentId;
    }
}
