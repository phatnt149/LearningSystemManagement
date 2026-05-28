package com.ntp.pojo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlTransient;
import java.io.Serializable;
import java.util.Date;
import java.util.Set;

@Entity
@Table(name = "users")
@JsonIgnoreProperties({
    "hibernateLazyInitializer",
    "handler",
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
    "userAnswersSet"
})
@NamedQueries({
    @NamedQuery(name = "Users.findAll", query = "SELECT u FROM Users u"),
    @NamedQuery(name = "Users.findById", query = "SELECT u FROM Users u WHERE u.id = :id"),
    @NamedQuery(name = "Users.findByUsername", query = "SELECT u FROM Users u WHERE u.username = :username"),
    @NamedQuery(name = "Users.findByPassword", query = "SELECT u FROM Users u WHERE u.password = :password"),
    @NamedQuery(name = "Users.findByEmail", query = "SELECT u FROM Users u WHERE u.email = :email"),
    @NamedQuery(name = "Users.findByFullName", query = "SELECT u FROM Users u WHERE u.fullName = :fullName"),
    @NamedQuery(name = "Users.findByCreatedAt", query = "SELECT u FROM Users u WHERE u.createdAt = :createdAt")
})
public class Users implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "username")
    private String username;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 255)
    @Column(name = "password")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @Size(max = 150)
    @Column(name = "email")
    private String email;

    @Size(max = 150)
    @Column(name = "full_name")
    private String fullName;

    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @Column(name = "avatar")
    private String avatar;

    @OneToMany(mappedBy = "lecturerId")
    @JsonIgnore
    @XmlTransient
    private Set<Courses> coursesSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    @XmlTransient
    private Set<Comments> commentsSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    @XmlTransient
    private Set<Notes> notesSet;

    @OneToMany(mappedBy = "uploadedBy")
    @JsonIgnore
    @XmlTransient
    private Set<Documents> documentsSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    @XmlTransient
    private Set<Payments> paymentsSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    @XmlTransient
    private Set<PostComments> postCommentsSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    @XmlTransient
    private Set<Posts> postsSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    @XmlTransient
    private Set<Recommendations> recommendationsSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    @XmlTransient
    private Set<Enrollments> enrollmentsSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    @XmlTransient
    private Set<DocumentViews> documentViewsSet;

    @OneToMany(mappedBy = "createdBy")
    @JsonIgnore
    @XmlTransient
    private Set<Quizzes> quizzesSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    @XmlTransient
    private Set<Results> resultsSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    @XmlTransient
    private Set<UserAnswers> userAnswersSet;

    @JoinColumn(name = "role_id", referencedColumnName = "id")
    @ManyToOne(fetch = FetchType.EAGER)
    @JsonIgnoreProperties({"usersSet"})
    private Roles roleId;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    private Set<LessonComments> lessonCommentsSet;

    public Users() {
    }

    public Users(Integer id) {
        this.id = id;
    }

    public Users(Integer id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @JsonIgnore
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Roles getRoleId() {
        return roleId;
    }

    public void setRoleId(Roles roleId) {
        this.roleId = roleId;
    }

    @JsonIgnore
    @XmlTransient
    public Set<Courses> getCoursesSet() {
        return coursesSet;
    }

    public void setCoursesSet(Set<Courses> coursesSet) {
        this.coursesSet = coursesSet;
    }

    @JsonIgnore
    @XmlTransient
    public Set<Comments> getCommentsSet() {
        return commentsSet;
    }

    public void setCommentsSet(Set<Comments> commentsSet) {
        this.commentsSet = commentsSet;
    }

    @JsonIgnore
    @XmlTransient
    public Set<Notes> getNotesSet() {
        return notesSet;
    }

    public void setNotesSet(Set<Notes> notesSet) {
        this.notesSet = notesSet;
    }

    @JsonIgnore
    @XmlTransient
    public Set<Documents> getDocumentsSet() {
        return documentsSet;
    }

    public void setDocumentsSet(Set<Documents> documentsSet) {
        this.documentsSet = documentsSet;
    }

    @JsonIgnore
    @XmlTransient
    public Set<Payments> getPaymentsSet() {
        return paymentsSet;
    }

    public void setPaymentsSet(Set<Payments> paymentsSet) {
        this.paymentsSet = paymentsSet;
    }

    @JsonIgnore
    @XmlTransient
    public Set<PostComments> getPostCommentsSet() {
        return postCommentsSet;
    }

    public void setPostCommentsSet(Set<PostComments> postCommentsSet) {
        this.postCommentsSet = postCommentsSet;
    }

    @JsonIgnore
    @XmlTransient
    public Set<Posts> getPostsSet() {
        return postsSet;
    }

    public void setPostsSet(Set<Posts> postsSet) {
        this.postsSet = postsSet;
    }

    @JsonIgnore
    @XmlTransient
    public Set<Recommendations> getRecommendationsSet() {
        return recommendationsSet;
    }

    public void setRecommendationsSet(Set<Recommendations> recommendationsSet) {
        this.recommendationsSet = recommendationsSet;
    }

    @JsonIgnore
    @XmlTransient
    public Set<Enrollments> getEnrollmentsSet() {
        return enrollmentsSet;
    }

    public void setEnrollmentsSet(Set<Enrollments> enrollmentsSet) {
        this.enrollmentsSet = enrollmentsSet;
    }

    @JsonIgnore
    @XmlTransient
    public Set<DocumentViews> getDocumentViewsSet() {
        return documentViewsSet;
    }

    public void setDocumentViewsSet(Set<DocumentViews> documentViewsSet) {
        this.documentViewsSet = documentViewsSet;
    }

    @JsonIgnore
    @XmlTransient
    public Set<Quizzes> getQuizzesSet() {
        return quizzesSet;
    }

    public void setQuizzesSet(Set<Quizzes> quizzesSet) {
        this.quizzesSet = quizzesSet;
    }

    @JsonIgnore
    @XmlTransient
    public Set<Results> getResultsSet() {
        return resultsSet;
    }

    public void setResultsSet(Set<Results> resultsSet) {
        this.resultsSet = resultsSet;
    }

    @JsonIgnore
    @XmlTransient
    public Set<UserAnswers> getUserAnswersSet() {
        return userAnswersSet;
    }

    public void setUserAnswersSet(Set<UserAnswers> userAnswersSet) {
        this.userAnswersSet = userAnswersSet;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Users)) {
            return false;
        }

        Users other = (Users) object;

        return !((this.id == null && other.id != null)
                || (this.id != null && !this.id.equals(other.id)));
    }

    @Override
    public String toString() {
        return "com.ntp.pojo.Users[ id=" + id + " ]";
    }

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
}
