/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.pojo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Set;

/**
 *
 * @author Lenovo
 */
@Entity
@Table(name = "courses")
@XmlRootElement
@JsonIgnoreProperties({
    "hibernateLazyInitializer",
    "handler",
    "enrollmentsSet",
    "quizzesSet"
})
@NamedQueries({
    @NamedQuery(name = "Courses.findAll", query = "SELECT c FROM Courses c"),
    @NamedQuery(name = "Courses.findById", query = "SELECT c FROM Courses c WHERE c.id = :id"),
    @NamedQuery(name = "Courses.findByName", query = "SELECT c FROM Courses c WHERE c.name = :name")})
public class Courses implements Serializable {

    /**
     * @return the isOpen
     */
    public Boolean getIsOpen() {
        return isOpen;
    }

    /**
     * @param isOpen the isOpen to set
     */
    public void setIsOpen(Boolean isOpen) {
        this.isOpen = isOpen;
    }

    /**
     * @return the price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * @param price the price to set
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;
    @Size(max = 255)
    @Column(name = "name")
    private String name;
    @JoinColumn(name = "subject_id", referencedColumnName = "id")
    @ManyToOne
    @JsonIgnoreProperties({"coursesSet", "quizzesSet", "documentsSet"})
    private Subjects subjectId;
    @JoinColumn(name = "lecturer_id", referencedColumnName = "id")
    @ManyToOne
    @JsonIgnoreProperties({
        "coursesSet",
        "commentsSet",
        "notesSet",
        "documentsSet",
        "paymentsSet",
        "postCommentsSet",
        "postsSet",
        "recommendationsSet",
        "enrollmentsSet",
        "documentViewsSet",
        "quizzesSet",
        "resultsSet",
        "userAnswersSet",
        "password"
    })
    private Users lecturerId;
    @OneToMany(mappedBy = "courseId")
    @JsonIgnore
    @XmlTransient
    private Set<Enrollments> enrollmentsSet;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "start_date")
    private Date startDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "end_date")
    private Date endDate;

    @Column(name = "is_open")
    private Boolean isOpen;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "max_students")
    private Integer maxStudents = 0;

    @OneToMany(mappedBy = "courseId")
    @JsonIgnore
    @XmlTransient
    private Set<Quizzes> quizzesSet;

    public Courses() {
    }

    public Courses(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Subjects getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Subjects subjectId) {
        this.subjectId = subjectId;
    }

    public Users getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(Users lecturerId) {
        this.lecturerId = lecturerId;
    }

    @JsonIgnore
    @XmlTransient
    public Set<Enrollments> getEnrollmentsSet() {
        return enrollmentsSet;
    }

    public void setEnrollmentsSet(Set<Enrollments> enrollmentsSet) {
        this.enrollmentsSet = enrollmentsSet;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Courses)) {
            return false;
        }
        Courses other = (Courses) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.ntp.pojo.Courses[ id=" + id + " ]";
    }

    /**
     * @return the startDate
     */
    public Date getStartDate() {
        return startDate;
    }

    /**
     * @param startDate the startDate to set
     */
    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    /**
     * @return the endDate
     */
    public Date getEndDate() {
        return endDate;
    }

    /**
     * @param endDate the endDate to set
     */
    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    /**
     * @return the maxStudents
     */
    public Integer getMaxStudents() {
        return maxStudents;
    }

    /**
     * @param maxStudents the maxStudents to set
     */
    public void setMaxStudents(Integer maxStudents) {
        this.maxStudents = maxStudents;
    }

    /**
     * @return the quizzesSet
     */
    @JsonIgnore
    @XmlTransient
    public Set<Quizzes> getQuizzesSet() {
        return quizzesSet;
    }

    /**
     * @param quizzesSet the quizzesSet to set
     */
    public void setQuizzesSet(Set<Quizzes> quizzesSet) {
        this.quizzesSet = quizzesSet;
    }

}
