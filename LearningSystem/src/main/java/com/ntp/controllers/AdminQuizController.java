/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.Courses;
import com.ntp.pojo.Questions;
import com.ntp.pojo.Quizzes;
import com.ntp.pojo.Subjects;
import com.ntp.pojo.Users;
import com.ntp.repository.CourseRepository;
import com.ntp.repository.SubjectRepository;
import com.ntp.service.QuizService;
import com.ntp.service.UserService;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author Lenovo
 */
@Controller
@RequestMapping("/admin/quizzes")
public class AdminQuizController {

    @Autowired
    private QuizService quizService;

    @Autowired
    private SubjectRepository subjectRepo;

    @Autowired
    private CourseRepository courseRepo;

    @Autowired
    private UserService userService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("quizzes", quizService.getAll());
        return "admin-quizzes";
    }

    @GetMapping("/add")
    public String addView(Model model) {
        model.addAttribute("quiz", new Quizzes());
        model.addAttribute("subjects", quizService.getSubjects());
        model.addAttribute("courses", quizService.getCourses());
        return "admin-quiz-form";
    }

    @GetMapping("/edit/{id}")
    public String editView(@PathVariable("id") int id, Model model) {
        model.addAttribute("quiz", quizService.getById(id));
        model.addAttribute("subjects", quizService.getSubjects());
        model.addAttribute("courses", quizService.getCourses());
        return "admin-quiz-form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("quiz") Quizzes quiz,
            @RequestParam(value = "subjectIdParam", required = false) Integer subjectId,
            @RequestParam(value = "courseIdParam", required = false) Integer courseId) {

        if (quiz.getId() == null) {
            quiz.setCreatedAt(new Date());

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            String username = auth.getName();

            Users user = userService.getUserByUsername(username);

            quiz.setCreatedBy(user);
        } else {
            Quizzes oldQuiz = quizService.getById(quiz.getId());

            quiz.setCreatedBy(oldQuiz.getCreatedBy());

            quiz.setCreatedAt(oldQuiz.getCreatedAt());

            quiz.setQuestionsSet(oldQuiz.getQuestionsSet());
            quiz.setResultsSet(oldQuiz.getResultsSet());

            quiz.setUpdatedAt(new Date());
        }

        if (quiz.getIsActive() == null) {
            quiz.setIsActive(true);
        }

        if (subjectId != null) {
            quiz.setSubjectId(subjectRepo.getById(subjectId));
        }

        if (courseId != null) {
            quiz.setCourseId(courseRepo.getById(courseId));
        }

        quizService.addOrUpdate(quiz);

        return "redirect:/admin/quizzes";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") int id) {
        quizService.delete(id);
        return "redirect:/admin/quizzes";
    }

    @PostMapping("/{id}/import")
    public String importExcel(@PathVariable("id") int id,
            @RequestParam("file") MultipartFile file) {

        quizService.importQuestions(file, id);
        return "redirect:/admin/quizzes";
    }

    @GetMapping("/{id}/questions/options")
    public String questionOptions(@PathVariable("id") int id, Model model) {
        model.addAttribute("quizId", id);
        return "admin-question-options";
    }

    @GetMapping("/{id}/questions/add")
    public String addQuestionView(@PathVariable("id") int id, Model model) {
        Quizzes quiz = quizService.getById(id);

        model.addAttribute("quizId", id);
        model.addAttribute("limit", quiz.getQuestionLimit());

        return "admin-question-form";
    }

    @PostMapping("/{id}/questions/save")
    public String saveQuestions(
            @PathVariable("id") int quizId,
            @RequestParam("content") List<String> contents,
            @RequestParam("a") List<String> aList,
            @RequestParam("b") List<String> bList,
            @RequestParam("c") List<String> cList,
            @RequestParam("d") List<String> dList,
            @RequestParam("correct") List<Integer> correctList) {

        quizService.addMultipleQuestions(
                quizId, contents, aList, bList, cList, dList, correctList);

        return "redirect:/admin/quizzes";
    }

    @GetMapping("/{id}/questions")
    public String listQuestions(@PathVariable("id") int quizId, Model model) {

        Quizzes quiz = quizService.getById(quizId);

        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", quiz.getQuestionsSet());

        return "admin-question-list";
    }

    @GetMapping("/questions/edit/{id}")
    public String editQuestion(@PathVariable("id") int questionId, Model model) {

        Questions q = quizService.getQuestionById(questionId);

        model.addAttribute("question", q);

        return "admin-question-edit";
    }

    @PostMapping("/questions/update")
    public String updateQuestion(
            @RequestParam("id") int id,
            @RequestParam("content") String content,
            @RequestParam("answers") String[] answers,
            @RequestParam("correct") int correct) {

        quizService.updateQuestion(id, content, answers, correct);

        return "redirect:/admin/quizzes";
    }
}
