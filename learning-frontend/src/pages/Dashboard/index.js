
import React, { useEffect, useState } from "react";

import {
  Row,
  Col,
  Card,
  Statistic,
  Typography,
  Progress,
  List,
  Avatar,
  Spin,
  Empty,
  message,
  Tag,
  Divider,
} from "antd";

import {
  FileTextOutlined,
  ClockCircleOutlined,
  TrophyOutlined,
  BookOutlined,
  LineChartOutlined,
  RiseOutlined,
  FireOutlined,
  CheckCircleOutlined,
} from "@ant-design/icons";

import {
  ResponsiveContainer,
  AreaChart,
  Area,
  Line,
  CartesianGrid,
  XAxis,
  YAxis,
  Tooltip,
} from "recharts";

import API from "../../configs/Apis";

import "./Dashboard.scss";

import AppHeader from "../../components/common/Header/AppHeader";
import AppFooter from "../../components/common/Footer/AppFooter";

const { Title, Text } = Typography;

export default function Dashboard() {
  const [loading, setLoading] = useState(true);

  const [dashboard, setDashboard] = useState(null);

  useEffect(() => {
    loadDashboard();
  }, []);

  const loadDashboard = async () => {
    try {
      setLoading(true);

      const res = await API.get("/secure/dashboard");

      setDashboard(res.data);
    } catch (err) {
      console.error(err);

      message.error("Không thể tải dashboard!");
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <>
        <AppHeader />

        <div className="dashboard-loading">
          <Spin size="large" />
        </div>

        <AppFooter />
      </>
    );
  }

  if (!dashboard) {
    return (
      <>
        <AppHeader />

        <div className="dashboard-empty">
          <Empty description="Không có dữ liệu dashboard" />
        </div>

        <AppFooter />
      </>
    );
  }

  const chartData = dashboard.studyChart || [];

  const progressPercent = dashboard.progressPercent || 0;

  const studyHours = (
    (dashboard.totalStudyMinutes || 0) / 60
  ).toFixed(1);

  return (
    <>
      <AppHeader />

      <div className="dashboard-page">
        <div className="dashboard-hero">
          <div className="hero-left">
            <Tag color="processing" className="hero-tag">
              Learning Analytics
            </Tag>

            <Title level={1}>
              Dashboard học tập
            </Title>

            <Text>
              Theo dõi tiến độ học tập, thời gian học,
              số lượng tài liệu và kết quả quiz của bạn.
            </Text>
          </div>

          <div className="hero-right">
            <div className="hero-circle">
              <BookOutlined />
            </div>
          </div>
        </div>

        <Row gutter={[24, 24]}>
          <Col xs={24} sm={12} lg={6}>
            <Card className="dashboard-card stat-card documents-card">
              <div className="stat-wrapper">
                <div className="stat-icon blue">
                  <FileTextOutlined />
                </div>

                <div>
                  <Text className="stat-title">
                    Tài liệu đã xem
                  </Text>

                  <div className="stat-value">
                    {dashboard.documentsViewed || 0}
                  </div>
                </div>
              </div>
            </Card>
          </Col>

          <Col xs={24} sm={12} lg={6}>
            <Card className="dashboard-card stat-card study-card">
              <div className="stat-wrapper">
                <div className="stat-icon cyan">
                  <ClockCircleOutlined />
                </div>

                <div>
                  <Text className="stat-title">
                    Tổng giờ học
                  </Text>

                  <div className="stat-value">
                    {studyHours}
                    <span className="stat-unit"> giờ</span>
                  </div>
                </div>
              </div>
            </Card>
          </Col>

          <Col xs={24} sm={12} lg={6}>
            <Card className="dashboard-card stat-card quiz-card">
              <div className="stat-wrapper">
                <div className="stat-icon orange">
                  <TrophyOutlined />
                </div>

                <div>
                  <Text className="stat-title">
                    Quiz hoàn thành
                  </Text>

                  <div className="stat-value">
                    {dashboard.quizCount || 0}
                  </div>
                </div>
              </div>
            </Card>
          </Col>

          <Col xs={24} sm={12} lg={6}>
            <Card className="dashboard-card stat-card score-card">
              <div className="stat-wrapper">
                <div className="stat-icon purple">
                  <RiseOutlined />
                </div>

                <div>
                  <Text className="stat-title">
                    Điểm trung bình
                  </Text>

                  <div className="stat-value">
                    {(dashboard.averageScore || 0).toFixed(1)}
                    <span className="stat-unit"> /10</span>
                  </div>
                </div>
              </div>
            </Card>
          </Col>
        </Row>

        <Row gutter={[24, 24]} className="section-space">
          <Col xs={24} lg={16}>
            <Card
              className="dashboard-card chart-card"
              title="Biểu đồ hoạt động học tập"
              extra={<LineChartOutlined />}
            >
              {chartData.length > 0 ? (
                <ResponsiveContainer width="100%" height={360}>
                  <AreaChart data={chartData}>
                    <defs>
                      <linearGradient
                        id="studyGradient"
                        x1="0"
                        y1="0"
                        x2="0"
                        y2="1"
                      >
                        <stop
                          offset="5%"
                          stopColor="#1677ff"
                          stopOpacity={0.45}
                        />

                        <stop
                          offset="95%"
                          stopColor="#1677ff"
                          stopOpacity={0}
                        />
                      </linearGradient>
                    </defs>

                    <CartesianGrid strokeDasharray="3 3" />

                    <XAxis dataKey="date" />

                    <YAxis />

                    <Tooltip />

                    <Area
                      type="monotone"
                      dataKey="minutes"
                      stroke="#1677ff"
                      fillOpacity={1}
                      fill="url(#studyGradient)"
                    />

                    <Line
                      type="monotone"
                      dataKey="minutes"
                      stroke="#1677ff"
                      strokeWidth={3}
                      dot={{ r: 4 }}
                    />
                  </AreaChart>
                </ResponsiveContainer>
              ) : (
                <Empty description="Chưa có dữ liệu biểu đồ" />
              )}
            </Card>
          </Col>

          <Col xs={24} lg={8}>
            <Card className="dashboard-card progress-card">
              <div className="progress-top">
                <Title level={4}>Tiến độ học tập</Title>

                <Tag color="success">
                  {progressPercent.toFixed(2)}%
                </Tag>
              </div>

              <div className="progress-center">
                <Progress
                  type="dashboard"
                  percent={progressPercent.toFixed(2)}
                  strokeColor="#1677ff"
                  size={240}
                />
              </div>

              <Divider />

              <div className="progress-stats">
                <div className="progress-item">
                  <div className="mini-icon green">
                    <CheckCircleOutlined />
                  </div>

                  <div>
                    <div className="progress-label">
                      Hoàn thành
                    </div>

                    <div className="progress-value">
                      {progressPercent.toFixed(2)}%
                    </div>
                  </div>
                </div>

                <div className="progress-item">
                  <div className="mini-icon orange">
                    <FireOutlined />
                  </div>

                  <div>
                    <div className="progress-label">
                      Tổng thời gian
                    </div>

                    <div className="progress-value">
                      {dashboard.totalStudyMinutes || 0} phút
                    </div>
                  </div>
                </div>
              </div>
            </Card>
          </Col>
        </Row>

        <Row gutter={[24, 24]} className="section-space">
          <Col span={24}>
            <Card
              className="dashboard-card latest-card"
              title="Quiz gần nhất"
            >
              {dashboard.latestQuiz ? (
                <List itemLayout="horizontal">
                  <List.Item>
                    <List.Item.Meta
                      avatar={
                        <Avatar
                          size={74}
                          icon={<BookOutlined />}
                        />
                      }
                      title={
                        <span className="quiz-title">
                          {dashboard.latestQuiz.quizTitle}
                        </span>
                      }
                      description={
                        <div className="quiz-info">
                          <div className="quiz-item">
                            <span>Điểm số</span>

                            <strong>
                              {dashboard.latestQuiz.score}/10
                            </strong>
                          </div>

                          <div className="quiz-item">
                            <span>Ngày làm</span>

                            <strong>
                              {new Date(
                                dashboard.latestQuiz.createdAt
                              ).toLocaleString()}
                            </strong>
                          </div>
                        </div>
                      }
                    />
                  </List.Item>
                </List>
              ) : (
                <Empty description="Chưa có quiz nào" />
              )}
            </Card>
          </Col>
        </Row>
      </div>

      <AppFooter />
    </>
  );
}
