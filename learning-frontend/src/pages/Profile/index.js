import "./Profile.scss";

import {
    Card,
    Avatar,
    Typography,
    Row,
    Col,
    Tag,
    Button,
    Divider,
    Spin,
    message,
    Modal,
    Form,
    Input,
} from "antd";

import {
    UserOutlined,
    MailOutlined,
    IdcardOutlined,
    BookOutlined,
    LockOutlined,
} from "@ant-design/icons";

import { useEffect, useState } from "react";

import API from "../../configs/Apis";

import AppFooter from "../../components/common/Footer/AppFooter";
import AppHeader from "../../components/common/Header/AppHeader";

const { Title, Text } = Typography;

const Profile = () => {

    const [user, setUser] =
        useState(null);

    const [loading, setLoading] =
        useState(true);

    const [
        openPasswordModal,
        setOpenPasswordModal,
    ] = useState(false);

    const [
        passwordLoading,
        setPasswordLoading,
    ] = useState(false);

    const [form] = Form.useForm();


    const loadProfile = async () => {

        try {

            const res = await API.get(
                "/secure/profile"
            );

            setUser(res.data);

        } catch (err) {

            console.error(err);

            message.error(
                "Không thể tải thông tin cá nhân!"
            );

        } finally {

            setLoading(false);
        }
    };

    useEffect(() => {

        loadProfile();

    }, []);


    const handleChangePassword =
        async (values) => {

            if (
                values.newPassword !==
                values.confirmPassword
            ) {

                message.error(
                    "Xác nhận mật khẩu không khớp!"
                );

                return;
            }

            try {

                setPasswordLoading(true);

                await API.post(
                    "/secure/change-password",
                    {
                        oldPassword:
                            values.oldPassword,

                        newPassword:
                            values.newPassword,
                    }
                );

                message.success(
                    "Đổi mật khẩu thành công!"
                );

                setOpenPasswordModal(false);

                form.resetFields();

            } catch (err) {

                console.log(err);

                message.error(
                    err?.response?.data ||
                    "Đổi mật khẩu thất bại!"
                );

            } finally {

                setPasswordLoading(false);
            }
        };


    if (loading) {

        return (
            <>
                <AppHeader />

                <div className="profile-loading">
                    <Spin size="large" />
                </div>

                <AppFooter />
            </>
        );
    }

    return (
        <>
            <AppHeader />

            <div className="profile-page">

                <div className="profile-banner">
                    <div className="overlay"></div>
                </div>

                <div className="profile-container">

                    <Card className="profile-card">

                        <Row gutter={[32, 32]}>

                            <Col xs={24} md={8}>

                                <div className="profile-left">

                                    <Avatar
                                        size={170}
                                        src={user?.avatar}
                                        icon={
                                            <UserOutlined />
                                        }
                                        className="profile-avatar"
                                    />

                                    <Title
                                        level={2}
                                        className="profile-name"
                                    >
                                        {
                                            user?.fullName ||
                                            "Chưa cập nhật"
                                        }
                                    </Title>

                                    <Text className="profile-username">
                                        @
                                        {user?.username}
                                    </Text>

                                    <Tag
                                        color="blue"
                                        className="role-tag"
                                    >
                                        {
                                            user?.roleId?.name ===
                                            "STUDENT"
                                                ? "Học viên"
                                                : user?.roleId?.name
                                        }
                                    </Tag>

                                    <Button
                                        type="primary"
                                        icon={
                                            <LockOutlined />
                                        }
                                        size="large"
                                        className="edit-btn"
                                        onClick={() =>
                                            setOpenPasswordModal(
                                                true
                                            )
                                        }
                                    >
                                        Đổi mật khẩu
                                    </Button>

                                </div>

                            </Col>

                            <Col xs={24} md={16}>

                                <div className="profile-right">

                                    <Title level={3}>
                                         {
                                                    user?.roleId?.name ===
                                                    "STUDENT"
                                                        ? "Thông tin học viên"
                                                        :  "Thông tin giảng viên"
                                                }
                                    </Title>

                                    <Divider />

                                    <div className="info-item">

                                        <div className="info-icon">
                                            <UserOutlined />
                                        </div>

                                        <div>

                                            <Text className="label">
                                                Họ và tên
                                            </Text>

                                            <Title level={5}>
                                                {
                                                    user?.fullName ||
                                                    "Chưa cập nhật"
                                                }
                                            </Title>

                                        </div>

                                    </div>

                                    <div className="info-item">

                                        <div className="info-icon">
                                            <MailOutlined />
                                        </div>

                                        <div>

                                            <Text className="label">
                                                Địa chỉ email
                                            </Text>

                                            <Title level={5}>
                                                {
                                                    user?.email ||
                                                    "Chưa cập nhật"
                                                }
                                            </Title>

                                        </div>

                                    </div>

                                    <div className="info-item">

                                        <div className="info-icon">
                                            <IdcardOutlined />
                                        </div>

                                        <div>

                                            <Text className="label">
                                                Tên đăng nhập
                                            </Text>

                                            <Title level={5}>
                                                {
                                                    user?.username
                                                }
                                            </Title>

                                        </div>

                                    </div>

                                    <div className="info-item">

                                        <div className="info-icon">
                                            <BookOutlined />
                                        </div>

                                        <div>

                                            <Text className="label">
                                                Vai trò học tập
                                            </Text>

                                            <Title level={5}>
                                                {
                                                    user?.roleId?.name ===
                                                    "STUDENT"
                                                        ? "Học viên"
                                                        : user?.roleId?.name
                                                }
                                            </Title>

                                        </div>

                                    </div>

                                </div>

                            </Col>

                        </Row>

                    </Card>

                </div>

            </div>


            <Modal
                title="Đổi mật khẩu"
                open={openPasswordModal}
                onCancel={() =>
                    setOpenPasswordModal(false)
                }
                footer={null}
                centered
            >

                <Form
                    layout="vertical"
                    form={form}
                    onFinish={
                        handleChangePassword
                    }
                >

                    <Form.Item
                        label="Mật khẩu cũ"
                        name="oldPassword"
                        rules={[
                            {
                                required: true,
                                message:
                                    "Nhập mật khẩu cũ!",
                            },
                        ]}
                    >

                        <Input.Password
                            placeholder="Nhập mật khẩu cũ"
                        />

                    </Form.Item>

                    <Form.Item
                        label="Mật khẩu mới"
                        name="newPassword"
                        rules={[
                            {
                                required: true,
                                message:
                                    "Nhập mật khẩu mới!",
                            },
                            {
                                min: 6,
                                message:
                                    "Mật khẩu tối thiểu 6 ký tự!",
                            },
                        ]}
                    >

                        <Input.Password
                            placeholder="Nhập mật khẩu mới"
                        />

                    </Form.Item>

                    <Form.Item
                        label="Xác nhận mật khẩu"
                        name="confirmPassword"
                        rules={[
                            {
                                required: true,
                                message:
                                    "Xác nhận mật khẩu!",
                            },
                        ]}
                    >

                        <Input.Password
                            placeholder="Nhập lại mật khẩu"
                        />

                    </Form.Item>

                    <Button
                        type="primary"
                        htmlType="submit"
                        block
                        loading={passwordLoading}
                    >
                        Cập nhật mật khẩu
                    </Button>

                </Form>

            </Modal>

            <AppFooter />
        </>
    );
};

export default Profile;