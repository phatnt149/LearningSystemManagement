import React, { useState } from "react";

import {
  Form,
  Input,
  Button,
  Card,
  Typography,
  Upload,
  message,
} from "antd";

import {
  UserOutlined,
  LockOutlined,
  MailOutlined,
  IdcardOutlined,
  UploadOutlined,
} from "@ant-design/icons";

import axios from "axios";

import "./Register.scss";
import { Link } from "react-router-dom";

const { Title } = Typography;

export default function Register() {

  const [loading, setLoading] =
    useState(false);

  const [avatar, setAvatar] =
    useState(null);

  const onFinish = async (values) => {

    try {

      setLoading(true);

      const formData = new FormData();

      formData.append(
        "username",
        values.username
      );

      formData.append(
        "password",
        values.password
      );

      formData.append(
        "email",
        values.email
      );

      formData.append(
        "fullName",
        values.fullName
      );

      if (avatar) {
        formData.append(
          "avatar",
          avatar
        );
      }

      await axios.post(
        "http://localhost:8080/LearningSystem/api/register",
        formData,
        {
          headers: {
            "Content-Type":
              "multipart/form-data",
          },
        }
      );

      message.success(
        "Đăng ký thành công!"
      );

      setTimeout(() => {
        window.location.href =
          "/login";
      }, 1200);

    } catch (err) {

      console.log(err);

      if (
        err.response &&
        err.response.data
      ) {
        message.error(
          err.response.data
        );
      } else {
        message.error(
          "Đăng ký thất bại!"
        );
      }

    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="register-container">

      <Card className="register-card">

        <div className="register-header">

          <img
            src="https://cdn-icons-png.flaticon.com/512/3135/3135715.png"
            alt="logo"
          />

          <Title level={3}>
            HỆ THỐNG HỌC LIỆU SỐ
          </Title>

          <p>
            Đăng ký tài khoản sinh viên
          </p>
        </div>

        <Form
          layout="vertical"
          onFinish={onFinish}
        >

          <Form.Item
            name="fullName"
            rules={[
              {
                required: true,
                message:
                  "Nhập họ tên!",
              },
            ]}
          >
            <Input
              prefix={
                <IdcardOutlined />
              }
              placeholder="Họ và tên"
              size="large"
            />
          </Form.Item>

          <Form.Item
            name="email"
            rules={[
              {
                required: true,
                message:
                  "Nhập email!",
              },
              {
                type: "email",
                message:
                  "Email không hợp lệ!",
              },
            ]}
          >
            <Input
              prefix={
                <MailOutlined />
              }
              placeholder="Email"
              size="large"
            />
          </Form.Item>

          <Form.Item
            name="username"
            rules={[
              {
                required: true,
                message:
                  "Nhập tài khoản!",
              },
            ]}
          >
            <Input
              prefix={
                <UserOutlined />
              }
              placeholder="Tên đăng nhập"
              size="large"
            />
          </Form.Item>

          <Form.Item
            name="password"
            rules={[
              {
                required: true,
                message:
                  "Nhập mật khẩu!",
              },
              {
                min: 6,
                message:
                  "Mật khẩu tối thiểu 6 ký tự!",
              },
            ]}
          >
            <Input.Password
              prefix={
                <LockOutlined />
              }
              placeholder="Mật khẩu"
              size="large"
            />
          </Form.Item>

          <Form.Item
            name="confirmPassword"
            dependencies={[
              "password",
            ]}
            rules={[
              {
                required: true,
                message:
                  "Xác nhận mật khẩu!",
              },

              ({
                getFieldValue,
              }) => ({
                validator(
                  _,
                  value
                ) {

                  if (
                    !value ||
                    getFieldValue(
                      "password"
                    ) === value
                  ) {
                    return Promise.resolve();
                  }

                  return Promise.reject(
                    new Error(
                      "Mật khẩu không khớp!"
                    )
                  );
                },
              }),
            ]}
          >
            <Input.Password
              prefix={
                <LockOutlined />
              }
              placeholder="Nhập lại mật khẩu"
              size="large"
            />
          </Form.Item>

          <Form.Item>

            <Upload
              beforeUpload={(file) => {

                setAvatar(file);

                return false;
              }}

              maxCount={1}
            >

              <Button
                icon={
                  <UploadOutlined />
                }
                size="large"
                block
              >
                Chọn ảnh đại diện
              </Button>

            </Upload>

          </Form.Item>

          <Form.Item>

            <Button
              type="primary"
              htmlType="submit"
              block
              size="large"
              loading={loading}
              className="register-btn"
            >
              Đăng ký
            </Button>

          </Form.Item>

        </Form>

        <div className="register-footer">

          <p>
            Đã có tài khoản?
            {" "}
            <Link to="/login">
              Đăng nhập ngay
            </Link>
          </p>

        </div>

      </Card>

    </div>
  );
}