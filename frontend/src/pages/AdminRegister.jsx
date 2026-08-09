import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";
import axiosInstance from "../api/axiosInstance";

export default function AdminRegister() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [genders, setGenders] = useState([]);
  const [form, setForm] = useState({
    firstName: "",
    lastName: "",
    email: "",
    password: "",
    mobileNo: "",
    gender: "",
    userRole: "ADMIN",
  });
  const [error, setError] = useState("");
  const [submitted, setSubmitted] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    axiosInstance
      .get("/metadata/genders")
      .then((res) => setGenders(res.data.data));
  }, []);

  const handleChange = (e) =>
    setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      await register(form);
      setSubmitted(true);
    } catch (err) {
      const data = err.response?.data;
      if (data?.data && typeof data.data === "object") {
        setError(Object.values(data.data).join(" · "));
      } else {
        setError(
          data?.message || "Registration failed. Please check your details.",
        );
      }
    } finally {
      setLoading(false);
    }
  };

  if (submitted) {
    return (
      <div className="admin-login-wrap">
        <div className="form-card admin-form-card">
          <span className="admin-badge">🛡 ADMIN ACCESS</span>
          <h2>Request Submitted 🙏</h2>
          <div className="success-msg">
            Your temple admin account request has been sent to the super admin
            for approval. You'll be able to log in once it's approved.
          </div>
          <button
            className="btn admin-btn-primary"
            style={{ width: "100%", marginTop: 20 }}
            onClick={() => navigate("/admin/login")}
          >
            Go to Admin Login
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="admin-login-wrap">
      <div className="form-card admin-form-card wide">
        <span className="admin-badge">🛡 ADMIN ACCESS</span>
        <h2>Register as Temple Admin</h2>
        <form onSubmit={handleSubmit}>
          <div className="form-row">
            <div>
              <label>First Name</label>
              <input
                name="firstName"
                value={form.firstName}
                onChange={handleChange}
                required
              />
            </div>
            <div>
              <label>Last Name</label>
              <input
                name="lastName"
                value={form.lastName}
                onChange={handleChange}
                required
              />
            </div>
          </div>
          <label>Email</label>
          <input
            name="email"
            type="email"
            value={form.email}
            onChange={handleChange}
            required
          />
          <div className="form-row">
            <div>
              <label>Mobile Number</label>
              <input
                name="mobileNo"
                value={form.mobileNo}
                onChange={handleChange}
                placeholder="10-digit, starts with 6-9"
                required
              />
            </div>
            <div>
              <label>Gender</label>
              <select
                name="gender"
                value={form.gender}
                onChange={handleChange}
                required
              >
                <option value="">Select</option>
                {genders.map((g) => (
                  <option key={g} value={g}>
                    {g}
                  </option>
                ))}
              </select>
            </div>
          </div>
          <label>Password</label>
          <input
            name="password"
            type="password"
            minLength={6}
            value={form.password}
            onChange={handleChange}
            required
          />

          {error && <div className="error-msg">{error}</div>}
          <p className="hint">
            Temple admin accounts require super admin approval before you can
            log in.
          </p>

          <button
            className="btn admin-btn-primary"
            style={{ width: "100%", marginTop: 20 }}
            disabled={loading}
          >
            {loading ? "Submitting request..." : "Register as Admin"}
          </button>
        </form>
        <p style={{ textAlign: "center", marginTop: 16, fontSize: 13.5 }}>
          <Link to="/admin/login" style={{ color: "#cbd5d6" }}>
            ← Already have an admin account? Login
          </Link>
        </p>
      </div>
    </div>
  );
}
