// src/pages/Course/CourseDetail/index.js

import React, { useEffect, useState } from "react";

import { useParams } from "react-router-dom";

import {
  Typography,
  Spin,
  Collapse,
  Avatar,
  message,
  Switch,
  Button,
  Input,
  Modal,
  Select,
  Upload,
  Popconfirm,
  Divider,
  Empty,
} from "antd";

import {
  BookOutlined,
  FilePdfOutlined,
  UserOutlined,
  PlusOutlined,
  UploadOutlined,
  DeleteOutlined,
  SendOutlined,
  MessageOutlined,
} from "@ant-design/icons";

import {
  getCourseById,
  getSectionsByCourse,
  getLessonsBySection,
  getDocuments,
  createDocument,
  addLesson,
  deleteLesson,
  addSection,
  deleteSection,
  getLessonComments,
  addComment,
  deleteComment,
  getForumBySection,
  createForumPost,
  deleteForumPost,
  trackDocumentView,
  startStudySession,
  endStudySession,
  getLessonProgress,
} from "../../../configs/Apis";

import AppHeader from "../../../components/common/Header/AppHeader";
import AppFooter from "../../../components/common/Footer/AppFooter";

import "./CourseDetail.scss";

const { Title, Text } = Typography;
const { TextArea } = Input;
const { Option } = Select;

