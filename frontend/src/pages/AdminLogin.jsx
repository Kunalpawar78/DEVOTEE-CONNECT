import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

export default function AdminLogin() {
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
        loggedInUser.userRole !== "ADMIN" &&
        loggedInUser.userRole !== "SUPER_ADMIN"
      ) {
        // Keep the two experiences clearly separated - a devotee account
        // trying to sign in here is sent back to the regular login instead.
        logout();
        setError(
          "This is not an admin account. Please use the Devotee Login page instead.",
        );
        return;
      }
      navigate("/admin");
    } catch (err) {
      setError(err.response?.data?.message || "Invalid email or password");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="admin-login-wrap">
      <div className="form-card admin-form-card">
        <span className="admin-badge">🛡 ADMIN ACCESS</span>
        <h2>Temple Admin Login</h2>
        <form onSubmit={handleSubmit}>
          <label>Admin Email</label>
          <input
            name="email"
            type="email"
            value={form.email}
            onChange={handleChange}
            required
            autoFocus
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
            className="btn admin-btn-primary"
            style={{ width: "100%", marginTop: 20 }}
            disabled={loading}
          >
            {loading ? "Signing in..." : "Login as Admin"}
          </button>
        </form>
        <p style={{ textAlign: "center", marginTop: 16, fontSize: 13.5 }}>
          <Link
            to="/admin/register"
            style={{ color: "#cbd5d6", fontWeight: 600 }}
          >
            New Temple Admin? Register here →
          </Link>
        </p>
        <p style={{ textAlign: "center", marginTop: 10, fontSize: 13.5 }}>
          <Link to="/login" style={{ color: "#cbd5d6" }}>
            ← Not an admin? Devotee login
          </Link>
        </p>
      </div>
    </div>
  );
}
