
// src/apis.js

import axios from "axios";

// ======================================================
// AXIOS CONFIG
// ======================================================

const API = axios.create({
  baseURL:
    "http://localhost:8080/LearningSystem/api",

  headers: {
    "Content-Type":
      "application/json",
  },
});

// AUTO TOKEN
API.interceptors.request.use(
  (config) => {
    const token =
      localStorage.getItem("token");

    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
  }
);

// ======================================================
// COURSE
// ======================================================

export const getCourseById = async (
  id
) => {
  const res = await API.get(
    `/secure/courses/${id}`
  );

  return res.data;
};

export const getMyCourses =
  async () => {
    const res = await API.get(
      "/secure/courses"
    );

    return res.data;
  };


export const getSectionsByCourse =
  async (courseId) => {
    const res = await API.get(
      `/secure/course-content/sections/course/${courseId}`
    );

    return res.data;
  };

export const addSection = async (
  data
) => {
  const res = await API.post(
    "/secure/course-content/sections",
    data
  );

  return res.data;
};

export const deleteSection =
  async (sectionId) => {
    const res = await API.delete(
      `/secure/course-content/sections/${sectionId}`
    );

    return res.data;
  };


export const getLessonsBySection =
  async (sectionId) => {
    const res = await API.get(
      `/secure/course-content/lessons/section/${sectionId}`
    );

    return res.data;
  };

export const addLesson = async (
  data
) => {
  const res = await API.post(
    "/secure/course-content/lessons",
    data
  );

  return res.data;
};

export const deleteLesson =
  async (lessonId) => {
    const res = await API.delete(
      `/secure/course-content/lessons/${lessonId}`
    );

    return res.data;
  };

export const getDocuments = async (
  {
    kw = "",
    subjectId = null,
    categoryId = null,
    levelId = null,
    page = 1,
    size = 8,
  } = {}
) => {

  const params = {
    page,
    size,
  };

  if (kw) {
    params.kw = kw;
  }

  if (subjectId) {
    params.subjectId = subjectId;
  }

  if (categoryId) {
    params.categoryId = categoryId;
  }

  if (levelId) {
    params.levelId = levelId;
  }

  const res = await API.get(
    "/secure/documents/filter",
    {
      params,
    }
  );

  return res.data;
};

export const createDocument =
  async (formData) => {
    const res = await API.post(
      "/secure/documents",
      formData,
      {
        headers: {
          "Content-Type":
            "multipart/form-data",
        },
      }
    );

    return res.data;
  };

export const getDocumentById =
  async (id) => {
    const res = await API.get(
      `/secure/documents/${id}`
    );

    return res.data;
  };

export const deleteDocument =
  async (id) => {
    const res = await API.delete(
      `/secure/documents/${id}`
    );

    return res.data;
  };

export const updateDocument =
  async (id, formData) => {
    const res = await API.put(
      `/secure/documents/${id}`,
      formData,
      {
        headers: {
          "Content-Type":
            "multipart/form-data",
        },
      }
    );

    return res.data;
  };


export const getLessonComments =
  async (lessonId) => {
    const res = await API.get(
      `/secure/lesson-comments/lesson/${lessonId}`
    );

    return res.data;
  };

export const addComment = async (
  data
) => {
  const res = await API.post(
    "/secure/lesson-comments",
    data
  );

    return res.data;
};

export const deleteComment =
  async (commentId) => {
    const res = await API.delete(
      `/secure/lesson-comments/${commentId}`
    );

    return res.data;
  };


export const getMyEnrollments =
  async () => {
    const res = await API.get(
      "/secure/enrollments/my"
    );

    return res.data;
  };

export const enrollCourse =
  async (courseId) => {
    const res = await API.post(
      `/secure/enrollments/enroll?courseId=${courseId}`
    );

    return res.data;
  };

export const unEnrollCourse =
  async (courseId) => {
    const res = await API.post(
      `/secure/enrollments/unenroll?courseId=${courseId}`
    );

    return res.data;
  };

export const getAllExams =
  async () => {
    const res = await API.get(
      "/secure/quizzes"
    );

    return res.data;
  };

export const getExamDetail =
  async (quizId) => {
    const res = await API.get(
      `/secure/quizzes/${quizId}/full`
    );

    return res.data;
  };

export const createExam =
  async (data) => {
    const res = await API.post(
      "/secure/quizzes/create",
      data
    );

    return res.data;
  };

export const addQuestion =
  async (quizId, data) => {
    const res = await API.post(
      `/secure/quizzes/${quizId}/questions`,
      data
    );

    return res.data;
  };

export const submitExam =
  async (quizId, data) => {
    const res = await API.post(
      `/secure/quizzes/${quizId}/submit`,
      data
    );

    return res.data;
  };
export default API;

export const updateQuestion =
  async (questionId, data) => {
    const res = await API.put(
      `/secure/quizzes/questions/${questionId}`,
      data
    );

    return res.data;
  };

export const deleteQuestion =
  async (questionId) => {
    const res = await API.delete(
      `/secure/quizzes/questions/${questionId}`
    );

    return res.data;
  };

export const getMyResults =
  async () => {
    const res = await API.get(
      "/secure/quizzes/my-results"
    );

    return res.data;
  };

export const getResultDetail =
  async (resultId) => {
    const res = await API.get(
      `/secure/quizzes/results/${resultId}`
    );

    return res.data;
  };

export const getQuizResults =
  async (quizId) => {
    const res = await API.get(
      `/secure/quizzes/${quizId}/results`
    );

    return res.data;
  };

export const getForumBySection = async (sectionId) => {
  const res = await API.get(
    `/secure/forums/section/${sectionId}`
  );
  return res.data;
};

export const createForumPost = async (data) => {
  const res = await API.post(
    `/secure/forums`,
    data
  );
  return res.data;
};

export const deleteForumPost = async (id) => {
  const res = await API.delete(
    `/secure/forums/${id}`
  );
  return res.data;
};

export const getSubjects = async () => {
  const res = await API.get("/secure/subjects");
  return res.data;
};

export const getCategories = async () => {
  const res = await API.get("/secure/categories");
  return res.data;
};

export const getLevels = async () => {
  const res = await API.get("/secure/levels");
  return res.data;
};


export const trackDocumentView = async (
  documentId
) => {
  const res = await API.post(
    `/secure/documents/${documentId}/view`
  );

  return res.data;
};



export const startStudySession =
  async (lessonId) => {
    const res = await API.post(
      "/secure/study-sessions/start",
      {
        lessonId,
      }
    );

    return res.data;
  };

export const endStudySession =
  async (sessionId) => {
    const res = await API.post(
      `/secure/study-sessions/end/${sessionId}`
    );

    return res.data;
  };

export const getLessonProgress =
  async (lessonId) => {
    const res = await API.get(
      `/secure/lessons/${lessonId}/progress`
    );

    return res.data;
  };