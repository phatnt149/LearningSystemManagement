import React, {
  useEffect,
  useState,
} from "react";

import {
  Layout,
  Typography,
  Select,
  Card,
  Table,
  Tag,
  Spin,
  Empty,
  message,
  Row,
  Col,
  Statistic,
} from "antd";

import {
  TrophyOutlined,
  TeamOutlined,
  FileTextOutlined,
} from "@ant-design/icons";

import dayjs from "dayjs";

import {
  getAllExams,
  getQuizResults,
} from "../../configs/Apis";

import AppHeader from "../../components/common/Header/AppHeader";
import AppFooter from "../../components/common/Footer/AppFooter";

import "./StudentScores.scss";

const { Content } = Layout;
const { Title, Text } = Typography;
const { Option } = Select;

const StudentScores = () => {
  const [loading, setLoading] =
    useState(true);

  const [resultLoading, setResultLoading] =
    useState(false);

  const [exams, setExams] = useState([]);

  const [selectedExam, setSelectedExam] =
    useState(null);

  const [results, setResults] = useState(
    []
  );

  useEffect(() => {
    fetchExams();
  }, []);

  const fetchExams = async () => {
    try {
      setLoading(true);

      const data = await getAllExams();

      setExams(data);

      if (data.length > 0) {
        handleSelectExam(data[0].id);
      }
    } catch (err) {
      console.error(err);

      message.error(
        "Không thể tải bài kiểm tra"
      );
    } finally {
      setLoading(false);
    }
  };

  const handleSelectExam =
    async (quizId) => {
      try {
        setSelectedExam(quizId);

        setResultLoading(true);

        const data =
          await getQuizResults(quizId);

        setResults(data);
      } catch (err) {
        console.error(err);

        message.error(
          "Không thể tải điểm sinh viên"
        );
      } finally {
        setResultLoading(false);
      }
    };

  const selectedQuiz = exams.find(
    (e) => e.id === selectedExam
  );

  const avgScore =
    results.length > 0
      ? (
          results.reduce(
            (sum, r) => sum + r.score,
            0
          ) / results.length
        ).toFixed(1)
      : 0;

  const columns = [
    {
      title: "Sinh viên",

      render: (_, record) => (
        <div>
          <div className="student-name">
            {
              record.student
                ?.fullName
            }
          </div>

          <Text type="secondary">
            @
            {
              record.student
                ?.username
            }
          </Text>
        </div>
      ),
    },

    {
      title: "Điểm",

      dataIndex: "score",

      render: (score) => (
        <Tag
          color={
            score >= 8
              ? "green"
              : score >= 5
              ? "orange"
              : "red"
          }
        >
          {score}/10
        </Tag>
      ),
    },

    {
      title: "Kết quả",

      render: (_, r) => (
        <Text>
          {r.correctAnswers}/
          {r.totalQuestions} câu đúng
        </Text>
      ),
    },

    {
      title: "Nộp bài",

      dataIndex: "createdAt",

      render: (value) =>
        dayjs(value).format(
          "DD/MM/YYYY HH:mm"
        ),
    },
  ];

  if (loading) {
    return (
      <>
        <AppHeader />

        <div className="scores-loading">
          <Spin size="large" />
        </div>

        <AppFooter />
      </>
    );
  }

  return (
    <Layout className="scores-layout">
      <AppHeader />

      <Content className="scores-content">
        <div className="scores-header">
          <Title level={2}>
            Điểm sinh viên
          </Title>

          <Select
            value={selectedExam}
            style={{ width: 320 }}
            placeholder="Chọn bài thi"
            onChange={
              handleSelectExam
            }
          >
            {exams.map((e) => (
              <Option
                key={e.id}
                value={e.id}
              >
                {e.title}
              </Option>
            ))}
          </Select>
        </div>

        {selectedQuiz && (
          <Card className="quiz-info-card">
            <Row gutter={[20, 20]}>
              <Col xs={24} md={8}>
                <Statistic
                  title="Tên bài thi"
                  value={
                    selectedQuiz.title
                  }
                  prefix={
                    <FileTextOutlined />
                  }
                />
              </Col>

              <Col xs={12} md={4}>
                <Statistic
                  title="Số câu"
                  value={
                    selectedQuiz.questionLimit
                  }
                />
              </Col>

              <Col xs={12} md={4}>
                <Statistic
                  title="Thời lượng"
                  value={
                    selectedQuiz.duration
                  }
                  suffix="phút"
                />
              </Col>

              <Col xs={12} md={4}>
                <Statistic
                  title="Sinh viên làm"
                  value={results.length}
                  prefix={
                    <TeamOutlined />
                  }
                />
              </Col>

              <Col xs={12} md={4}>
                <Statistic
                  title="Điểm TB"
                  value={avgScore}
                  prefix={
                    <TrophyOutlined />
                  }
                />
              </Col>
            </Row>
          </Card>
        )}

        <Card className="scores-table-card">
          {resultLoading ? (
            <div className="table-loading">
              <Spin size="large" />
            </div>
          ) : results.length === 0 ? (
            <Empty description="Chưa có sinh viên làm bài" />
          ) : (
            <Table
              rowKey="resultId"
              columns={columns}
              dataSource={results}
              pagination={{
                pageSize: 6,
              }}
            />
          )}
        </Card>
      </Content>

      <AppFooter />
    </Layout>
  );
};

export default StudentScores;