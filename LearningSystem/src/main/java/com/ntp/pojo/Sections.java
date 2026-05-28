/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.pojo;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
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
@Table(name = "sections")
public class Sections implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Courses courseId;

    @OneToMany(mappedBy = "sectionId")
    @JsonBackReference
    private Set<Lessons> lessonsSet;

    @OneToMany(mappedBy = "sectionId")
    @JsonIgnore
    private Set<ForumPosts> forumPostsSet;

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
     * @return the courseId
     */
    public Courses getCourseId() {
        return courseId;
    }

    /**
     * @param courseId the courseId to set
     */
    public void setCourseId(Courses courseId) {
        this.courseId = courseId;
    }

    /**
     * @return the lessonsSet
     */
    public Set<Lessons> getLessonsSet() {
        return lessonsSet;
    }

    /**
     * @param lessonsSet the lessonsSet to set
     */
    public void setLessonsSet(Set<Lessons> lessonsSet) {
        this.lessonsSet = lessonsSet;
    }

    /**
     * @return the forumPostsSet
     */
    public Set<ForumPosts> getForumPostsSet() {
        return forumPostsSet;
    }

    /**
     * @param forumPostsSet the forumPostsSet to set
     */
    public void setForumPostsSet(Set<ForumPosts> forumPostsSet) {
        this.forumPostsSet = forumPostsSet;
    }

}
