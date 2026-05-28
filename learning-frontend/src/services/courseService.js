import API from "./api";

export const getMyCourses = async () => {
  const res = await API.get("/secure/courses");
  return res.data;
};