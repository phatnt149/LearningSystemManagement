import Login from "../pages/auth/Login";
import CourseDetail from "../pages/courses/CourseDetail";
import MyCourses from "../pages/courses/MyCourses";
import Home from "../pages/home";
import Materials from "../pages/materials";
import Quiz from "../pages/quizzes";
import StudentScores from "../pages/StudentScores";
import Cart from "../pages/cart";
import PrivateRoute from "./PrivateRoute";
import Payment from "../pages/Payment";
import Dashboard from "../pages/Dashboard";
import Profile from "../pages/Profile";
import Register from "../pages/auth/Register";
import LecturerDashboard from "../pages/LecturerDashboard";

export const router = [
  {
    path: "/login",
    element: <Login />,
  },
  {
    path: "/register",
    element: <Register />,
  },
  {
    path: "/",
    element: (
      <PrivateRoute>
        <Home />
      </PrivateRoute>
    ),
  },
  {
    path: "/courses/:id",
    element: (
      <PrivateRoute>
        <CourseDetail />
      </PrivateRoute>
    ),
  },
  {
    path: "/courses",
    element: (
      <PrivateRoute>
        <MyCourses />
      </PrivateRoute>
    ),
  }
  ,
  {
    path: "/quiz",
    element: (
      <PrivateRoute>
        <Quiz />
      </PrivateRoute>
    ),
  },
  {
    path: "/studentscores",
    element: (
      <PrivateRoute>
        <StudentScores />
      </PrivateRoute>
    ),
  },
  {
    path: "/materials",
    element: (
      <PrivateRoute>
        <Materials />
      </PrivateRoute>
    ),
  },
  {
    path: "/cart",
    element: (
      <PrivateRoute>
        <Cart />
      </PrivateRoute>
    ),
  },
  {
    path: "/payment",
    element: (
      <PrivateRoute>
        <Payment />
      </PrivateRoute>
    ),
  }
  ,
  {
    path: "/dashboard",
    element: (
      <PrivateRoute>
        <Dashboard />
      </PrivateRoute>
    ),
  } , {
    path: "/lecturerdashboard",
    element: (
      <PrivateRoute>
        <LecturerDashboard />
      </PrivateRoute>
    ),
  } ,
  {
    path: "/profile",
    element: (
      <PrivateRoute>
        <Profile />
      </PrivateRoute>
    ),
  }
];