
import React, {
  useEffect,
  useState,
} from "react";
import { useSelector } from "react-redux";
import {
  Layout,
  Menu,
  Avatar,
  Dropdown,
  Badge,
} from "antd";

import {
  HomeOutlined,
  BookOutlined,
  FileTextOutlined,
  ReadOutlined,
  DollarOutlined,
  BarChartOutlined,
  BellOutlined,
  UserOutlined,
  DownOutlined,
  ShoppingCartOutlined,
} from "@ant-design/icons";

import {
  Link,
  useLocation,
  useNavigate,
} from "react-router-dom";

import "./AppHeader.scss";

const { Header } = Layout;

const AppHeader = () => {
  const location =
    useLocation();

  const navigate =
    useNavigate();

  const [username, setUsername] =
    useState("User");

  const [role, setRole] =
    useState("");

  const parseJwt = (token) => {
    try {
      const base64Url =
        token.split(".")[1];

      const base64 =
        base64Url
          .replace(/-/g, "+")
          .replace(/_/g, "/");

      const jsonPayload =
        decodeURIComponent(
          atob(base64)
            .split("")
            .map(
              (c) =>
                "%" +
                (
                  "00" +
                  c
                    .charCodeAt(0)
                    .toString(16)
                ).slice(-2)
            )
            .join("")
        );

      return JSON.parse(
        jsonPayload
      );
    } catch (e) {
      return null;
    }
  };


  useEffect(() => {
    const token =
      localStorage.getItem(
        "token"
      );

    const userRole =
      localStorage.getItem(
        "role"
      );

    setRole(userRole);

    if (token) {
      const data =
        parseJwt(token);

      if (
        data &&
        data.sub
      ) {
        setUsername(
          data.sub
        );
      }
    }
  }, []);


  const handleLogout = () => {
    localStorage.removeItem(
      "token"
    );

    localStorage.removeItem(
      "role"
    );

    navigate("/login");
  };

  const handleProfile = () => {
    navigate("/profile");
  };



  const items = [
    {
      key: "1",
      label:
        "Trang cá nhân",
      onClick:
        handleProfile,
    },
    {
      type: "divider",
    },
    {
      key: "3",
      label: "Đăng xuất",
      onClick:
        handleLogout,
    },
  ];

  const cartItems = useSelector(
    (state) => state.cartReducer
  );
  return (
    <Header className="app-header">
      <div className="logo">
        LMS 2026
      </div>
      <Menu
        theme="dark"
        mode="horizontal"
        selectedKeys={[
          location.pathname,
        ]}
        className="menu"
      >
        <Menu.Item
          key="/"
          icon={
            <HomeOutlined />
          }
        >
          <Link to="/">
            Trang chủ
          </Link>
        </Menu.Item>

        {role !==
          "LECTURER" && (
            <Menu.Item
              key="/courses"
              icon={
                <BookOutlined />
              }
            >
              <Link to="/courses">
                Khóa học
              </Link>
            </Menu.Item>
          )}

        {
          role !== "LECTURER" ? (
            <Menu.Item
              key="/materials"
              icon={<FileTextOutlined />}
            >
              <Link to="/materials">
                Học liệu
              </Link>
            </Menu.Item>
          ) : (
            <Menu.Item
              key="/materials"
              icon={<FileTextOutlined />}
            >
              <Link to="/studentscores">
                Điểm kiểm tra
              </Link>
            </Menu.Item>
          )
        }


        <Menu.Item
          key="/quiz"
          icon={
            <ReadOutlined />
          }
        >
          <Link to="/quiz">
            Bài kiểm tra
          </Link>
        </Menu.Item>

        <Menu.Item
          key="/payment"
          icon={
            <DollarOutlined />
          }
        >
          <Link to="/payment">
            Thanh toán
          </Link>
        </Menu.Item>
        {
          role !== "LECTURER" ? (
            <Menu.Item
              key="/stats"
              icon={
                <BarChartOutlined />
              }
            >
              <Link to="/dashboard">
                Thống kê học tập
              </Link>
            </Menu.Item>
          ) : (
            <Menu.Item
              key="/stats"
              icon={
                <BarChartOutlined />
              }
            >
              <Link to="/lecturerdashboard">
                Thống kê lớp học
              </Link>
            </Menu.Item>
          )
        }
      </Menu>

      <div className="right">
        {role !==
          "LECTURER" && (

            <Badge count={cartItems.length}>
              <Link to="/cart">
                <ShoppingCartOutlined className="icon" />
              </Link>
            </Badge>


          )}
      

        <Dropdown
          menu={{ items }}
        >
          <div className="user">
            <Avatar
              icon={
                <UserOutlined />
              }
            />

            <span>
              {username}
            </span>

            <DownOutlined />
          </div>
        </Dropdown>
      </div>
    </Header>
  );
};

export default AppHeader;