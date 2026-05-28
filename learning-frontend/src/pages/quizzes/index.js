import React, { useEffect, useState } from "react";
import {
  Layout,
  Row,
  Col,
  Card,
  Typography,
  Button,
  Modal,
  Input,
  InputNumber,
  Form,
  message,
  Tag,
  Spin,
  Radio,
  Divider,
  Empty,
  DatePicker,
  Select,
  Switch,
  Popconfirm,
  Tabs,
  List,
} from "antd";

import {
  FileTextOutlined,
  ClockCircleOutlined,
  PlusOutlined,
  CheckCircleOutlined,
  EditOutlined,
  DeleteOutlined,
  HistoryOutlined,
} from "@ant-design/icons";

import dayjs from "dayjs";

import {
  getAllExams,
  getExamDetail,
  createExam,
  addQuestion,
  submitExam,
  getMyCourses,
  updateQuestion,
  deleteQuestion,
  getMyResults,
  getResultDetail,
} from "../../configs/Apis";

import AppHeader from "../../components/common/Header/AppHeader";
import AppFooter from "../../components/common/Footer/AppFooter";

import "./Quiz.scss";

const { Content } = Layout;
const { Title, Text } = Typography;
const { TextArea } = Input;
const { Option } = Select;

const Quiz = () => {
  const role = localStorage.getItem("role");

  const [loading, setLoading] = useState(true);

  const [exams, setExams] = useState([]);

  const [selectedExam, setSelectedExam] =
    useState(null);

  const [examDetail, setExamDetail] =
    useState(null);

  const [openDetail, setOpenDetail] =
    useState(false);

  const [answers, setAnswers] = useState(
    {}
  );

  const [submitResult, setSubmitResult] =
    useState(null);

  const [openCreate, setOpenCreate] =
    useState(false);

  const [createLoading, setCreateLoading] =
    useState(false);

  const [newExamId, setNewExamId] =
    useState(null);

  const [courses, setCourses] = useState(
    []
  );

  const [openQuestion, setOpenQuestion] =
    useState(false);

  const [questionLoading, setQuestionLoading] =
    useState(false);

  const [questionContent, setQuestionContent] =
    useState("");

  const [answerList, setAnswerList] =
    useState(["", "", "", ""]);

  const [correctIndex, setCorrectIndex] =
    useState(0);

  const [openEdit, setOpenEdit] =
    useState(false);

  const [editingQuestion, setEditingQuestion] =
    useState(null);

  const [editContent, setEditContent] =
    useState("");

  const [editAnswers, setEditAnswers] =
    useState(["", "", "", ""]);

  const [editCorrectIndex, setEditCorrectIndex] =
    useState(0);

  const [editLoading, setEditLoading] =
    useState(false);



  const [myResults, setMyResults] =
    useState([]);

  const [resultDetail, setResultDetail] =
    useState(null);

  const [openResult, setOpenResult] =
    useState(false);

  useEffect(() => {
    fetchExams();

    if (role === "LECTURER") {
      fetchCourses();
    }

    if (role === "STUDENT") {
      fetchMyResults();
    }
  }, []);



  const fetchExams = async () => {
    try {
      setLoading(true);

      const data = await getAllExams();

      setExams(data);
    } catch (err) {
      console.error(err);

      message.error(
        "Không thể tải bài kiểm tra"
      );
    } finally {
      setLoading(false);
    }
  };



  const fetchCourses = async () => {
    try {
      const data = await getMyCourses();

      setCourses(data);
    } catch (err) {
      console.error(err);
    }
  };


  const fetchMyResults = async () => {
    try {
      const data = await getMyResults();

      setMyResults(data);
    } catch (err) {
      console.error(err);
    }
  };


  const handleOpenResult = async (
    resultId
  ) => {
    try {
      const data =
        await getResultDetail(resultId);

      setResultDetail(data);

      setOpenResult(true);
    } catch (err) {
      console.error(err);

      message.error(
        "Không thể tải chi tiết bài làm"
      );
    }
  };


  const openExamDetail = async (id) => {
    try {
      const data = await getExamDetail(id);

      setSelectedExam(id);

      setExamDetail(data);

      setOpenDetail(true);

      setSubmitResult(null);

      setAnswers({});
    } catch (err) {
      console.error(err);

      message.error(
        "Không thể tải bài kiểm tra"
      );
    }
  };

  const refreshExamDetail = async () => {
    try {
      const data = await getExamDetail(
        selectedExam
      );

      setExamDetail(data);
    } catch (err) {
      console.error(err);
    }
  };



  const handleSubmit = async () => {
    try {
      const payload = {
        answers: Object.keys(answers).map(
          (questionId) => ({
            questionId: parseInt(questionId),
            answerId: answers[questionId],
          })
        ),
      };

      const res = await submitExam(
        selectedExam,
        payload
      );

      setSubmitResult(res);

      message.success("Nộp bài thành công");

      fetchMyResults();
    } catch (err) {
      console.error(err);

      message.error("Không thể nộp bài");
    }
  };


  const handleCreateExam = async (
    values
  ) => {
    try {
      setCreateLoading(true);

      const payload = {
        title: values.title,
        duration: values.duration,
        questionLimit:
          values.questionLimit,
        isActive: values.isActive,
        startTime:
          values.startTime?.toISOString(),

        courseId: values.courseId
          ? {
              id: values.courseId,
            }
          : null,
      };

      const res = await createExam(
        payload
      );

      setNewExamId(res.id);

      message.success(
        "Tạo bài kiểm tra thành công"
      );

      setOpenCreate(false);

      fetchExams();

      setOpenQuestion(true);
    } catch (err) {
      console.error(err);

      message.error(
        err?.response?.data ||
          "Không thể tạo bài kiểm tra"
      );
    } finally {
      setCreateLoading(false);
    }
  };



  const resetQuestionForm = () => {
    setQuestionContent("");

    setAnswerList([
      "",
      "",
      "",
      "",
    ]);

    setCorrectIndex(0);
  };

  const handleAddQuestion =
    async () => {
      try {
        const totalQuestions =
          examDetail?.questions?.length || 0;

        const questionLimit =
          examDetail?.questionLimit || 0;

        if (
          totalQuestions >= questionLimit &&
          questionLimit > 0
        ) {
          message.warning(
            "Đã đủ số câu hỏi"
          );

          return;
        }

        if (!questionContent.trim()) {
          message.warning(
            "Nhập nội dung câu hỏi"
          );

          return;
        }

        const hasEmpty =
          answerList.some(
            (a) => !a.trim()
          );

        if (hasEmpty) {
          message.warning(
            "Nhập đầy đủ đáp án"
          );

          return;
        }

        setQuestionLoading(true);

        await addQuestion(
          selectedExam || newExamId,
          {
            content: questionContent,
            answers: answerList,
            correctIndex,
          }
        );

        message.success(
          "Đã thêm câu hỏi"
        );

        resetQuestionForm();

        await refreshExamDetail();
      } catch (err) {
        console.error(err);

        message.error(
          err?.response?.data ||
            "Không thể thêm câu hỏi"
        );
      } finally {
        setQuestionLoading(false);
      }
    };


  const handleOpenEdit = (question) => {
    setEditingQuestion(question);

    setEditContent(question.content);

    const sortedAnswers = [
      ...question.answers,
    ].sort(
      (a, b) => a.order - b.order
    );

    setEditAnswers(
      sortedAnswers.map((a) => a.content)
    );

    const correct =
      sortedAnswers.findIndex(
        (a) => a.isCorrect
      );

    setEditCorrectIndex(correct);

    setOpenEdit(true);
  };

  const handleUpdateQuestion =
    async () => {
      try {
        if (!editContent.trim()) {
          message.warning(
            "Nhập nội dung câu hỏi"
          );

          return;
        }

        const hasEmpty =
          editAnswers.some(
            (a) => !a.trim()
          );

        if (hasEmpty) {
          message.warning(
            "Nhập đầy đủ đáp án"
          );

          return;
        }

        setEditLoading(true);

        await updateQuestion(
          editingQuestion.id,
          {
            content: editContent,
            answers: editAnswers,
            correctIndex:
              editCorrectIndex,
          }
        );

        message.success(
          "Cập nhật thành công"
        );

        setOpenEdit(false);

        refreshExamDetail();
      } catch (err) {
        console.error(err);

        message.error(
          err?.response?.data ||
            "Không thể cập nhật"
        );
      } finally {
        setEditLoading(false);
      }
    };



  const handleDeleteQuestion =
    async (questionId) => {
      try {
        await deleteQuestion(
          questionId
        );

        message.success(
          "Xóa câu hỏi thành công"
        );

        refreshExamDetail();
      } catch (err) {
        console.error(err);

        message.error(
          err?.response?.data ||
            "Không thể xóa"
        );
      }
    };


  if (loading) {
    return (
      <>
        <AppHeader />

        <div className="quiz-loading">
          <Spin size="large" />
        </div>

        <AppFooter />
      </>
    );
  }



  return (
    <Layout className="quiz-layout">
      <AppHeader />

      <Content className="quiz-content">
        <Tabs
          defaultActiveKey="1"
          items={[
            {
              key: "1",
              label: "Danh sách bài kiểm tra",

              children: (
                <>
                  <div className="quiz-header">
                    <Title level={2}>
                      Bài kiểm tra
                    </Title>

                    {role ===
                      "LECTURER" && (
                      <Button
                        type="primary"
                        icon={
                          <PlusOutlined />
                        }
                        onClick={() =>
                          setOpenCreate(
                            true
                          )
                        }
                      >
                        Tạo bài kiểm tra
                      </Button>
                    )}
                  </div>

                  {exams.length === 0 ? (
                    <Empty description="Chưa có bài kiểm tra" />
                  ) : (
                    <Row gutter={[20, 20]}>
                      {exams.map((quiz) => (
                        <Col
                          xs={24}
                          md={12}
                          lg={8}
                          key={quiz.id}
                        >
                          <Card
                            hoverable
                            className="quiz-card"
                            onClick={() =>
                              openExamDetail(
                                quiz.id
                              )
                            }
                          >
                            <div className="quiz-top">
                              <FileTextOutlined className="quiz-icon" />

                              <Tag color="blue">
                                EXAM
                              </Tag>
                            </div>

                            <Title level={4}>
                              {quiz.title}
                            </Title>

                            <div className="quiz-info">
                              <p>
                                <ClockCircleOutlined />{" "}
                                {
                                  quiz.duration
                                }{" "}
                                phút
                              </p>

                              <p>
                                Số câu:{" "}
                                {
                                  quiz.questionLimit
                                }
                              </p>

                              {quiz.course && (
                                <p>
                                  Khóa học:{" "}
                                  {
                                    quiz
                                      .course
                                      .name
                                  }
                                </p>
                              )}
                            </div>

                            <div className="quiz-footer">
                              <Text type="secondary">
                                {quiz
                                  .createdBy
                                  ?.fullName ||
                                  quiz
                                    .createdBy
                                    ?.username}
                              </Text>

                              {quiz.isActive ? (
                                <Tag color="green">
                                  Đang mở
                                </Tag>
                              ) : (
                                <Tag color="red">
                                  Đã đóng
                                </Tag>
                              )}
                            </div>
                          </Card>
                        </Col>
                      ))}
                    </Row>
                  )}
                </>
              ),
            },

           

            role === "STUDENT"
              ? {
                  key: "2",

                  label: (
                    <>
                      <HistoryOutlined />{" "}
                      Lịch sử làm bài
                    </>
                  ),

                  children: (
                    <div>
                      <Title level={3}>
                        Lịch sử làm bài
                      </Title>

                      {myResults.length ===
                      0 ? (
                        <Empty description="Chưa có bài làm" />
                      ) : (
                        <List
                          itemLayout="horizontal"
                          dataSource={
                            myResults
                          }
                          renderItem={(
                            item
                          ) => (
                            <List.Item
                              actions={[
                                <Button
                                  type="primary"
                                  onClick={() =>
                                    handleOpenResult(
                                      item.resultId
                                    )
                                  }
                                >
                                  Xem chi tiết
                                </Button>,
                              ]}
                            >
                              <List.Item.Meta
                                title={
                                  item.quizTitle
                                }
                                description={
                                  <>
                                    <p>
                                      Điểm:{" "}
                                      {
                                        item.score
                                      }
                                      /10
                                    </p>

                                    <p>
                                      Thời gian:{" "}
                                      {dayjs(
                                        item.createdAt
                                      ).format(
                                        "DD/MM/YYYY HH:mm"
                                      )}
                                    </p>
                                  </>
                                }
                              />
                            </List.Item>
                          )}
                        />
                      )}
                    </div>
                  ),
                }
              : null,
          ].filter(Boolean)}
        />
      </Content>



      <Modal
        open={openDetail}
        onCancel={() =>
          setOpenDetail(false)
        }
        footer={null}
        width={900}
        title={
          examDetail?.title ||
          "Chi tiết bài kiểm tra"
        }
      >
        {examDetail && (
          <div className="exam-detail">
            <div className="detail-meta">
              <Tag color="blue">
                {examDetail.duration} phút
              </Tag>

              <Tag color="purple">
                {
                  examDetail.questionLimit
                }{" "}
                câu
              </Tag>

              {role ===
                "LECTURER" && (
                <Button
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={() => {
                    resetQuestionForm();

                    setOpenQuestion(true);
                  }}
                >
                  Thêm câu hỏi
                </Button>
              )}
            </div>

            {examDetail.questions?.map(
              (q, index) => (
                <div
                  className="question-box"
                  key={q.id}
                >
                  <div
                    style={{
                      display: "flex",
                      justifyContent:
                        "space-between",
                      alignItems:
                        "center",
                    }}
                  >
                    <Title level={5}>
                      Câu {index + 1}:{" "}
                      {q.content}
                    </Title>

                    {role ===
                      "LECTURER" && (
                      <div
                        style={{
                          display: "flex",
                          gap: 8,
                        }}
                      >
                        <Button
                          icon={
                            <EditOutlined />
                          }
                          onClick={() =>
                            handleOpenEdit(
                              q
                            )
                          }
                        >
                          Sửa
                        </Button>

                        <Popconfirm
                          title="Xóa câu hỏi?"
                          onConfirm={() =>
                            handleDeleteQuestion(
                              q.id
                            )
                          }
                          okText="Xóa"
                          cancelText="Hủy"
                        >
                          <Button
                            danger
                            icon={
                              <DeleteOutlined />
                            }
                          >
                            Xóa
                          </Button>
                        </Popconfirm>
                      </div>
                    )}
                  </div>

                  <Radio.Group
                    value={answers[q.id]}
                    onChange={(e) =>
                      setAnswers(
                        (
                          prev
                        ) => ({
                          ...prev,
                          [q.id]:
                            e.target.value,
                        })
                      )
                    }
                  >
                    <div className="answer-list">
                      {q.answers?.map(
                        (a) => (
                          <Radio
                            key={a.id}
                            value={a.id}
                          >
                            {a.content}

                            {role ===
                              "LECTURER" &&
                              a.isCorrect && (
                                <Tag color="green">
                                  Đúng
                                </Tag>
                              )}
                          </Radio>
                        )
                      )}
                    </div>
                  </Radio.Group>

                  <Divider />
                </div>
              )
            )}

            {role === "STUDENT" && (
              <Button
                type="primary"
                size="large"
                block
                onClick={handleSubmit}
              >
                Nộp bài
              </Button>
            )}

            {submitResult && (
              <div className="submit-result">
                <CheckCircleOutlined />

                <Title level={4}>
                  Điểm:{" "}
                  {submitResult.score}
                  /10
                </Title>

                <p>
                  Đúng{" "}
                  {submitResult.correct}/
                  {submitResult.total} câu
                </p>
              </div>
            )}
          </div>
        )}
      </Modal>


      <Modal
        open={openResult}
        onCancel={() =>
          setOpenResult(false)
        }
        footer={null}
        width={800}
        title="Chi tiết bài làm"
      >
        {resultDetail && (
          <div>
            <div className="submit-result">
              <Title level={4}>
                Điểm:{" "}
                {resultDetail.score}
                /10
              </Title>

              <p>
                Thời gian nộp:{" "}
                {dayjs(
                  resultDetail.createdAt
                ).format(
                  "DD/MM/YYYY HH:mm"
                )}
              </p>
            </div>

            <Divider />

            {resultDetail.answers?.map(
              (a, index) => (
                <Card
                  key={index}
                  style={{
                    marginBottom: 16,
                  }}
                >
                  <p>
                    <b>
                      Câu hỏi:
                    </b>{" "}
                    {a.question}
                  </p>

                  <p>
                    <b>
                      Đáp án chọn:
                    </b>{" "}
                    {a.selected}
                  </p>

                  {a.correct ? (
                    <Tag color="green">
                      Đúng
                    </Tag>
                  ) : (
                    <Tag color="red">
                      Sai
                    </Tag>
                  )}
                </Card>
              )
            )}
          </div>
        )}
      </Modal>

   

      <Modal
        open={openCreate}
        onCancel={() =>
          setOpenCreate(false)
        }
        footer={null}
        title="Tạo bài kiểm tra"
      >
        <Form
          layout="vertical"
          onFinish={
            handleCreateExam
          }
        >
          <Form.Item
            label="Tên bài kiểm tra"
            name="title"
            rules={[
              {
                required: true,
              },
            ]}
          >
            <Input />
          </Form.Item>

          <Form.Item
            label="Thời lượng (phút)"
            name="duration"
            rules={[
              {
                required: true,
              },
            ]}
          >
            <InputNumber
              min={1}
              style={{
                width: "100%",
              }}
            />
          </Form.Item>

          <Form.Item
            label="Số câu"
            name="questionLimit"
            rules={[
              {
                required: true,
              },
            ]}
          >
            <InputNumber
              min={1}
              style={{
                width: "100%",
              }}
            />
          </Form.Item>

          <Form.Item
            label="Khóa học"
            name="courseId"
          >
            <Select placeholder="Chọn khóa học">
              {courses.map((c) => (
                <Option
                  key={c.id}
                  value={c.id}
                >
                  {c.name}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            label="Thời gian bắt đầu"
            name="startTime"
          >
            <DatePicker
              showTime
              style={{
                width: "100%",
              }}
            />
          </Form.Item>

          <Form.Item
            label="Kích hoạt"
            name="isActive"
            valuePropName="checked"
            initialValue={true}
          >
            <Switch />
          </Form.Item>

          <Button
            htmlType="submit"
            type="primary"
            loading={createLoading}
            block
          >
            Tạo bài kiểm tra
          </Button>
        </Form>
      </Modal>

   

      <Modal
        open={openQuestion}
        onCancel={() =>
          setOpenQuestion(false)
        }
        footer={null}
        title="Thêm câu hỏi"
      >
        <TextArea
          rows={4}
          placeholder="Nội dung câu hỏi"
          value={questionContent}
          onChange={(e) =>
            setQuestionContent(
              e.target.value
            )
          }
        />

        <Divider />

        {answerList.map(
          (a, index) => (
            <Input
              key={index}
              style={{
                marginBottom: 12,
              }}
              placeholder={`Đáp án ${
                index + 1
              }`}
              value={a}
              onChange={(e) => {
                const arr = [
                  ...answerList,
                ];

                arr[index] =
                  e.target.value;

                setAnswerList(arr);
              }}
            />
          )
        )}

        <Select
          value={correctIndex}
          style={{
            width: "100%",
          }}
          onChange={
            setCorrectIndex
          }
        >
          <Option value={0}>
            Đáp án 1 đúng
          </Option>

          <Option value={1}>
            Đáp án 2 đúng
          </Option>

          <Option value={2}>
            Đáp án 3 đúng
          </Option>

          <Option value={3}>
            Đáp án 4 đúng
          </Option>
        </Select>

        <Button
          type="primary"
          block
          style={{
            marginTop: 16,
          }}
          loading={questionLoading}
          onClick={handleAddQuestion}
        >
          Thêm câu hỏi
        </Button>
      </Modal>


      <Modal
        open={openEdit}
        onCancel={() =>
          setOpenEdit(false)
        }
        footer={null}
        title="Sửa câu hỏi"
      >
        <TextArea
          rows={4}
          value={editContent}
          onChange={(e) =>
            setEditContent(
              e.target.value
            )
          }
        />

        <Divider />

        {editAnswers.map(
          (a, index) => (
            <Input
              key={index}
              style={{
                marginBottom: 12,
              }}
              placeholder={`Đáp án ${
                index + 1
              }`}
              value={a}
              onChange={(e) => {
                const arr = [
                  ...editAnswers,
                ];

                arr[index] =
                  e.target.value;

                setEditAnswers(arr);
              }}
            />
          )
        )}

        <Select
          value={editCorrectIndex}
          style={{
            width: "100%",
          }}
          onChange={
            setEditCorrectIndex
          }
        >
          <Option value={0}>
            Đáp án 1 đúng
          </Option>

          <Option value={1}>
            Đáp án 2 đúng
          </Option>

          <Option value={2}>
            Đáp án 3 đúng
          </Option>

          <Option value={3}>
            Đáp án 4 đúng
          </Option>
        </Select>

        <Button
          type="primary"
          block
          loading={editLoading}
          style={{
            marginTop: 16,
          }}
          onClick={
            handleUpdateQuestion
          }
        >
          Cập nhật câu hỏi
        </Button>
      </Modal>

      <AppFooter />
    </Layout>
  );
};

export default Quiz;