import React from "react";
import { Layout } from "antd";
import "./AppFooter.scss";

const { Footer } = Layout;

const AppFooter = () => {
  return (
    <Footer className="app-footer">
      <div className="footer-content">
        <div className="left">
          <h3>LMS - Hệ thống học liệu số</h3>
          <p>Quản lý tài liệu, khóa học, bài kiểm tra và thanh toán</p>
        </div>

        <div className="right">
          <p>Email: support@lms.edu.vn</p>
          <p>Hotline: 0123 456 789</p>
        </div>
      </div>

      <div className="copyright">
        © 2026 LMS System - All rights reserved
      </div>
    </Footer>
  );
};

export default AppFooter;