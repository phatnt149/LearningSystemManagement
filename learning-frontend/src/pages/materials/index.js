import React, { useEffect, useState } from "react";

import {
  Card,
  Input,
  Select,
  Row,
  Col,
  Typography,
  Spin,
  Empty,
  Tag,
  Button,
  message,
  Pagination,
} from "antd";

import {
  FileTextOutlined,
  EyeOutlined,
  ReloadOutlined,
} from "@ant-design/icons";

import {
  getDocuments,
  getSubjects,
  getCategories,
  getLevels,
} from "../../configs/Apis";

import AppHeader from "../../components/common/Header/AppHeader";
import AppFooter from "../../components/common/Footer/AppFooter";

import "./materials.scss";

const { Title, Text } = Typography;
const { Option } = Select;

function Materials() {

  const [documents, setDocuments] = useState([]);

  const [subjects, setSubjects] = useState([]);
  const [categories, setCategories] = useState([]);
  const [levels, setLevels] = useState([]);

  const [loading, setLoading] = useState(false);

  const [keyword, setKeyword] = useState("");

  const [subjectId, setSubjectId] = useState(null);
  const [categoryId, setCategoryId] = useState(null);
  const [levelId, setLevelId] = useState(null);

  const [page, setPage] = useState(1);

  const [totalElements, setTotalElements] = useState(0);

  const pageSize = 8;


  useEffect(() => {
    loadMeta();
  }, []);


  useEffect(() => {
    setPage(1);
  }, [
    keyword,
    subjectId,
    categoryId,
    levelId,
  ]);


  useEffect(() => {
    loadDocuments(page);
  }, [
    page,
    keyword,
    subjectId,
    categoryId,
    levelId,
  ]);


  const loadMeta = async () => {
    try {
      const [s, c, l] = await Promise.all([
        getSubjects(),
        getCategories(),
        getLevels(),
      ]);

      setSubjects(s || []);
      setCategories(c || []);
      setLevels(l || []);

    } catch (err) {

      console.error(err);

      message.error(
        "Không tải được dữ liệu bộ lọc"
      );
    }
  };


  const loadDocuments = async (
    currentPage = page
  ) => {

    setLoading(true);

    try {

      const res = await getDocuments({
        kw: keyword?.trim() || "",
        subjectId,
        categoryId,
        levelId,
        page: currentPage,
        size: pageSize,
      });

      setDocuments(
        res.content || []
      );

      setTotalElements(
        res.totalElements || 0
      );

    } catch (err) {

      console.error(err);

      message.error(
        "Không tải được tài liệu"
      );

    } finally {

      setLoading(false);
    }
  };


  const handleSearch = () => {
    setPage(1);
  };


  const handleReset = () => {

    setKeyword("");

    setSubjectId(null);

    setCategoryId(null);

    setLevelId(null);

    setPage(1);
  };


  return (
    <>
      <AppHeader />

      <div className="materials-page">


        <div className="materials-hero">

          <div className="hero-content">

            <div className="hero-badge">
              📚 Digital Learning Library
            </div>

            <Title level={1}>
              Khám phá kho tài liệu học tập chất lượng cao
            </Title>

            <Text>
              Tìm kiếm tài liệu theo môn học,
              chủ đề, độ khó và từ khóa nhanh chóng.
            </Text>

          </div>

        </div>


        <div className="filter-wrapper">

          <div className="filter-bar">


            <Input.Search
              placeholder="Tìm kiếm tài liệu..."
              value={keyword}
              onChange={(e) =>
                setKeyword(e.target.value)
              }
              onSearch={handleSearch}
              allowClear
              enterButton="Tìm kiếm"
              size="large"
              className="search-input"
            />


            <Select
              placeholder="Môn học"
              allowClear
              size="large"
              value={subjectId}
              onChange={(value) =>
                setSubjectId(value)
              }
            >

              {subjects.map((s) => (
                <Option
                  key={s.id}
                  value={s.id}
                >
                  {s.name}
                </Option>
              ))}

            </Select>


            <Select
              placeholder="Chủ đề"
              allowClear
              size="large"
              value={categoryId}
              onChange={(value) =>
                setCategoryId(value)
              }
            >

              {categories.map((c) => (
                <Option
                  key={c.id}
                  value={c.id}
                >
                  {c.name}
                </Option>
              ))}

            </Select>


            <Select
              placeholder="Độ khó"
              allowClear
              size="large"
              value={levelId}
              onChange={(value) =>
                setLevelId(value)
              }
            >

              {levels.map((l) => (
                <Option
                  key={l.id}
                  value={l.id}
                >
                  {l.name}
                </Option>
              ))}

            </Select>


            <Button
              icon={<ReloadOutlined />}
              size="large"
              onClick={handleReset}
            >
              Reset
            </Button>

          </div>

        </div>


        <div className="materials-content">

          {loading ? (

            <div className="loading">
              <Spin size="large" />
            </div>

          ) : documents.length === 0 ? (

            <div className="empty-wrapper">
              <Empty description="Không có tài liệu phù hợp" />
            </div>

          ) : (

            <>

              <div className="result-count">
                <Text>
                  Tìm thấy
                  <strong> {totalElements} </strong>
                  tài liệu
                </Text>
              </div>


              <Row gutter={[24, 24]}>

                {documents.map((doc) => (

                  <Col
                    xs={24}
                    sm={12}
                    md={8}
                    lg={6}
                    key={doc.id}
                  >

                    <Card
                      hoverable
                      className="doc-card"
                      bordered={false}
                    >


                      <div className="doc-top">

                        <div className="doc-icon">
                          <FileTextOutlined />
                        </div>

                        <Tag color="blue">
                          {doc.type || "FILE"}
                        </Tag>

                      </div>


                      <Title
                        level={5}
                        className="doc-title"
                      >
                        {doc.title}
                      </Title>


                      <Text
                        type="secondary"
                        className="doc-desc"
                      >
                        {doc.description
                          ? doc.description
                          : "Không có mô tả"}
                      </Text>


                      <div className="doc-tags">

                        <Tag color="processing">
                          {doc.subjectId?.name}
                        </Tag>

                        <Tag color="success">
                          {doc.categoryId?.name}
                        </Tag>

                        <Tag color="warning">
                          {doc.levelId?.name}
                        </Tag>

                      </div>


                      <div className="doc-footer">

                        <Button
                          type="primary"
                          icon={<EyeOutlined />}
                          href={doc.fileUrl}
                          target="_blank"
                          block
                        >
                          Xem tài liệu
                        </Button>

                      </div>

                    </Card>

                  </Col>
                ))}

              </Row>


              <div className="pagination-wrapper">

                <Pagination
                  current={page}
                  pageSize={pageSize}
                  total={totalElements}
                  onChange={(p) => {
                    setPage(p);
                  }}
                  showSizeChanger={false}
                />

              </div>
            </>
          )}
        </div>
      </div>

      <AppFooter />
    </>
  );
}

export default Materials;