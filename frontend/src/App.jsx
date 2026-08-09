import { Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar.jsx";
import Footer from "./components/Footer.jsx";
import Landing from "./pages/Landing.jsx";
import Login from "./pages/Login.jsx";
import AdminLogin from "./pages/AdminLogin.jsx";
import Register from "./pages/Register.jsx";
import ForgotPassword from "./pages/ForgotPassword.jsx";
import Dashboard from "./pages/Dashboard.jsx";
import Profile from "./pages/Profile.jsx";
import Aarti from "./pages/Aarti.jsx";
import DarshanPass from "./pages/DarshanPass.jsx";
import PoojaBooking from "./pages/PoojaBooking.jsx";
import Accommodation from "./pages/Accommodation.jsx";
import Donation from "./pages/Donation.jsx";
import MyPayments from "./pages/MyPayments.jsx";
import AdminDashboard from "./pages/AdminDashboard.jsx";
import ProtectedRoute from "./routes/ProtectedRoute.jsx";
import AdminRegister from "./pages/AdminRegister.jsx";

export default function App() {
  return (
    <>
      <Navbar />
      <Routes>
        <Route path="/" element={<Landing />} />
        <Route path="/login" element={<Login />} />
        <Route path="/admin/login" element={<AdminLogin />} />
        <Route path="/register" element={<Register />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />

        <Route
          path="/dashboard"
          element={
            <ProtectedRoute blockAdmin>
              <Dashboard />
            </ProtectedRoute>
          }
        />
        <Route
          path="/profile"
          element={
            <ProtectedRoute>
              <Profile />
            </ProtectedRoute>
          }
        />
        <Route
          path="/aarti"
          element={
            <ProtectedRoute blockAdmin>
              <Aarti />
            </ProtectedRoute>
          }
        />
        <Route
          path="/darshan-pass"
          element={
            <ProtectedRoute blockAdmin>
              <DarshanPass />
            </ProtectedRoute>
          }
        />
        <Route
          path="/pooja-booking"
          element={
            <ProtectedRoute blockAdmin>
              <PoojaBooking />
            </ProtectedRoute>
          }
        />
        <Route
          path="/accommodation"
          element={
            <ProtectedRoute blockAdmin>
              <Accommodation />
            </ProtectedRoute>
          }
        />
        <Route
          path="/donation"
          element={
            <ProtectedRoute blockAdmin>
              <Donation />
            </ProtectedRoute>
          }
        />
        <Route
          path="/my-payments"
          element={
            <ProtectedRoute blockAdmin>
              <MyPayments />
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin"
          element={
            <ProtectedRoute adminOnly>
              <AdminDashboard />
            </ProtectedRoute>
          }
        />
        <Route path="/admin/login" element={<AdminLogin />} />
        <Route path="/admin/register" element={<AdminRegister />} />
      </Routes>
      <Footer />
    </>
  );
}
