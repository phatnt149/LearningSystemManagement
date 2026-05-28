

import React, {
  useEffect,
  useState,
} from "react";

import {
  Card,
  Row,
  Col,
  Typography,
  Button,
  message,
  Spin,
  Empty,
  Tag,
} from "antd";

import {
  BookOutlined,
  UserOutlined,
  ShoppingCartOutlined,
} from "@ant-design/icons";

import { Link } from "react-router-dom";

import { useDispatch } from "react-redux";

import API from "../../../configs/Apis";

import AppHeader from "../../../components/common/Header/AppHeader";
import AppFooter from "../../../components/common/Footer/AppFooter";

import { addToCart } from "../../../components/actions";

import "./MyCourses.scss";

const { Title, Text } = Typography;

const MyCourses = () => {
  const dispatch = useDispatch();

  const [courses, setCourses] =
    useState([]);

  const [
    enrolledCourses,
    setEnrolledCourses,
  ] = useState([]);

  const [loading, setLoading] =
    useState(true);

  const fetchData = async () => {
    try {
      setLoading(true);

      const courseRes =
        await API.get(
          "/secure/courses"
        );

      setCourses(courseRes.data);

      const enrollRes =
        await API.get(
          "/secure/enrollments/my"
        );

      setEnrolledCourses(
        enrollRes.data
      );
    } catch (err) {
      console.error(err);

      message.error(
        "Không thể tải khóa học"
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const isEnrolled = (
    courseId
  ) => {
    return enrolledCourses.some(
      (e) =>
        e.courseId?.id === courseId
    );
  };

  const handleEnroll = async (
    courseId
  ) => {
    try {
      await API.post(
        `/secure/enrollments/enroll?courseId=${courseId}`
      );

      message.success(
        "Đăng ký khóa học thành công"
      );

      fetchData();
    } catch (err) {
      console.error(err);

      message.error(
        err?.response?.data ||
          "Không thể đăng ký"
      );
    }
  };

  const handleUnenroll =
    async (courseId) => {
      try {
        await API.post(
          `/secure/enrollments/unenroll?courseId=${courseId}`
        );

        message.success(
          "Đã hủy tham gia khóa học"
        );

        fetchData();
      } catch (err) {
        console.error(err);

        message.error(
          err?.response?.data ||
            "Không thể hủy khóa học"
        );
      }
    };

  const handleAddToCart = (
    course
  ) => {
    dispatch(addToCart(course));

    message.success(
      "Đã thêm vào giỏ hàng"
    );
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

      <div className="my-course-page">
        <div className="section-box">
          <Title level={2}>
            Khóa học của tôi
          </Title>

          <Row gutter={[24, 24]}>
            {enrolledCourses.length >
            0 ? (
              enrolledCourses.map(
                (item) => {
                  const course =
                    item.courseId;

                  return (
                    <Col
                      xs={24}
                      sm={12}
                      md={8}
                      lg={6}
                      key={course.id}
                    >
                      <Card
                        className="course-card enrolled"
                        hoverable
                      >
                        <div className="course-top">
                          <Tag color="green">
                            Đã tham gia
                          </Tag>
                        </div>

                        <Title level={5}>
                          {course.name}
                        </Title>

                        <div className="meta">
                          <span>
                            <UserOutlined />

                            {
                              course
                                ?.lecturerId
                                ?.fullName
                            }
                          </span>

                          <span>
                            <BookOutlined />

                            {
                              course
                                ?.subjectId
                                ?.name
                            }
                          </span>
                        </div>

                        <Text className="price">
                          {course.price > 0
                            ? `${course.price.toLocaleString()} VNĐ`
                            : "Miễn phí"}
                        </Text>

                        <div className="btn-group">
                          <Link
                            to={`/courses/${course.id}`}
                          >
                            <Button type="primary">
                              Vào học
                            </Button>
                          </Link>

                          <Button
                            danger
                            onClick={() =>
                              handleUnenroll(
                                course.id
                              )
                            }
                          >
                            Hủy
                          </Button>
                        </div>
                      </Card>
                    </Col>
                  );
                }
              )
            ) : (
              <Col span={24}>
                <Empty description="Bạn chưa tham gia khóa học nào" />
              </Col>
            )}
          </Row>
        </div>

        <div className="section-box">
          <Title level={2}>
            Tất cả khóa học
          </Title>

          <Row gutter={[24, 24]}>
            {courses.map((course) => (
              <Col
                xs={24}
                sm={12}
                md={8}
                lg={6}
                key={course.id}
              >
                <Card
                  className="course-card"
                  hoverable
                >
                  <Title level={5}>
                    {course.name}
                  </Title>

                  <div className="meta">
                    <span>
                      <UserOutlined />

                      {
                        course
                          ?.lecturerId
                          ?.fullName
                      }
                    </span>

                    <span>
                      <BookOutlined />

                      {
                        course
                          ?.subjectId
                          ?.name
                      }
                    </span>
                  </div>

                  <Text className="desc">
                    {course.description}
                  </Text>

                  <Text className="price">
                    {course.price > 0
                      ? `${course.price.toLocaleString()} VNĐ`
                      : "Miễn phí"}
                  </Text>

                  <div className="btn-group">
                    {isEnrolled(
                      course.id
                    ) ? (
                      <>
                        <Tag color="green">
                          Đã tham gia
                        </Tag>

                        <Link
                          to={`/courses/${course.id}`}
                        >
                          <Button type="primary">
                            Vào học
                          </Button>
                        </Link>
                      </>
                    ) : (
                      <>
                        {course.price > 0 ? (
                          <Button
                            type="primary"
                            icon={
                              <ShoppingCartOutlined />
                            }
                            onClick={() =>
                              handleAddToCart(
                                course
                              )
                            }
                          >
                            Thêm vào giỏ hàng
                          </Button>
                        ) : (
                          <Button
                            type="primary"
                            onClick={() =>
                              handleEnroll(
                                course.id
                              )
                            }
                          >
                            Tham gia khóa học
                          </Button>
                        )}
                      </>
                    )}
                  </div>
                </Card>
              </Col>
            ))}
          </Row>
        </div>
      </div>

      <AppFooter />
    </>
  );
};

export default MyCourses;