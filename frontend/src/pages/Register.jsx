import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";
import axiosInstance from "../api/axiosInstance";

export default function Register() {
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
    userRole: "USER",
  });
  const [error, setError] = useState("");
  const [registeredRole, setRegisteredRole] = useState(null); // null = not yet submitted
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
      setRegisteredRole(form.userRole);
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

  if (registeredRole === "USER") {
    return (
      <div className="form-card">
        <h2>Welcome 🙏</h2>
        <div className="success-msg">
          Your account has been created successfully. You can now log in.
        </div>
        <button
          className="btn btn-primary"
          style={{ width: "100%", marginTop: 20 }}
          onClick={() => navigate("/login")}
        >
          Go to Login
        </button>
      </div>
    );
  }

  return (
    <div className="form-card wide">
      <h2>Create Your Account</h2>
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

        <button
          className="btn btn-primary"
          style={{ width: "100%", marginTop: 20 }}
          disabled={loading}
        >
          {loading ? "Creating account..." : "Register"}
        </button>
      </form>
      <p style={{ textAlign: "center", marginTop: 16, fontSize: 14 }}>
        Already have an account?{" "}
        <Link to="/login" style={{ color: "var(--maroon)", fontWeight: 600 }}>
          Login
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
