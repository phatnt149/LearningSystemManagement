import React from "react";
import { Form, Input, Button, Select, Card, Typography, message } from "antd";
import { UserOutlined, LockOutlined } from "@ant-design/icons";
import axios from "axios";
import "./Login.scss";
import { Link, useNavigate } from "react-router-dom";

const { Option } = Select;
const { Title } = Typography;

export default function Login() {
  const navigate = useNavigate();

  const onFinish = async (values) => {
    try {
      const res = await axios.post(
        "http://localhost:8080/LearningSystem/api/login",
        {
          username: values.username,
          password: values.password
        }
      );

      const { token, role} = res.data;

      if (!token) {
        message.error("Không nhận được token!");
        return;
      }

      if (values.role !== role) {
        message.error("Bạn chọn sai vai trò!");
        return;
      }

      localStorage.setItem("token", token);
      localStorage.setItem("role", role);

      message.success("Đăng nhập thành công!");

      navigate("/");

    } catch (err) {
      console.log("LOGIN ERROR:", err.response);
      message.error("Sai tài khoản hoặc mật khẩu!");
    }
  };

  return (
    <div className="login-container">
      <Card className="login-card">
        <div className="login-header">
          <img
            src="https://cdn-icons-png.flaticon.com/512/3135/3135715.png"
            alt="logo"
          />
          <Title level={4}>HỆ THỐNG HỌC LIỆU SỐ</Title>
          <p>Đăng nhập</p>
        </div>

        <Form layout="vertical" onFinish={onFinish}>
          
          <Form.Item name="role" initialValue="STUDENT">
            <Select>
              <Option value="STUDENT">Sinh viên</Option>
              <Option value="LECTURER">Giảng viên</Option>
            </Select>
          </Form.Item>

          <Form.Item
            name="username"
            rules={[{ required: true, message: "Nhập tài khoản!" }]}
          >
            <Input
              prefix={<UserOutlined />}
              placeholder="Tài khoản"
            />
          </Form.Item>

          <Form.Item
            name="password"
            rules={[{ required: true, message: "Nhập mật khẩu!" }]}
          >
            <Input.Password
              prefix={<LockOutlined />}
              placeholder="Mật khẩu"
            />
          </Form.Item>

          <Form.Item>
            <Button
              type="primary"
              htmlType="submit"
              block
              className="login-btn"
            >
              Đăng nhập
            </Button>
          </Form.Item>
        </Form>

        <div className="login-footer">
          <p>Quên mật khẩu? Liên hệ giảng viên / admin</p>
          <p>Bạn chưa có tài khoản? <Link to="/register">Đăng ký ngay</Link></p>
        </div>
      </Card>
    </div>
  );
}