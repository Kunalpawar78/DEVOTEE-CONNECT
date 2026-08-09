import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import { useAuth } from "../context/AuthContext.jsx";

export default function Profile() {
  const { user, refreshProfile } = useAuth();
  const [tab, setTab] = useState("profile");

  return (
    <section className="section container">
      <h2>My Profile</h2>
      <div className="tabs">
        <div className={`tab ${tab === "profile" ? "active" : ""}`} onClick={() => setTab("profile")}>Profile Details</div>
        <div className={`tab ${tab === "password" ? "active" : ""}`} onClick={() => setTab("password")}>Change Password</div>
        <div className={`tab ${tab === "address" ? "active" : ""}`} onClick={() => setTab("address")}>My Addresses</div>
      </div>

      {tab === "profile" && <ProfileForm user={user} refreshProfile={refreshProfile} />}
      {tab === "password" && <PasswordForm />}
      {tab === "address" && <AddressBook />}
    </section>
  );
}

function ProfileForm({ user, refreshProfile }) {
  const [form, setForm] = useState({ firstName: "", lastName: "", mobileNo: "", gender: "" });
  const [genders, setGenders] = useState([]);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    setForm({
      firstName: user.firstName || "",
      lastName: user.lastName || "",
      mobileNo: user.mobileNo || "",
      gender: user.gender || "",
    });
    axiosInstance.get("/metadata/genders").then((res) => setGenders(res.data.data));
  }, [user]);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(""); setSuccess("");
    try {
      await axiosInstance.put("/users/me", form);
      await refreshProfile();
      setSuccess("Profile updated successfully.");
    } catch (err) {
      setError(err.response?.data?.message || "Could not update profile.");
    }
  };

  return (
    <div className="panel" style={{ maxWidth: 520 }}>
      <form onSubmit={handleSubmit}>
        <div className="form-row">
          <div><label>First Name</label><input name="firstName" value={form.firstName} onChange={handleChange} required /></div>
          <div><label>Last Name</label><input name="lastName" value={form.lastName} onChange={handleChange} required /></div>
        </div>
        <label>Email (read-only)</label>
        <input value={user.email} disabled />
        <div className="form-row">
          <div><label>Mobile Number</label><input name="mobileNo" value={form.mobileNo} onChange={handleChange} required /></div>
          <div>
            <label>Gender</label>
            <select name="gender" value={form.gender} onChange={handleChange}>
              {genders.map((g) => <option key={g} value={g}>{g}</option>)}
            </select>
          </div>
        </div>
        {error && <div className="error-msg">{error}</div>}
        {success && <div className="success-msg">{success}</div>}
        <button className="btn btn-primary" style={{ marginTop: 16 }}>Save Changes</button>
      </form>
    </div>
  );
}

function PasswordForm() {
  const [form, setForm] = useState({ currentPassword: "", newPassword: "" });
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(""); setSuccess("");
    try {
      await axiosInstance.put("/users/change-password", form);
      setSuccess("Password changed successfully.");
      setForm({ currentPassword: "", newPassword: "" });
    } catch (err) {
      setError(err.response?.data?.message || "Could not change password.");
    }
  };

  return (
    <div className="panel" style={{ maxWidth: 420 }}>
      <form onSubmit={handleSubmit}>
        <label>Current Password</label>
        <input type="password" name="currentPassword" value={form.currentPassword} onChange={handleChange} required />
        <label>New Password</label>
        <input type="password" name="newPassword" minLength={6} value={form.newPassword} onChange={handleChange} required />
        {error && <div className="error-msg">{error}</div>}
        {success && <div className="success-msg">{success}</div>}
        <button className="btn btn-primary" style={{ marginTop: 16 }}>Change Password</button>
      </form>
    </div>
  );
}

function AddressBook() {
  const [addresses, setAddresses] = useState([]);
  const [addressTypes, setAddressTypes] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState({ addressLine1: "", addressLine2: "", city: "", state: "", pincode: "", country: "India", addressType: "" });
  const [error, setError] = useState("");

  const load = () => axiosInstance.get("/address/my").then((res) => setAddresses(res.data.data));

  useEffect(() => {
    load();
    axiosInstance.get("/metadata/address-types").then((res) => setAddressTypes(res.data.data));
  }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const resetForm = () => {
    setForm({ addressLine1: "", addressLine2: "", city: "", state: "", pincode: "", country: "India", addressType: "" });
    setEditingId(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      if (editingId) {
        await axiosInstance.put(`/address/${editingId}`, form);
      } else {
        await axiosInstance.post("/address", form);
      }
      resetForm();
      load();
    } catch (err) {
      setError(err.response?.data?.message || "Could not save address.");
    }
  };

  const handleEdit = (addr) => {
    setEditingId(addr.id);
    setForm({
      addressLine1: addr.addressLine1, addressLine2: addr.addressLine2 || "", city: addr.city,
      state: addr.state, pincode: addr.pincode, country: addr.country, addressType: addr.addressType,
    });
  };

  const handleDelete = async (id) => {
    await axiosInstance.delete(`/address/${id}`);
    load();
  };

  return (
    <div>
      <form onSubmit={handleSubmit} className="panel">
        <h3>{editingId ? "Edit Address" : "Add New Address"}</h3>
        <div className="form-row">
          <div><label>Address Line 1</label><input name="addressLine1" value={form.addressLine1} onChange={handleChange} required /></div>
          <div><label>Address Line 2</label><input name="addressLine2" value={form.addressLine2} onChange={handleChange} /></div>
        </div>
        <div className="form-row">
          <div><label>City</label><input name="city" value={form.city} onChange={handleChange} required /></div>
          <div><label>State</label><input name="state" value={form.state} onChange={handleChange} required /></div>
        </div>
        <div className="form-row">
          <div><label>Pincode</label><input name="pincode" value={form.pincode} onChange={handleChange} required /></div>
          <div>
            <label>Address Type</label>
            <select name="addressType" value={form.addressType} onChange={handleChange} required>
              <option value="">Select</option>
              {addressTypes.map((t) => <option key={t} value={t}>{t}</option>)}
            </select>
          </div>
        </div>
        {error && <div className="error-msg">{error}</div>}
        <div style={{ display: "flex", gap: 10, marginTop: 14 }}>
          <button className="btn btn-primary">{editingId ? "Update Address" : "Add Address"}</button>
          {editingId && <button type="button" className="btn btn-outline-dark" onClick={resetForm}>Cancel</button>}
        </div>
      </form>

      {addresses.length === 0 ? <div className="empty-state">No addresses saved yet.</div> : (
        <table>
          <thead><tr><th>Address</th><th>City</th><th>State</th><th>Pincode</th><th>Type</th><th></th></tr></thead>
          <tbody>
            {addresses.map((a) => (
              <tr key={a.id}>
                <td>{a.addressLine1}{a.addressLine2 ? `, ${a.addressLine2}` : ""}</td>
                <td>{a.city}</td><td>{a.state}</td><td>{a.pincode}</td><td>{a.addressType}</td>
                <td style={{ display: "flex", gap: 6 }}>
                  <button className="btn btn-outline-dark btn-sm" onClick={() => handleEdit(a)}>Edit</button>
                  <button className="btn btn-danger btn-sm" onClick={() => handleDelete(a.id)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