const CourseDetail = () => {
  const { id } = useParams();

  const [course, setCourse] = useState(null);

  const [sections, setSections] =
    useState([]);

  const [lessons, setLessons] =
    useState({});

  const [loading, setLoading] =
    useState(true);

  const [editMode, setEditMode] =
    useState(false);

  const [studySessions, setStudySessions] =
    useState({});

  // SECTION
  const [
    newSectionName,
    setNewSectionName,
  ] = useState("");

  // LESSON
  const [
    lessonModal,
    setLessonModal,
  ] = useState(false);

  const [
    selectedSection,
    setSelectedSection,
  ] = useState(null);

  const [lessonName, setLessonName] =
    useState("");

  // DOCUMENT
  const [documents, setDocuments] =
    useState([]);

  const [
    selectedDocumentId,
    setSelectedDocumentId,
  ] = useState(null);

  const [
    createNewDocument,
    setCreateNewDocument,
  ] = useState(false);

  const [
    documentTitle,
    setDocumentTitle,
  ] = useState("");

  const [
    documentDescription,
    setDocumentDescription,
  ] = useState("");

  const [documentFile, setDocumentFile] =
    useState(null);

  // COMMENT
  const [comments, setComments] =
    useState({});

  const [replyInputs, setReplyInputs] =
    useState({});

  const [showReplyBox, setShowReplyBox] =
    useState({});

  const [
    commentInputs,
    setCommentInputs,
  ] = useState({});

  const [forums, setForums] = useState({});
  const [forumInputs, setForumInputs] = useState({});

  const role =
    localStorage.getItem("role");

  const username =
    localStorage.getItem("username");

  useEffect(() => {
    fetchCourseData();
    fetchDocumentsData();
  }, [id]);

   useEffect(() => {
    const handleBeforeUnload = () => {
      Object.entries(
        studySessions
      ).forEach(
        async ([lessonId, sessionId]) => {
          if (sessionId) {
            await endStudySession(
              sessionId
            );
          }
        }
      );
    };

    window.addEventListener(
      "beforeunload",
      handleBeforeUnload
    );

    return () => {
      handleBeforeUnload();

      window.removeEventListener(
        "beforeunload",
        handleBeforeUnload
      );
    };
  }, [studySessions]);

  const fetchForumData = async (sectionId) => {
    try {
      const data = await getForumBySection(sectionId);

      setForums((prev) => ({
        ...prev,
        [sectionId]: data,
      }));
    } catch (err) {
      console.error(err);
    }
  };


  const fetchCourseData = async () => {
    try {
      setLoading(true);

      const courseData =
        await getCourseById(id);

      setCourse(courseData);

      const sectionData =
        await getSectionsByCourse(id);

      setSections(sectionData);

      const lessonMap = {};
      for (const section of sectionData) {
        fetchForumData(section.id);
      }

      for (const section of sectionData) {
        const lessonData =
          await getLessonsBySection(
            section.id
          );

        lessonMap[section.id] =
          lessonData;

        for (const lesson of lessonData) {
          fetchLessonCommentsData(
            lesson.id
          );
        }
      }

      setLessons(lessonMap);
    } catch (err) {
      console.error(err);

      message.error(
        "Không thể tải khóa học!"
      );
    } finally {
      setLoading(false);
    }
  };


  const fetchDocumentsData =
    async () => {
      try {
        const data =
          await getDocuments();

        console.log("DOCUMENT DATA =", data);

        setDocuments(
          Array.isArray(data)
            ? data
            : data.content || []
        );

      } catch (err) {
        console.error(err);

        setDocuments([]);
      }
    };

  const handleTrackView = async (
    documentId
  ) => {
    try {
      await trackDocumentView(
        documentId
      );

      console.log(
        "Tracked view:",
        documentId
      );
    } catch (err) {
      console.error(
        "Track failed",
        err
      );
    }
  };

  const handleStartStudy =
    async (lessonId) => {
      try {
        if (studySessions[lessonId]) return;

        const data =
          await startStudySession(
            lessonId
          );

        setStudySessions((prev) => ({
          ...prev,
          [lessonId]: data.id,
        }));

        console.log(
          "Study session started:",
          data
        );
      } catch (err) {
        console.error(
          "Start study failed",
          err
        );
      }
    };

  const handleEndStudy =
    async (lessonId) => {
      try {
        const sessionId =
          studySessions[lessonId];

        if (!sessionId) return;

        await endStudySession(
          sessionId
        );

        setStudySessions((prev) => ({
          ...prev,
          [lessonId]: null,
        }));

        console.log(
          "Study session ended"
        );

        const progress =
          await getLessonProgress(
            lessonId
          );

        console.log(
          "Progress:",
          progress
        );
      } catch (err) {
        console.error(
          "End study failed",
          err
        );
      }
    };


  const fetchLessonCommentsData =
    async (lessonId) => {
      try {
        const data =
          await getLessonComments(
            lessonId
          );

        setComments((prev) => ({
          ...prev,
          [lessonId]: data,
        }));
      } catch (err) {
        console.error(err);
      }
    };

  const handleAddComment = async (
    lessonId
  ) => {
    try {
      const content =
        commentInputs[lessonId];

      if (!content?.trim()) {
        message.warning(
          "Nhập nội dung bình luận"
        );

        return;
      }

      await addComment({
        lessonId,
        content,
      });

      setCommentInputs((prev) => ({
        ...prev,
        [lessonId]: "",
      }));

      fetchLessonCommentsData(
        lessonId
      );

      message.success(
        "Đã thêm bình luận"
      );
    } catch (err) {
      console.error(err);

      message.error(
        "Không thể thêm bình luận"
      );
    }
  };

  const handleCreatePost = async (sectionId) => {
    try {
      const content = forumInputs[sectionId];

      if (!content?.trim()) {
        message.warning("Nhập nội dung bài đăng");
        return;
      }

      await createForumPost({
        title: "Thảo luận",
        content,
        sectionId: { id: sectionId },
      });

      setForumInputs((prev) => ({
        ...prev,
        [sectionId]: "",
      }));

      fetchForumData(sectionId);

      message.success("Đăng bài thành công");
    } catch (err) {
      console.error(err);
      message.error("Không thể đăng bài");
    }
  };
  const handleReplyComment = async (
    lessonId,
    parentId
  ) => {
    try {
      const key = `${lessonId}_${parentId}`;

      const content =
        replyInputs[key];

      if (!content?.trim()) {
        message.warning(
          "Nhập nội dung phản hồi"
        );

        return;
      }

      await addComment({
        lessonId,
        content,
        parentId,
      });

      setReplyInputs((prev) => ({
        ...prev,
        [key]: "",
      }));

      setShowReplyBox((prev) => ({
        ...prev,
        [key]: false,
      }));

      fetchLessonCommentsData(
        lessonId
      );

      message.success(
        "Đã phản hồi bình luận"
      );
    } catch (err) {
      console.error(err);

      message.error(
        "Không thể phản hồi"
      );
    }
  };

  const handleDeleteComment =
    async (commentId, lessonId) => {
      try {
        await deleteComment(
          commentId
        );

        message.success(
          "Đã xóa bình luận"
        );

        fetchLessonCommentsData(
          lessonId
        );
      } catch (err) {
        console.error(err);

        message.error(
          "Không thể xóa bình luận"
        );
      }
    };


  const handleAddSection =
    async () => {
      try {
        if (!newSectionName.trim()) {
          message.warning(
            "Nhập tên chương"
          );

          return;
        }

        await addSection({
          name: newSectionName,
          content: "",

          courseId: {
            id: parseInt(id),
          },
        });

        message.success(
          "Đã thêm chương"
        );

        setNewSectionName("");

        fetchCourseData();
      } catch (err) {
        console.error(err);

        message.error(
          "Không thể thêm chương"
        );
      }
    };

  const handleDeleteSection =
    async (sectionId) => {
      try {
        await deleteSection(
          sectionId
        );

        message.success(
          "Đã xóa chương"
        );

        fetchCourseData();
      } catch (err) {
        console.error(err);

        message.error(
          "Không thể xóa chương"
        );
      }
    };



  const handleDeleteLesson =
    async (lessonId) => {
      try {
        await deleteLesson(
          lessonId
        );

        message.success(
          "Đã xóa bài học"
        );

        fetchCourseData();
      } catch (err) {
        console.error(err);

        message.error(
          "Không thể xóa bài học"
        );
      }
    };

  const handleCreateDocument =
    async () => {
      try {
        if (
          !documentTitle ||
          !documentFile
        ) {
          message.warning(
            "Nhập đủ thông tin tài liệu"
          );

          return null;
        }

        const formData =
          new FormData();

        formData.append(
          "title",
          documentTitle
        );

        formData.append(
          "description",
          documentDescription
        );

        formData.append(
          "type",
          "PDF"
        );

        formData.append(
          "subjectId",
          course.subjectId.id
        );

        formData.append(
          "categoryId",
          1
        );

        formData.append(
          "levelId",
          1
        );

        formData.append(
          "file",
          documentFile
        );

        const data =
          await createDocument(
            formData
          );

        message.success(
          "Tạo tài liệu thành công"
        );

        fetchDocumentsData();

        return data.id;
      } catch (err) {
        console.error(err);

        message.error(
          "Không thể tạo tài liệu"
        );

        return null;
      }
    };

  const handleAddLesson =
    async () => {
      try {
        if (!lessonName.trim()) {
          message.warning(
            "Nhập tên bài học"
          );

          return;
        }

        if (!selectedSection) {
          message.warning(
            "Chọn chương"
          );

          return;
        }

        let documentId =
          selectedDocumentId;

        if (createNewDocument) {
          documentId =
            await handleCreateDocument();

          if (!documentId) return;
        }

        if (!documentId) {
          message.warning(
            "Chọn tài liệu"
          );

          return;
        }

        await addLesson({
          name: lessonName,

          sectionId: {
            id: parseInt(
              selectedSection
            ),
          },

          documentId: {
            id: parseInt(
              documentId
            ),
          },
        });

        message.success(
          "Thêm bài học thành công"
        );

        setLessonModal(false);

        setLessonName("");

        setSelectedSection(null);

        setSelectedDocumentId(null);

        setCreateNewDocument(false);

        setDocumentTitle("");

        setDocumentDescription("");

        setDocumentFile(null);

        fetchCourseData();
      } catch (err) {
        console.error(err);

        message.error(
          "Không thể thêm bài học"
        );
      }
    };


  if (loading) {
    return (
      <>
        <AppHeader />

        <div className="loading-box">
          <Spin size="large" />
        </div>

        <AppFooter />
      </>
    );
  }
  return (
    <>
      <AppHeader />

      <div className="course-detail-page">
        {/* BANNER */}
        <div className="course-banner">
          <div className="overlay">
            <div className="banner-content">
              <Title
                level={2}
                className="course-title"
              >
                {course?.name}
              </Title>

              <div className="course-meta">
                <span>
                  <UserOutlined />

                  {
                    course?.lecturerId
                      ?.fullName
                  } | {
                    course?.lecturerId
                      ?.email
                  }
                </span>

                <span>
                  <BookOutlined />

                  {
                    course?.subjectId
                      ?.name
                  }
                </span>

              </div>

              {role ===
                "LECTURER" && (
                  <div className="edit-switch">
                    <Text>
                      Chế độ chỉnh sửa
                    </Text>

                    <Switch
                      checked={editMode}
                      onChange={
                        setEditMode
                      }
                    />
                  </div>
                )}
            </div>
          </div>
        </div>

        <div className="course-wrapper">
          <div className="left-content">
            <div className="content-card">
              <div className="top-header">
                <Title level={4}>
                  Nội dung khóa học
                </Title>

                {editMode && (
                  <Button
                    type="primary"
                    icon={
                      <PlusOutlined />
                    }
                    onClick={() =>
                      setLessonModal(
                        true
                      )
                    }
                  >
                    Thêm bài học
                  </Button>
                )}
              </div>

              {editMode && (
                <div className="add-section-box">
                  <Input
                    placeholder="Tên chương..."
                    value={
                      newSectionName
                    }
                    onChange={(e) =>
                      setNewSectionName(
                        e.target.value
                      )
                    }
                  />

                  <Button
                    type="primary"
                    onClick={
                      handleAddSection
                    }
                  >
                    Thêm chương
                  </Button>
                </div>
              )}

              <Collapse
                accordion
                className="course-collapse"
                items={sections.map(
                  (section) => ({
                    key: section.id,

                    label: (
                      <div className="section-label">
                        <span>
                          {section.name}
                        </span>

                        {editMode && (
                          <Popconfirm
                            title="Xóa chương?"
                            onConfirm={() =>
                              handleDeleteSection(
                                section.id
                              )
                            }
                          >
                            <Button
                              danger
                              size="small"
                              icon={
                                <DeleteOutlined />
                              }
                            />
                          </Popconfirm>
                        )}
                      </div>
                    ),

                    children: (
                      <>


                        <div className="lesson-list">
                          {lessons[
                            section.id
                          ]?.length >
                            0 ? (
                            lessons[
                              section.id
                            ].map(
                              (
                                lesson
                              ) => (
                                <div
                                  key={
                                    lesson.id
                                  }
                                  className="lesson-card"
                                >
                                  {/* TOP */}
                                  <div className="lesson-top">
                                    <div className="lesson-left">
                                      <FilePdfOutlined className="pdf-icon" />

                                      <div>
                                        <div className="lesson-name">
                                          {
                                            lesson.name
                                          }
                                        </div>

                                        <div className="lesson-desc">
                                          {
                                            lesson
                                              .documentId
                                              ?.description
                                          }
                                        </div>
                                      </div>
                                    </div>

                                    {editMode && (
                                      <Popconfirm
                                        title="Xóa bài học?"
                                        onConfirm={() =>
                                          handleDeleteLesson(
                                            lesson.id
                                          )
                                        }
                                      >
                                        <Button
                                          danger
                                          icon={
                                            <DeleteOutlined />
                                          }
                                        />
                                      </Popconfirm>
                                    )}
                                  </div>

                                  {lesson
                                    .documentId
                                    ?.fileUrl && (
                                      <div className="pdf-box">
                                        <iframe
                                          src={
                                            lesson.documentId
                                              ?.fileUrl
                                          }
                                          title={lesson.name}
                                          onLoad={() => {
                                            handleTrackView(
                                              lesson.documentId.id
                                            );

                                            handleStartStudy(
                                              lesson.id
                                            );
                                          }}
                                        />
                                      </div>
                                    )}

                                  <Divider />

                                  <div className="comment-box">
                                    <Title level={5}>
                                      Bình luận
                                    </Title>

                                    <div className="comment-input-area">
                                      <TextArea
                                        rows={3}
                                        placeholder="Nhập bình luận..."
                                        value={
                                          commentInputs[
                                          lesson.id
                                          ] ||
                                          ""
                                        }
                                        onChange={(
                                          e
                                        ) =>
                                          setCommentInputs(
                                            (
                                              prev
                                            ) => ({
                                              ...prev,
                                              [lesson.id]:
                                                e
                                                  .target
                                                  .value,
                                            })
                                          )
                                        }
                                      />

                                      <Button
                                        type="primary"
                                        icon={
                                          <SendOutlined />
                                        }
                                        onClick={() =>
                                          handleAddComment(
                                            lesson.id
                                          )
                                        }
                                      >
                                        Gửi bình luận
                                      </Button>
                                    </div>

                                    <div className="comment-list">
                                      {comments[lesson.id]?.length >
                                        0 ? (
                                        comments[lesson.id]
                                          ?.filter(
                                            (c) => !c.parentId
                                          )
                                          .map((comment) => {
                                            const childComments =
                                              comments[
                                                lesson.id
                                              ]?.filter(
                                                (c) =>
                                                  c.parentId?.id ===
                                                  comment.id
                                              );

                                            return (
                                              <div
                                                key={comment.id}
                                              >
                                                {/* PARENT COMMENT */}
                                                <div className="comment-item">
                                                  <Avatar
                                                    src={
                                                      comment.userId
                                                        ?.avatar
                                                    }
                                                    icon={
                                                      <UserOutlined />
                                                    }
                                                  />

                                                  <div className="comment-content">
                                                    <div className="comment-top">
                                                      <div className="comment-user">
                                                        {comment.userId
                                                          ?.fullName ||
                                                          comment.userId
                                                            ?.username}
                                                      </div>

                                                      <div className="comment-actions">
                                                        <Button
                                                          type="text"
                                                          className="reply-btn"
                                                          icon={
                                                            <MessageOutlined />
                                                          }
                                                          onClick={() => {
                                                            const key = `${lesson.id}_${comment.id}`;

                                                            setShowReplyBox(
                                                              (
                                                                prev
                                                              ) => ({
                                                                ...prev,
                                                                [key]:
                                                                  !prev[
                                                                  key
                                                                  ],
                                                              })
                                                            );
                                                          }}
                                                        >
                                                          Reply
                                                        </Button>

                                                        {(role ===
                                                          "LECTURER" ||
                                                          comment
                                                            .userId
                                                            ?.username ===
                                                          username) && (
                                                            <Popconfirm
                                                              title="Xóa bình luận?"
                                                              onConfirm={() =>
                                                                handleDeleteComment(
                                                                  comment.id,
                                                                  lesson.id
                                                                )
                                                              }
                                                            >
                                                              <Button
                                                                danger
                                                                type="text"
                                                                icon={
                                                                  <DeleteOutlined />
                                                                }
                                                              />
                                                            </Popconfirm>
                                                          )}
                                                      </div>
                                                    </div>

                                                    <div className="comment-text">
                                                      {
                                                        comment.content
                                                      }
                                                    </div>

                                                    {showReplyBox[
                                                      `${lesson.id}_${comment.id}`
                                                    ] && (
                                                        <div className="reply-box">
                                                          <TextArea
                                                            rows={2}
                                                            placeholder="Nhập phản hồi..."
                                                            value={
                                                              replyInputs[
                                                              `${lesson.id}_${comment.id}`
                                                              ] || ""
                                                            }
                                                            onChange={(
                                                              e
                                                            ) =>
                                                              setReplyInputs(
                                                                (
                                                                  prev
                                                                ) => ({
                                                                  ...prev,
                                                                  [`${lesson.id}_${comment.id}`]:
                                                                    e
                                                                      .target
                                                                      .value,
                                                                })
                                                              )
                                                            }
                                                          />

                                                          <Button
                                                            type="primary"
                                                            size="small"
                                                            onClick={() =>
                                                              handleReplyComment(
                                                                lesson.id,
                                                                comment.id
                                                              )
                                                            }
                                                          >
                                                            Gửi phản hồi
                                                          </Button>
                                                        </div>
                                                      )}
                                                  </div>
                                                </div>

                                                {childComments
                                                  ?.length >
                                                  0 && (
                                                    <div className="child-comments">
                                                      {childComments.map(
                                                        (
                                                          child
                                                        ) => (
                                                          <div
                                                            className="comment-item child-comment"
                                                            key={
                                                              child.id
                                                            }
                                                          >
                                                            <Avatar
                                                              src={
                                                                child
                                                                  .userId
                                                                  ?.avatar
                                                              }
                                                              icon={
                                                                <UserOutlined />
                                                              }
                                                            />

                                                            <div className="comment-content">
                                                              <div className="comment-top">
                                                                <div className="comment-user">
                                                                  {child
                                                                    .userId
                                                                    ?.fullName ||
                                                                    child
                                                                      .userId
                                                                      ?.username}
                                                                </div>

                                                                {(role ===
                                                                  "LECTURER" ||
                                                                  child
                                                                    .userId
                                                                    ?.username ===
                                                                  username) && (
                                                                    <Popconfirm
                                                                      title="Xóa bình luận?"
                                                                      onConfirm={() =>
                                                                        handleDeleteComment(
                                                                          child.id,
                                                                          lesson.id
                                                                        )
                                                                      }
                                                                    >
                                                                      <Button
                                                                        danger
                                                                        type="text"
                                                                        icon={
                                                                          <DeleteOutlined />
                                                                        }
                                                                      />
                                                                    </Popconfirm>
                                                                  )}
                                                              </div>

                                                              <div className="comment-text">
                                                                {
                                                                  child.content
                                                                }
                                                              </div>
                                                            </div>
                                                          </div>
                                                        )
                                                      )}
                                                    </div>
                                                  )}
                                              </div>
                                            );
                                          })
                                      ) : (
                                        <Empty
                                          image={
                                            Empty.PRESENTED_IMAGE_SIMPLE
                                          }
                                          description="Chưa có bình luận"
                                        />
                                      )}
                                    </div>
                                  </div>
                                </div>
                              )
                            )
                          ) : (
                            <Empty description="Chưa có bài học" />
                          )}
                        </div>
                        <div className="forum-box">
                          <div className="forum-title">
                            <MessageOutlined />
                            <span>Diễn đàn thảo luận</span>
                          </div>

                          {/* INPUT POST */}
                          <div className="forum-input">
                            <TextArea
                              rows={2}
                              placeholder="Viết bài thảo luận..."
                              value={forumInputs[section.id] || ""}
                              onChange={(e) =>
                                setForumInputs((prev) => ({
                                  ...prev,
                                  [section.id]: e.target.value,
                                }))
                              }
                            />

                            <Button
                              type="primary"
                              onClick={() => handleCreatePost(section.id)}
                            >
                              Đăng bài
                            </Button>
                          </div>

                          <div className="forum-list">
                            {forums[section.id]?.length > 0 ? (
                              forums[section.id].map((post) => (
                                <div key={post.id} className="forum-item">
                                  <div className="forum-header">
                                    <Avatar
                                      src={post.userId?.avatar}
                                      icon={<UserOutlined />}
                                    />

                                    <div>
                                      <div className="forum-user">
                                        {post.userId?.fullName ||
                                          post.userId?.username}
                                      </div>
                                      <div className="forum-date">
                                        {new Date(post.createdDate).toLocaleString()}
                                      </div>
                                    </div>

                                    {role === "LECTURER" && (
                                      <Popconfirm
                                        title="Xóa bài viết?"
                                        onConfirm={() => {
                                          deleteForumPost(post.id).then(() =>
                                            fetchForumData(section.id)
                                          );
                                        }}
                                      >
                                        <Button danger type="text">
                                          Xóa
                                        </Button>
                                      </Popconfirm>
                                    )}
                                  </div>

                                  <div className="forum-content">
                                    {post.content}
                                  </div>
                                </div>
                              ))
                            ) : (
                              <Empty description="Chưa có bài thảo luận" />
                            )}
                          </div>
                        </div>

                      </>
                    ),
                  })
                )}
              />
            </div>
          </div>

          
        </div>
      </div>

      <Modal
        open={lessonModal}
        onCancel={() =>
          setLessonModal(false)
        }
        onOk={handleAddLesson}
        okText="Thêm bài học"
        cancelText="Hủy"
        title="Thêm bài học mới"
      >
        <Input
          placeholder="Tên bài học"
          value={lessonName}
          onChange={(e) =>
            setLessonName(
              e.target.value
            )
          }
        />

        <Select
          style={{
            width: "100%",
            marginTop: 16,
          }}
          placeholder="Chọn chương"
          value={selectedSection}
          onChange={
            setSelectedSection
          }
        >
          {sections.map((s) => (
            <Option
              key={s.id}
              value={s.id}
            >
              {s.name}
            </Option>
          ))}
        </Select>

        <Divider />

        <div
          style={{
            display: "flex",
            alignItems: "center",
            gap: 12,
            marginBottom: 16,
          }}
        >
          <Switch
            checked={
              createNewDocument
            }
            onChange={
              setCreateNewDocument
            }
          />

          <Text>
            Tạo tài liệu mới
          </Text>
        </div>

        {createNewDocument ? (
          <div className="new-doc-box">
            <Input
              placeholder="Tiêu đề"
              value={documentTitle}
              onChange={(e) =>
                setDocumentTitle(
                  e.target.value
                )
              }
            />

            <Input
              style={{
                marginTop: 12,
              }}
              placeholder="Mô tả"
              value={
                documentDescription
              }
              onChange={(e) =>
                setDocumentDescription(
                  e.target.value
                )
              }
            />

            <Upload
              beforeUpload={(
                file
              ) => {
                setDocumentFile(
                  file
                );

                return false;
              }}
              maxCount={1}
            >
              <Button
                icon={
                  <UploadOutlined />
                }
                style={{
                  marginTop: 12,
                }}
              >
                Upload PDF
              </Button>
            </Upload>
          </div>
        ) : (
          <Select
            style={{
              width: "100%",
            }}
            placeholder="Chọn tài liệu"
            value={
              selectedDocumentId
            }
            onChange={
              setSelectedDocumentId
            }
          >
            {Array.isArray(documents) &&
              documents.map((d) => (
                <Option
                  key={d.id}
                  value={d.id}
                >
                  {d.title}
                </Option>
              ))}
          </Select>
        )}
      </Modal>

      <AppFooter />
    </>
  );
};

export default CourseDetail;