
import React, {
  useEffect,
  useState,
} from "react";

import {
  Layout,
  Input,
  Select,
  Card,
  Row,
  Col,
  Tag,
  Spin,
  Empty,
} from "antd";

import {
  useNavigate,
  Outlet,
} from "react-router-dom";

import {
  getMyCourses,
  getMyEnrollments,
} from "../../configs/Apis";

import AppHeader from "../../components/common/Header/AppHeader";

import AppFooter from "../../components/common/Footer/AppFooter";

import "./Home.scss";

const { Content } = Layout;
const { Option } = Select;

const Home = () => {
  const navigate =
    useNavigate();

  const [courses, setCourses] =
    useState([]);

  const [
    filteredCourses,
    setFilteredCourses,
  ] = useState([]);

  const [search, setSearch] =
    useState("");

  const [loading, setLoading] =
    useState(true);

  const role =
    localStorage.getItem("role");



  const parseJwt = (token) => {
    try {
      const base64Url =
        token.split(".")[1];

      const base64 =
        base64Url
          .replace(/-/g, "+")
          .replace(/_/g, "/");

      return JSON.parse(
        atob(base64)
      );
    } catch (e) {
      return null;
    }
  };


  useEffect(() => {
    const fetchCourses =
      async () => {
        try {
          setLoading(true);

          const token =
            localStorage.getItem(
              "token"
            );

          if (!token) return;

          if (
            role === "LECTURER"
          ) {
            const user =
              parseJwt(token);

            const username =
              user?.sub;

            const data =
              await getMyCourses();

            const myCourses =
              data
                .filter(
                  (c) =>
                    c
                      .lecturerId
                      ?.username ===
                    username
                )
                .map((c) => ({
                  id: c.id,

                  name: c.name,

                  faculty:
                    c.subjectId
                      ?.name,

                  lecturer:
                    c
                      .lecturerId
                      ?.username,

                  isOpen:
                    c.isOpen,

                  image:
                    "https://source.unsplash.com/400x200/?education,learning," +
                    c.id,
                }));

            setCourses(
              myCourses
            );

            setFilteredCourses(
              myCourses
            );
          }


          else {
            const data =
              await getMyEnrollments();

            const enrolledCourses =
              data.map((e) => ({
                id: e.courseId?.id,

                name:
                  e.courseId?.name,

                faculty:
                  e.courseId
                    ?.subjectId
                    ?.name,

                lecturer:
                  e.courseId
                    ?.lecturerId
                    ?.username,

                isOpen:
                  e.courseId
                    ?.isOpen,

                image:
                  "https://source.unsplash.com/400x200/?education,learning," +
                  e.courseId?.id,
              }));

            setCourses(
              enrolledCourses
            );

            setFilteredCourses(
              enrolledCourses
            );
          }
        } catch (err) {
          console.error(err);
        } finally {
          setLoading(false);
        }
      };

    fetchCourses();
  }, [role]);



  useEffect(() => {
    const result =
      courses.filter((c) =>
        c.name
          .toLowerCase()
          .includes(
            search.toLowerCase()
          )
      );

    setFilteredCourses(result);
  }, [search, courses]);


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
    <Layout className="home-layout">
      <AppHeader />

      <Content className="home-content">
        <h2 className="welcome">
          {role === "LECTURER"
            ? "Khóa học giảng dạy"
            : "Khóa học của bạn"}
        </h2>

        <div className="filter-bar">
          <Select
            defaultValue="all"
            style={{
              width: 150,
            }}
          >
            <Option value="all">
              Tất cả
            </Option>
          </Select>

          <Input
            placeholder="Tìm kiếm khóa học..."
            onChange={(e) =>
              setSearch(
                e.target.value
              )
            }
          />

          <Select
            defaultValue="name"
            style={{
              width: 200,
            }}
          >
            <Option value="name">
              Sắp xếp tên
            </Option>

            <Option value="date">
              Mới nhất
            </Option>
          </Select>
        </div>

        {filteredCourses.length ===
        0 ? (
          <Empty description="Không có khóa học" />
        ) : (
          <Row gutter={[20, 20]}>
            {filteredCourses.map(
              (c) => (
                <Col
                  xs={24}
                  sm={12}
                  md={8}
                  lg={6}
                  key={c.id}
                >
                  <Card
                    className="course-card"
                    hoverable
                    onClick={() =>
                      navigate(
                        `/courses/${c.id}`
                      )
                    }
                    cover={
                      <div
                        className="card-banner"
                        style={{
                          backgroundImage: `url(${c.image})`,
                        }}
                      >
                        <div className="overlay" />
                      </div>
                    }
                  >
                    <h3>{c.name}</h3>

                    <p className="faculty">
                      {c.faculty}
                    </p>

                    <div className="card-footer">
                      <span className="lecturer">
                        {
                          c.lecturer
                        }
                      </span>

                      {c.isOpen ? (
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
              )
            )}
          </Row>
        )}
      </Content>

      <AppFooter />

      <Outlet />
    </Layout>
  );
};

export default Home;