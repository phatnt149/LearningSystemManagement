import React, { useEffect, useMemo, useState } from "react";

import {
  Row,
  Col,
  Card,
  Typography,
  Statistic,
  Table,
  Progress,
  Avatar,
  Tag,
  Spin,
  Empty,
  message,
  Select,
  List,
  Divider,
  Badge,
} from "antd";

import {
  TeamOutlined,
  BookOutlined,
  TrophyOutlined,
  RiseOutlined,
  ClockCircleOutlined,
  EyeOutlined,
  FireOutlined,
  LineChartOutlined,
  CheckCircleOutlined,
  StarOutlined,
  UserOutlined,
} from "@ant-design/icons";

import {
  ResponsiveContainer,
  AreaChart,
  Area,
  CartesianGrid,
  XAxis,
  YAxis,
  Tooltip,
  BarChart,
  Bar,
} from "recharts";

import AppHeader from "../../components/common/Header/AppHeader";
import AppFooter from "../../components/common/Footer/AppFooter";

import {
  getMyCourses,
} from "../../configs/Apis";

import API from "../../configs/Apis";

import "./LecturerDashboard.scss";

const { Title, Text } = Typography;
const { Option } = Select;

export default function LecturerDashboard() {
  const [loading, setLoading] = useState(true);

  const [courses, setCourses] = useState([]);

  const [selectedCourse, setSelectedCourse] =
    useState(null);

  const [analytics, setAnalytics] = useState([]);

  useEffect(() => {
    loadInitial();
  }, []);

  const loadInitial = async () => {
    try {
      setLoading(true);

      const coursesData =
        await getMyCourses();

      setCourses(coursesData || []);

      if (coursesData?.length > 0) {
        const firstCourse =
          coursesData[0];

        setSelectedCourse(firstCourse.id);

        await loadAnalytics(
          firstCourse.id
        );
      }
    } catch (err) {
      console.error(err);

      message.error(
        "Không thể tải dashboard giảng viên!"
      );
    } finally {
      setLoading(false);
    }
  };

  const loadAnalytics = async (
    courseId
  ) => {
    try {
      setLoading(true);

      const res = await API.get(
        `/secure/lesson-comments/lecturer/courses/${courseId}/analytics`
      );

      setAnalytics(res.data || []);
    } catch (err) {
      console.error(err);

      message.error(
        "Không thể tải analytics!"
      );
    } finally {
      setLoading(false);
    }
  };

  const handleCourseChange =
    async (value) => {
      setSelectedCourse(value);

      await loadAnalytics(value);
    };

  const stats = useMemo(() => {
    const totalStudents =
      analytics.length;

    const avgScore =
      analytics.length > 0
        ? analytics.reduce(
            (sum, item) =>
              sum +
              (item.avgScore || 0),
            0
          ) / analytics.length
        : 0;

    const avgCompletion =
      analytics.length > 0
        ? analytics.reduce(
            (sum, item) =>
              sum +
              (item.completionRate ||
                0),
            0
          ) / analytics.length
        : 0;

    const totalViews =
      analytics.reduce(
        (sum, item) =>
          sum +
          (item.documentViews ||
            0),
        0
      );

    const totalStudy =
      analytics.reduce(
        (sum, item) =>
          sum +
          (item.studyMinutes ||
            0),
        0
      );

    return {
      totalStudents,
      avgScore,
      avgCompletion,
      totalViews,
      totalStudy,
    };
  }, [analytics]);

  const chartData = analytics.map(
    (item) => ({
      name: item.studentName,
      score: item.avgScore,
      completion:
        item.completionRate,
      views: item.documentViews,
    })
  );

  const topStudents = [...analytics]
    .sort(
      (a, b) =>
        (b.avgScore || 0) -
        (a.avgScore || 0)
    )
    .slice(0, 5);

  const columns = [
    {
      title: "Sinh viên",
      dataIndex: "studentName",
      key: "studentName",
      render: (text) => (
        <div className="student-cell">
          <Avatar
            icon={<UserOutlined />}
          />

          <span>{text}</span>
        </div>
      ),
    },

    {
      title: "Điểm TB",
      dataIndex: "avgScore",
      key: "avgScore",
      render: (value) => (
        <Tag color="blue">
          {(value || 0).toFixed(1)}
        </Tag>
      ),
    },

    {
      title: "Tiến độ",
      dataIndex:
        "completionRate",
      key: "completionRate",
      render: (value) => (
        <Progress
          percent={Number(
            value || 0
          ).toFixed(0)}
          size="small"
        />
      ),
    },

    {
      title: "Quiz",
      dataIndex: "quizCount",
      key: "quizCount",
    },

    {
      title: "Giờ học",
      dataIndex:
        "studyMinutes",
      key: "studyMinutes",
      render: (value) => (
        <span>
          {value || 0} phút
        </span>
      ),
    },

    {
      title: "Views",
      dataIndex:
        "documentViews",
      key: "documentViews",
      render: (value) => (
        <Tag color="purple">
          {value}
        </Tag>
      ),
    },

    {
      title: "Xếp loại",
      dataIndex: "level",
      key: "level",
      render: (value) => {
        let color =
          "default";

        if (value === "EXCELLENT")
          color = "success";

        else if (
          value === "GOOD"
        )
          color = "processing";

        else if (
          value === "AVERAGE"
        )
          color = "warning";

        else color = "error";

        return (
          <Tag color={color}>
            {value}
          </Tag>
        );
      },
    },
  ];

  if (loading) {
    return (
      <>
        <AppHeader />

        <div className="lecturer-loading">
          <Spin size="large" />
        </div>

        <AppFooter />
      </>
    );
  }

  return (
    <>
      <AppHeader />

      <div className="lecturer-dashboard">
        <div className="dashboard-hero">
          <div>
            <Tag
              color="processing"
              className="hero-tag"
            >
              Lecturer Analytics
            </Tag>

            <Title level={1}>
              Dashboard Giảng Viên
            </Title>

            <Text>
              Theo dõi hiệu suất học
              tập, tiến độ khóa học và
              hoạt động của sinh viên
              theo thời gian thực.
            </Text>
          </div>

          <div className="hero-icon">
            <LineChartOutlined />
          </div>
        </div>

        <Card className="dashboard-card filter-card">
          <div className="filter-wrapper">
            <div>
              <Text strong>
                Chọn khóa học
              </Text>
            </div>

            <Select
              value={
                selectedCourse
              }
              style={{
                width: 320,
              }}
              onChange={
                handleCourseChange
              }
            >
              {courses.map(
                (course) => (
                  <Option
                    key={
                      course.id
                    }
                    value={
                      course.id
                    }
                  >
                    {
                      course.name
                    }
                  </Option>
                )
              )}
            </Select>
          </div>
        </Card>

        <Row
          gutter={[24, 24]}
          className="section-space"
        >
          <Col
            xs={24}
            sm={12}
            lg={6}
          >
            <Card className="dashboard-card stat-card blue-card">
              <Statistic
                title="Tổng sinh viên"
                value={
                  stats.totalStudents
                }
                prefix={
                  <TeamOutlined />
                }
              />
            </Card>
          </Col>

          <Col
            xs={24}
            sm={12}
            lg={6}
          >
            <Card className="dashboard-card stat-card purple-card">
              <Statistic
                title="Điểm trung bình"
                value={Number(
                  stats.avgScore
                ).toFixed(1)}
                suffix="/10"
                prefix={
                  <TrophyOutlined />
                }
              />
            </Card>
          </Col>

          <Col
            xs={24}
            sm={12}
            lg={6}
          >
            <Card className="dashboard-card stat-card orange-card">
              <Statistic
                title="Tài liệu đã xem"
                value={
                  stats.totalViews
                }
                prefix={
                  <EyeOutlined />
                }
              />
            </Card>
          </Col>

          <Col
            xs={24}
            sm={12}
            lg={6}
          >
            <Card className="dashboard-card stat-card cyan-card">
              <Statistic
                title="Tổng giờ học"
                value={(
                  stats.totalStudy /
                  60
                ).toFixed(1)}
                suffix="h"
                prefix={
                  <ClockCircleOutlined />
                }
              />
            </Card>
          </Col>
        </Row>

        <Row
          gutter={[24, 24]}
          className="section-space"
        >
          <Col
            xs={24}
            lg={16}
          >
            <Card
              className="dashboard-card"
              title="Hiệu suất học tập"
            >
              {chartData.length >
              0 ? (
                <ResponsiveContainer
                  width="100%"
                  height={380}
                >
                  <AreaChart
                    data={
                      chartData
                    }
                  >
                    <defs>
                      <linearGradient
                        id="scoreGradient"
                        x1="0"
                        y1="0"
                        x2="0"
                        y2="1"
                      >
                        <stop
                          offset="5%"
                          stopColor="#1677ff"
                          stopOpacity={
                            0.5
                          }
                        />

                        <stop
                          offset="95%"
                          stopColor="#1677ff"
                          stopOpacity={
                            0
                          }
                        />
                      </linearGradient>
                    </defs>

                    <CartesianGrid strokeDasharray="3 3" />

                    <XAxis dataKey="name" />

                    <YAxis />

                    <Tooltip />

                    <Area
                      type="monotone"
                      dataKey="score"
                      stroke="#1677ff"
                      fillOpacity={
                        1
                      }
                      fill="url(#scoreGradient)"
                    />
                  </AreaChart>
                </ResponsiveContainer>
              ) : (
                <Empty />
              )}
            </Card>
          </Col>

          <Col
            xs={24}
            lg={8}
          >
            <Card
              className="dashboard-card progress-card"
              title="Tiến độ trung bình"
            >
              <div className="progress-wrapper">
                <Progress
                  type="dashboard"
                  percent={Number(
                    stats.avgCompletion
                  ).toFixed(1)}
                  size={260}
                  strokeColor="#1677ff"
                />
              </div>

              <Divider />

              <div className="progress-info">
                <div className="progress-item">
                  <CheckCircleOutlined />

                  <span>
                    Hoàn thành:
                  </span>

                  <strong>
                    {Number(
                      stats.avgCompletion
                    ).toFixed(
                      1
                    )}
                    %
                  </strong>
                </div>

                <div className="progress-item">
                  <FireOutlined />

                  <span>
                    Tương tác:
                  </span>

                  <strong>
                    {
                      stats.totalViews
                    }{" "}
                    views
                  </strong>
                </div>
              </div>
            </Card>
          </Col>
        </Row>

        <Row
          gutter={[24, 24]}
          className="section-space"
        >
          <Col span={24}>
            <Card
              className="dashboard-card"
              title="So sánh tiến độ sinh viên"
            >
              <ResponsiveContainer
                width="100%"
                height={360}
              >
                <BarChart
                  data={chartData}
                >
                  <CartesianGrid strokeDasharray="3 3" />

                  <XAxis dataKey="name" />

                  <YAxis />

                  <Tooltip />

                  <Bar
                    dataKey="completion"
                    fill="#1677ff"
                    radius={[
                      10,
                      10,
                      0,
                      0,
                    ]}
                  />
                </BarChart>
              </ResponsiveContainer>
            </Card>
          </Col>
        </Row>

        <Row
          gutter={[24, 24]}
          className="section-space"
        >
          <Col
            xs={24}
            lg={16}
          >
            <Card
              className="dashboard-card"
              title="Danh sách sinh viên"
            >
              <Table
                columns={columns}
                dataSource={
                  analytics
                }
                rowKey="studentId"
                pagination={{
                  pageSize: 5,
                }}
              />
            </Card>
          </Col>

          <Col
            xs={24}
            lg={8}
          >
            <Card
              className="dashboard-card"
              title="Top sinh viên"
            >
              <List
                itemLayout="horizontal"
                dataSource={
                  topStudents
                }
                renderItem={(
                  item,
                  index
                ) => (
                  <List.Item>
                    <List.Item.Meta
                      avatar={
                        <Avatar
                          className="top-avatar"
                          icon={
                            <StarOutlined />
                          }
                        />
                      }
                      title={
                        <div className="top-name">
                          <span>
                            {
                              item.studentName
                            }
                          </span>

                          <Tag color="gold">
                            #
                            {index +
                              1}
                          </Tag>
                        </div>
                      }
                      description={
                        <>
                          Điểm TB:{" "}
                          <strong>
                            {
                              item.avgScore
                            }
                          </strong>

                          <br />

                          Tiến độ:{" "}
                          {
                            item.completionRate
                          }
                          %
                        </>
                      }
                    />
                  </List.Item>
                )}
              />
            </Card>
          </Col>
        </Row>
      </div>

      <AppFooter />
    </>
  );
}