import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

export default function Login() {
  const { login, logout } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: "", password: "" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) =>
    setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const loggedInUser = await login(form.email, form.password);
      if (
        loggedInUser.userRole === "ADMIN" ||
        loggedInUser.userRole === "SUPER_ADMIN"
      ) {
        // This page is for devotees only - admins have their own login so the
        // two experiences stay clearly separated.
        logout();
        setError(
          "This account is an admin account. Please use the Temple Admin login instead.",
        );
        return;
      }
      navigate("/dashboard");
    } catch (err) {
      setError(err.response?.data?.message || "Invalid email or password");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-card">
      <h2>Devotee Login</h2>
      <form onSubmit={handleSubmit}>
        <label>Email</label>
        <input
          name="email"
          type="email"
          value={form.email}
          onChange={handleChange}
          required
        />
        <label>Password</label>
        <input
          name="password"
          type="password"
          value={form.password}
          onChange={handleChange}
          required
        />
        {error && <div className="error-msg">{error}</div>}
        <button
          className="btn btn-primary"
          style={{ width: "100%", marginTop: 20 }}
          disabled={loading}
        >
          {loading ? "Signing in..." : "Login"}
        </button>
      </form>
      <p style={{ textAlign: "center", marginTop: 16, fontSize: 14 }}>
        New devotee?{" "}
        <Link
          to="/register"
          style={{ color: "var(--maroon)", fontWeight: 600 }}
        >
          Create an account
        </Link>
      </p>
      <p style={{ textAlign: "center", marginTop: 8, fontSize: 13.5 }}>
        <Link
          to="/forgot-password"
          style={{ color: "var(--teal)", fontWeight: 600 }}
        >
          Forgot your password?
        </Link>
      </p>
      <p style={{ textAlign: "center", marginTop: 8, fontSize: 13.5 }}>
        <Link to="/admin/login" style={{ color: "#8a7d6f" }}>
          Temple Admin? Login here →
        </Link>
      </p>
    </div>
  );
}
