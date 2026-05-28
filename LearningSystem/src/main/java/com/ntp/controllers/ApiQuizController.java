/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ntp.controllers;

import com.ntp.pojo.Answers;
import com.ntp.pojo.Questions;
import com.ntp.pojo.Quizzes;
import com.ntp.pojo.Results;
import com.ntp.pojo.UserAnswers;
import com.ntp.pojo.Users;
import com.ntp.service.QuizService;
import com.ntp.service.UserService;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Lenovo
 */
@RestController
@RequestMapping("/api/secure/quizzes")
public class ApiQuizController {

    @Autowired
    private QuizService quizService;

    @Autowired
    private UserService userService;

    @PostMapping("/create")
    public ResponseEntity<?> createExam(
            @RequestBody Quizzes quiz,
            Authentication auth
    ) {

        try {

            String username = auth.getName();

            Users u = userService.getUserByUsername(username);

            if (!"LECTURER".equals(u.getRoleId().getName())) {
                return ResponseEntity
                        .badRequest()
                        .body("Only lecturer can create exam");
            }

            quiz.setCreatedBy(u);

            quiz.setCreatedAt(new Date());

            quiz.setType("EXAM");

            if (quiz.getIsActive() == null) {
                quiz.setIsActive(true);
            }

            quizService.addOrUpdate(quiz);

            Map<String, Object> res = new HashMap<>();

            res.put("id", quiz.getId());
            res.put("title", quiz.getTitle());
            res.put("duration", quiz.getDuration());
            res.put("questionLimit", quiz.getQuestionLimit());
            res.put("type", quiz.getType());
            res.put("startTime", quiz.getStartTime());
            res.put("endTime", quiz.getEndTime());
            res.put("isActive", quiz.getIsActive());

            if (quiz.getCourseId() != null) {
                Map<String, Object> course = new HashMap<>();

                course.put("id", quiz.getCourseId().getId());
                course.put("name", quiz.getCourseId().getName());

                res.put("course", course);
            }

            return ResponseEntity.ok(res);

        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @PostMapping("/{quizId}/questions")
    public ResponseEntity<?> addQuestion(
            @PathVariable("quizId") int quizId,
            @RequestBody Map<String, Object> req,
            Authentication auth
    ) {

        try {

            String username = auth.getName();

            Users u = userService.getUserByUsername(username);

            if (!"LECTURER".equals(u.getRoleId().getName())) {
                return ResponseEntity
                        .badRequest()
                        .body("Only lecturer can add questions");
            }

            String content = (String) req.get("content");

            List<String> answers
                    = (List<String>) req.get("answers");

            Integer correctIndex
                    = (Integer) req.get("correctIndex");

            quizService.addQuestionApi(
                    quizId,
                    content,
                    answers,
                    correctIndex
            );

            return ResponseEntity.ok(
                    "Add question success"
            );

        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @GetMapping("")
    public ResponseEntity<?> getAllExams(Authentication auth) {

        try {

            String username = auth.getName();

            Users user = userService.getUserByUsername(username);

            List<Quizzes> quizzes = quizService.getAll();

            List<Map<String, Object>> res = new ArrayList<>();

            Date now = new Date();

            for (Quizzes q : quizzes) {

                if (!"EXAM".equals(q.getType())) {
                    continue;
                }

                if ("STUDENT".equals(user.getRoleId().getName())) {

                    if (!Boolean.TRUE.equals(q.getIsActive())) {
                        continue;
                    }

                    if (q.getStartTime() != null
                            && now.before(q.getStartTime())) {
                        continue;
                    }

                    if (q.getEndTime() != null
                            && now.after(q.getEndTime())) {
                        continue;
                    }
                }

                Map<String, Object> item = new HashMap<>();

                item.put("id", q.getId());

                item.put("title", q.getTitle());

                item.put("duration", q.getDuration());

                item.put(
                        "questionLimit",
                        q.getQuestionLimit()
                );

                item.put(
                        "isActive",
                        q.getIsActive()
                );

                item.put(
                        "createdAt",
                        q.getCreatedAt()
                );

                item.put(
                        "startTime",
                        q.getStartTime()
                );

                item.put(
                        "endTime",
                        q.getEndTime()
                );

                item.put(
                        "type",
                        q.getType()
                );

                if (q.getCourseId() != null) {

                    Map<String, Object> c
                            = new HashMap<>();

                    c.put(
                            "id",
                            q.getCourseId().getId()
                    );

                    c.put(
                            "name",
                            q.getCourseId().getName()
                    );

                    item.put("course", c);
                }

                if (q.getSubjectId() != null) {

                    Map<String, Object> s
                            = new HashMap<>();

                    s.put(
                            "id",
                            q.getSubjectId().getId()
                    );

                    s.put(
                            "name",
                            q.getSubjectId().getName()
                    );

                    item.put("subject", s);
                }

                if (q.getCreatedBy() != null) {

                    Map<String, Object> creator
                            = new HashMap<>();

                    creator.put(
                            "id",
                            q.getCreatedBy().getId()
                    );

                    creator.put(
                            "username",
                            q.getCreatedBy().getUsername()
                    );

                    creator.put(
                            "fullName",
                            q.getCreatedBy().getFullName()
                    );

                    item.put(
                            "createdBy",
                            creator
                    );
                }

                res.add(item);
            }

            return ResponseEntity.ok(res);

        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }


    @GetMapping("/{quizId}/full")
    public ResponseEntity<?> getExamDetail(
            @PathVariable("quizId") int quizId,
            Authentication auth
    ) {

        try {

            String username = auth.getName();

            Users user
                    = userService.getUserByUsername(username);

            Quizzes quiz
                    = quizService.getById(quizId);

            if (quiz == null) {
                return ResponseEntity
                        .badRequest()
                        .body("Exam not found");
            }

            if (!"EXAM".equals(quiz.getType())) {
                return ResponseEntity
                        .badRequest()
                        .body("Invalid exam");
            }

            if ("STUDENT".equals(user.getRoleId().getName())) {

                Date now = new Date();

                if (!Boolean.TRUE.equals(quiz.getIsActive())) {
                    return ResponseEntity
                            .badRequest()
                            .body("Exam inactive");
                }

                if (quiz.getStartTime() != null
                        && now.before(quiz.getStartTime())) {

                    return ResponseEntity
                            .badRequest()
                            .body("Exam has not started");
                }

                if (quiz.getEndTime() != null
                        && now.after(quiz.getEndTime())) {

                    return ResponseEntity
                            .badRequest()
                            .body("Exam expired");
                }
            }

            Map<String, Object> res
                    = new HashMap<>();

            res.put("id", quiz.getId());

            res.put("title", quiz.getTitle());

            res.put("duration", quiz.getDuration());

            res.put(
                    "questionLimit",
                    quiz.getQuestionLimit()
            );

            res.put(
                    "startTime",
                    quiz.getStartTime()
            );

            res.put(
                    "endTime",
                    quiz.getEndTime()
            );

            res.put(
                    "isActive",
                    quiz.getIsActive()
            );

            res.put(
                    "type",
                    quiz.getType()
            );

            if (quiz.getCourseId() != null) {

                Map<String, Object> course
                        = new HashMap<>();

                course.put(
                        "id",
                        quiz.getCourseId().getId()
                );

                course.put(
                        "name",
                        quiz.getCourseId().getName()
                );

                res.put("course", course);
            }

            List<Map<String, Object>> questionList
                    = new ArrayList<>();

            for (Questions q : quiz.getQuestionsSet()) {

                Map<String, Object> qMap
                        = new HashMap<>();

                qMap.put("id", q.getId());

                qMap.put(
                        "content",
                        q.getContent()
                );

                qMap.put(
                        "score",
                        q.getScore()
                );

                List<Map<String, Object>> answerList
                        = new ArrayList<>();

                for (Answers a : q.getAnswersSet()) {

                    Map<String, Object> aMap
                            = new HashMap<>();

                    aMap.put("id", a.getId());

                    aMap.put(
                            "content",
                            a.getContent()
                    );

                    aMap.put(
                            "order",
                            a.getOrderIndex()
                    );

                    if ("LECTURER".equals(user.getRoleId().getName())) {

                        aMap.put(
                                "isCorrect",
                                a.getIsCorrect()
                        );
                    }

                    answerList.add(aMap);
                }

                qMap.put("answers", answerList);

                questionList.add(qMap);
            }

            res.put("questions", questionList);

            return ResponseEntity.ok(res);

        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @PostMapping("/{quizId}/submit")
    public ResponseEntity<?> submitExam(
            @PathVariable("quizId") int quizId,
            @RequestBody Map<String, Object> req,
            Authentication auth
    ) {

        try {

            String username = auth.getName();

            Users u
                    = userService.getUserByUsername(username);

            if (!"STUDENT".equals(
                    u.getRoleId().getName()
            )) {

                return ResponseEntity.badRequest()
                        .body("Only student");
            }

            List<Map<String, Object>> answers
                    = (List<Map<String, Object>>) req.get("answers");

            quizService.submitExam(
                    quizId,
                    u,
                    answers
            );

            return ResponseEntity.ok(
                    "Submit success"
            );

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    @PutMapping("/questions/{questionId}")
    public ResponseEntity<?> updateQuestion(
            @PathVariable("questionId") int questionId,
            @RequestBody Map<String, Object> req,
            Authentication auth
    ) {
        try {

            String username = auth.getName();

            Users u = userService.getUserByUsername(username);

            if (!"LECTURER".equals(u.getRoleId().getName())) {
                return ResponseEntity.badRequest()
                        .body("Only lecturer");
            }

            String content = (String) req.get("content");

            List<String> answersList
                    = (List<String>) req.get("answers");

            Integer correctIndex
                    = (Integer) req.get("correctIndex");

            String[] answers
                    = answersList.toArray(new String[0]);

            quizService.updateQuestion(
                    questionId,
                    content,
                    answers,
                    correctIndex
            );

            return ResponseEntity.ok("Updated");

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    @DeleteMapping("/questions/{questionId}")
    public ResponseEntity<?> deleteQuestion(
            @PathVariable("questionId") int questionId,
            Authentication auth
    ) {

        try {

            String username = auth.getName();

            Users u = userService.getUserByUsername(username);

            if (!"LECTURER".equals(u.getRoleId().getName())) {
                return ResponseEntity.badRequest()
                        .body("Only lecturer");
            }

            quizService.deleteQuestion(questionId);

            return ResponseEntity.ok("Deleted");

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    @GetMapping("/my-results")
    public ResponseEntity<?> myResults(
            Authentication auth
    ) {

        try {

            String username = auth.getName();

            Users u
                    = userService.getUserByUsername(username);

            List<Results> results
                    = quizService.getMyResults(u.getId());

            List<Map<String, Object>> res
                    = new ArrayList<>();

            for (Results r : results) {

                Map<String, Object> item
                        = new HashMap<>();

                item.put("resultId", r.getId());

                item.put("score", r.getScore());

                item.put("createdAt",
                        r.getCreatedAt());

                if (r.getQuizId() != null) {

                    item.put("quizId",
                            r.getQuizId().getId());

                    item.put("quizTitle",
                            r.getQuizId().getTitle());
                }

                res.add(item);
            }

            return ResponseEntity.ok(res);

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    @GetMapping("/results/{resultId}")
    public ResponseEntity<?> resultDetail(
            @PathVariable("resultId") int resultId,
            Authentication auth
    ) {

        try {

            String username = auth.getName();

            Users currentUser
                    = userService.getUserByUsername(username);

            Results r
                    = quizService.getResultById(resultId);

            if (r == null) {
                return ResponseEntity.badRequest()
                        .body("Result not found");
            }

            if (!r.getUserId().getId()
                    .equals(currentUser.getId())) {

                return ResponseEntity.badRequest()
                        .body("Access denied");
            }

            Map<String, Object> res
                    = new HashMap<>();

            res.put("score", r.getScore());

            res.put("createdAt",
                    r.getCreatedAt());

            res.put("correctAnswers",
                    r.getCorrectAnswers());

            res.put("totalQuestions",
                    r.getTotalQuestions());

            List<Map<String, Object>> details
                    = new ArrayList<>();

            if (r.getUserAnswersSet() != null) {

                for (UserAnswers ua
                        : r.getUserAnswersSet()) {

                    Map<String, Object> item
                            = new HashMap<>();

                    item.put("question",
                            ua.getQuestionId().getContent());

                    item.put("selected",
                            ua.getAnswerId().getContent());

                    item.put("correct",
                            ua.getIsCorrect());

                    details.add(item);
                }
            }

            res.put("answers", details);

            return ResponseEntity.ok(res);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{quizId}/results")
    public ResponseEntity<?> getQuizResults(
            @PathVariable("quizId") int quizId,
            Authentication auth
    ) {

        try {

            String username = auth.getName();

            Users lecturer
                    = userService.getUserByUsername(username);

            if (!"LECTURER".equals(
                    lecturer.getRoleId().getName()
            )) {

                return ResponseEntity.badRequest()
                        .body("Only lecturer");
            }

            Quizzes quiz
                    = quizService.getById(quizId);

            if (quiz == null) {

                return ResponseEntity.badRequest()
                        .body("Quiz not found");
            }

            List<Results> results
                    = quizService.getResultsByQuiz(
                            quizId
                    );

            List<Map<String, Object>> res
                    = new ArrayList<>();

            for (Results r : results) {

                Map<String, Object> item
                        = new HashMap<>();

                item.put(
                        "resultId",
                        r.getId()
                );

                item.put(
                        "score",
                        r.getScore()
                );

                item.put(
                        "correctAnswers",
                        r.getCorrectAnswers()
                );

                item.put(
                        "totalQuestions",
                        r.getTotalQuestions()
                );

                item.put(
                        "createdAt",
                        r.getCreatedAt()
                );


                if (r.getUserId() != null) {

                    Map<String, Object> student
                            = new HashMap<>();

                    student.put(
                            "id",
                            r.getUserId().getId()
                    );

                    student.put(
                            "username",
                            r.getUserId().getUsername()
                    );

                    student.put(
                            "fullName",
                            r.getUserId().getFullName()
                    );

                    item.put(
                            "student",
                            student
                    );
                }


                if (r.getQuizId() != null) {

                    Map<String, Object> quizMap
                            = new HashMap<>();

                    quizMap.put(
                            "id",
                            r.getQuizId().getId()
                    );

                    quizMap.put(
                            "title",
                            r.getQuizId().getTitle()
                    );

                    item.put(
                            "quiz",
                            quizMap
                    );
                }

                res.add(item);
            }

            return ResponseEntity.ok(res);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }
}
