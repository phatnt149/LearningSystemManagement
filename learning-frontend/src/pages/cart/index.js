import React, {
  useMemo,
  useState,
} from "react";

import {
  Row,
  Col,
  Card,
  Typography,
  Button,
  Empty,
  Divider,
  message,
  Tag,
  Modal,
  Upload,
} from "antd";

import {
  DeleteOutlined,
  ShoppingCartOutlined,
  BookOutlined,
  UserOutlined,
  CreditCardOutlined,
  UploadOutlined,
} from "@ant-design/icons";

import {
  useDispatch,
  useSelector,
} from "react-redux";

import {
  removeCart,
  clearCart,
} from "../../components/actions";

import API from "../../configs/Apis";

import AppHeader from "../../components/common/Header/AppHeader";
import AppFooter from "../../components/common/Footer/AppFooter";

import "./cart.scss";

const { Title, Text } = Typography;

const Cart = () => {
  const dispatch = useDispatch();

  const cartItems = useSelector(
    (state) => state.cartReducer
  );

  const [openPayment, setOpenPayment] =
    useState(false);

  const [loading, setLoading] =
    useState(false);

  const [paymentImage, setPaymentImage] =
    useState(null);

  const totalPrice = useMemo(() => {
    return cartItems.reduce(
      (sum, item) =>
        sum + item.price,
      0
    );
  }, [cartItems]);

  const handleRemove = (id) => {
    dispatch(removeCart(id));

    message.success(
      "Đã xóa khóa học khỏi giỏ hàng"
    );
  };

  const handleClearCart = () => {
    dispatch(clearCart());

    message.success(
      "Đã xóa toàn bộ giỏ hàng"
    );
  };

  const handleOpenPayment = () => {
    if (cartItems.length === 0) {
      message.warning(
        "Giỏ hàng đang trống"
      );
      return;
    }

    setOpenPayment(true);
  };

  const uploadProps = {
    beforeUpload: (file) => {
      setPaymentImage(file);
      return false;
    },

    maxCount: 1,
  };

  const handleSubmitPayment =
    async () => {
      try {
        if (!paymentImage) {
          message.error(
            "Vui lòng tải ảnh chuyển khoản"
          );
          return;
        }

        setLoading(true);

        for (let item of cartItems) {
          const formData =
            new FormData();

          formData.append(
            "courseId",
            item.id
          );

          formData.append(
            "amount",
            item.price
          );

          formData.append(
            "method",
            "BANKING"
          );

          formData.append(
            "image",
            paymentImage
          );

          await API.post(
            "/secure/payments",
            formData,
            {
              headers: {
                "Content-Type":
                  "multipart/form-data",
              },
            }
          );
        }

        message.success(
          "Đã gửi thanh toán thành công"
        );

        dispatch(clearCart());

        setOpenPayment(false);

        setPaymentImage(null);

      } catch (err) {
        console.error(err);

        message.error(
          "Không thể gửi thanh toán"
        );
      } finally {
        setLoading(false);
      }
    };

  return (
    <>
      <AppHeader />

      <div className="cart-page">
        <div className="cart-container">

          <div className="cart-header">
            <div>
              <Title level={2}>
                <ShoppingCartOutlined />
                {" "}
                Giỏ hàng khóa học
              </Title>

              <Text>
                Bạn có{" "}
                <strong>
                  {cartItems.length}
                </strong>{" "}
                khóa học trong giỏ hàng
              </Text>
            </div>

            {cartItems.length > 0 && (
              <Button
                danger
                size="large"
                onClick={
                  handleClearCart
                }
              >
                Xóa tất cả
              </Button>
            )}
          </div>

          {cartItems.length === 0 ? (
            <Card className="empty-card">
              <Empty
                description="Chưa có khóa học nào trong giỏ hàng"
              />
            </Card>
          ) : (
            <Row gutter={[28, 28]}>

              <Col
                xs={24}
                lg={16}
              >
                <div className="cart-list">

                  {cartItems.map(
                    (item) => (
                      <Card
                        key={item.id}
                        className="cart-item"
                        bordered={false}
                      >
                        <div className="item-content">

                          <div className="course-info">

                            <Tag color="blue">
                              Premium Course
                            </Tag>

                            <Title
                              level={4}
                              className="course-title"
                            >
                              {item.name}
                            </Title>

                            <div className="meta">
                              <span>
                                <UserOutlined />

                                {
                                  item
                                    ?.lecturerId
                                    ?.fullName
                                }
                              </span>

                              <span>
                                <BookOutlined />

                                {
                                  item
                                    ?.subjectId
                                    ?.name
                                }
                              </span>
                            </div>

                            <Text className="desc">
                              {
                                item.description
                              }
                            </Text>
                          </div>

                          <div className="course-right">

                            <div className="price">
                              {item.price?.toLocaleString()}
                              đ
                            </div>

                            <Button
                              danger
                              icon={
                                <DeleteOutlined />
                              }
                              onClick={() =>
                                handleRemove(
                                  item.id
                                )
                              }
                            >
                              Xóa
                            </Button>
                          </div>
                        </div>
                      </Card>
                    )
                  )}
                </div>
              </Col>

              <Col
                xs={24}
                lg={8}
              >
                <Card
                  className="summary-card"
                  bordered={false}
                >
                  <Title level={3}>
                    Thanh toán
                  </Title>

                  <Divider />

                  <div className="summary-row">
                    <Text>
                      Số khóa học
                    </Text>

                    <Text strong>
                      {
                        cartItems.length
                      }
                    </Text>
                  </div>

                  <div className="summary-row">
                    <Text>
                      Tổng tiền
                    </Text>

                    <Text strong>
                      {totalPrice.toLocaleString()}
                      đ
                    </Text>
                  </div>

                  <Divider />

                  <div className="summary-total">
                    <Text>
                      Thành tiền
                    </Text>

                    <Title level={2}>
                      {totalPrice.toLocaleString()}
                      đ
                    </Title>
                  </div>

                  <Button
                    type="primary"
                    size="large"
                    block
                    icon={
                      <CreditCardOutlined />
                    }
                    className="checkout-btn"
                    onClick={
                      handleOpenPayment
                    }
                  >
                    Thanh toán ngay
                  </Button>

                  <div className="secure-box">
                    🔒 Thanh toán bảo mật
                  </div>
                </Card>
              </Col>
            </Row>
          )}
        </div>
      </div>

      <Modal
        open={openPayment}
        footer={null}
        onCancel={() =>
          setOpenPayment(false)
        }
        width={600}
        centered
      >
        <div className="payment-modal">

          <Title level={3}>
            Thanh toán chuyển khoản
          </Title>

          <div className="qr-box">
            <img
              src="https://img.vietqr.io/image/MB-9699693979-compact2.png?amount=0&addInfo=Thanh%20toan%20khoa%20hoc&accountName=NGUYEN%20TIEN%20PHAT"
              alt="qr"
            />
          </div>

          <div className="bank-info">
            <div>
              <strong>
                Ngân hàng:
              </strong>{" "}
              MB BANK
            </div>

            <div>
              <strong>
                Số tài khoản:
              </strong>{" "}
              9699693979
            </div>

            <div>
              <strong>
                Chủ tài khoản:
              </strong>{" "}
              NGUYỄN TIẾN PHÁT
            </div>

            <div>
              <strong>
                Nội dung:
              </strong>{" "}
              Thanh toán khóa học
            </div>
          </div>

          <div className="upload-box">

            <Title level={5}>
              Tải ảnh đã chuyển khoản
            </Title>

            <Upload
              {...uploadProps}
            >
              <Button
                icon={
                  <UploadOutlined />
                }
              >
                Chọn ảnh
              </Button>
            </Upload>
          </div>

          <Button
            type="primary"
            size="large"
            block
            loading={loading}
            className="submit-payment-btn"
            onClick={
              handleSubmitPayment
            }
          >
            Xác nhận đã thanh toán
          </Button>
        </div>
      </Modal>

      <AppFooter />
    </>
  );
};

export default Cart;