import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import axiosInstance from "../api/axiosInstance";

export default function ForgotPassword() {
  const navigate = useNavigate();
  const [step, setStep] = useState(1); // 1 = request OTP, 2 = enter OTP + new password
  const [email, setEmail] = useState("");
  const [otp, setOtp] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [error, setError] = useState("");
  const [info, setInfo] = useState("");
  const [loading, setLoading] = useState(false);

  const requestOtp = async (e) => {
    e.preventDefault();
    setError(""); setInfo("");
    setLoading(true);
    try {
      await axiosInstance.post("/users/forgot-password", { email });
      setInfo("If this email is registered, an OTP has been sent to it.");
      setStep(2);
    } catch (err) {
      setError(err.response?.data?.message || "Could not send OTP. Please check the email and try again.");
    } finally {
      setLoading(false);
    }
  };

  const resetPassword = async (e) => {
    e.preventDefault();
    setError(""); setInfo("");
    setLoading(true);
    try {
      await axiosInstance.post("/users/reset-password", { email, otp, newPassword });
      setInfo("Password reset successfully! Redirecting to login…");
      setTimeout(() => navigate("/login"), 1500);
    } catch (err) {
      setError(err.response?.data?.message || "Could not reset password. Check the OTP and try again.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-card">
      <h2>Reset Password</h2>

      {step === 1 && (
        <form onSubmit={requestOtp}>
          <p className="hint">Enter your registered email — we'll send a one-time code to reset your password.</p>
          <label>Email</label>
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          {error && <div className="error-msg">{error}</div>}
          {info && <div className="success-msg">{info}</div>}
          <button className="btn btn-primary" style={{ width: "100%", marginTop: 20 }} disabled={loading}>
            {loading ? "Sending…" : "Send OTP"}
          </button>
        </form>
      )}

      {step === 2 && (
        <form onSubmit={resetPassword}>
          <p className="hint">Enter the 6-digit OTP sent to <strong>{email}</strong> and choose a new password.</p>
          <label>OTP</label>
          <input value={otp} onChange={(e) => setOtp(e.target.value)} maxLength={6} required />
          <label>New Password</label>
          <input type="password" minLength={6} value={newPassword} onChange={(e) => setNewPassword(e.target.value)} required />
          {error && <div className="error-msg">{error}</div>}
          {info && <div className="success-msg">{info}</div>}
          <button className="btn btn-primary" style={{ width: "100%", marginTop: 20 }} disabled={loading}>
            {loading ? "Resetting…" : "Reset Password"}
          </button>
          <button type="button" className="btn btn-outline-dark" style={{ width: "100%", marginTop: 10 }} onClick={() => setStep(1)}>
            Use a different email
          </button>
        </form>
      )}

      <p style={{ textAlign: "center", marginTop: 16, fontSize: 14 }}>
        <Link to="/login" style={{ color: "var(--maroon)", fontWeight: 600 }}>Back to Login</Link>
      </p>
    </div>
  );
}
