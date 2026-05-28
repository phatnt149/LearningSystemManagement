import React, {
  useEffect,
  useState,
} from "react";

import {
  Card,
  Typography,
  Table,
  Tag,
  Spin,
  Empty,
  Row,
  Col,
  Statistic,
  message,
  Button,
  Modal,
  Image,
} from "antd";

import {
  CreditCardOutlined,
  CheckCircleOutlined,
  ClockCircleOutlined,
  CloseCircleOutlined,
  EyeOutlined,
  DollarOutlined,
  ShoppingCartOutlined,
} from "@ant-design/icons";

import API from "../../configs/Apis";

import AppHeader from "../../components/common/Header/AppHeader";
import AppFooter from "../../components/common/Footer/AppFooter";

import "./Payment.scss";

const { Title, Text } = Typography;

const Payment = () => {
  const [payments, setPayments] =
    useState([]);

  const [loading, setLoading] =
    useState(true);

  const [previewOpen, setPreviewOpen] =
    useState(false);

  const [previewImage, setPreviewImage] =
    useState("");



  const fetchPayments = async () => {
    try {
      setLoading(true);

      const res = await API.get(
        "/secure/payments/my"
      );

      setPayments(res.data);
    } catch (err) {
      console.error(err);

      message.error(
        "Không thể tải lịch sử thanh toán"
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchPayments();
  }, []);


  const totalPaid = payments
    .filter(
      (item) =>
        item.status === "PAID"
    )
    .reduce(
      (sum, item) =>
        sum + Number(item.amount),
      0
    );

  const totalPending =
    payments.filter(
      (item) =>
        item.status === "PENDING"
    ).length;

  const totalCourses =
    payments.length;


  const renderStatus = (status) => {
    switch (status) {
      case "PAID":
        return (
          <Tag
            icon={
              <CheckCircleOutlined />
            }
            color="success"
          >
            Đã thanh toán
          </Tag>
        );

      case "PENDING":
        return (
          <Tag
            icon={
              <ClockCircleOutlined />
            }
            color="warning"
          >
            Đang chờ duyệt
          </Tag>
        );

      case "REJECTED":
        return (
          <Tag
            icon={
              <CloseCircleOutlined />
            }
            color="error"
          >
            Bị từ chối
          </Tag>
        );

      default:
        return (
          <Tag>
            {status}
          </Tag>
        );
    }
  };



  const columns = [
    {
      title: "Khóa học",
      dataIndex: "courseId",
      key: "course",

      render: (course) => (
        <div>
          <div className="course-name">
            {course?.name}
          </div>

          <Text type="secondary">
            {
              course?.subjectId
                ?.name
            }
          </Text>
        </div>
      ),
    },

    {
      title: "Số tiền",
      dataIndex: "amount",
      key: "amount",

      render: (amount) => (
        <Text strong>
          {Number(
            amount
          ).toLocaleString()}
          đ
        </Text>
      ),
    },

    {
      title:
        "Phương thức",
      dataIndex: "method",
      key: "method",

      render: (method) => (
        <Tag color="blue">
          {method}
        </Tag>
      ),
    },

    {
      title:
        "Trạng thái",
      dataIndex: "status",
      key: "status",

      render: (status) =>
        renderStatus(status),
    },

    {
      title: "Minh chứng",
      dataIndex:
        "paymentImage",
      key: "paymentImage",

      render: (image) =>
        image ? (
          <Button
            icon={<EyeOutlined />}
            onClick={() => {
              setPreviewImage(
                image
              );

              setPreviewOpen(
                true
              );
            }}
          >
            Xem ảnh
          </Button>
        ) : (
          <Text type="secondary">
            Không có
          </Text>
        ),
    },

    {
      title:
        "Ngày tạo",
      dataIndex:
        "createdAt",
      key: "createdAt",

      render: (date) => {
        if (!date)
          return "--";

        return new Date(
          date
        ).toLocaleString(
          "vi-VN"
        );
      },
    },
  ];

  return (
    <>
      <AppHeader />

      <div className="payment-page">
        <div className="payment-container">

          <div className="page-header">
            <div>
              <Title level={2}>
                <CreditCardOutlined />
                {" "}
                Lịch sử thanh toán
              </Title>

              <Text>
                Theo dõi trạng thái
                thanh toán khóa học
              </Text>
            </div>
          </div>

          <Row
            gutter={[24, 24]}
            className="stats-row"
          >
            <Col
              xs={24}
              md={8}
            >
              <Card className="stats-card">
                <Statistic
                  title="Tổng khóa học"
                  value={
                    totalCourses
                  }
                  prefix={
                    <ShoppingCartOutlined />
                  }
                />
              </Card>
            </Col>

            <Col
              xs={24}
              md={8}
            >
              <Card className="stats-card">
                <Statistic
                  title="Đã thanh toán"
                  value={totalPaid}
                  suffix="đ"
                  prefix={
                    <DollarOutlined />
                  }
                />
              </Card>
            </Col>

            <Col
              xs={24}
              md={8}
            >
              <Card className="stats-card">
                <Statistic
                  title="Chờ xác nhận"
                  value={
                    totalPending
                  }
                  prefix={
                    <ClockCircleOutlined />
                  }
                />
              </Card>
            </Col>
          </Row>

          {loading ? (
            <div className="loading-box">
              <Spin size="large" />
            </div>
          ) : payments.length ===
            0 ? (
            <Card className="empty-card">
              <Empty
                description="Bạn chưa có giao dịch nào"
              />
            </Card>
          ) : (
            <Card className="table-card">
              <Table
                columns={columns}
                dataSource={
                  payments
                }
                rowKey="id"
                pagination={{
                  pageSize: 6,
                }}
              />
            </Card>
          )}
        </div>
      </div>

      <Modal
        open={previewOpen}
        footer={null}
        onCancel={() =>
          setPreviewOpen(false)
        }
        width={800}
      >
        <Image
          src={previewImage}
          width="100%"
        />
      </Modal>

      <AppFooter />
    </>
  );
};

export default Payment;