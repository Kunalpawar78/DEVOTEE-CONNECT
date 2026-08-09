import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import { payWithRazorpay } from "../api/payment";
import { useAuth } from "../context/AuthContext.jsx";
import SearchSortTable from "../components/SearchSortTable.jsx";

const EMPTY_FORM = { darshanDate: "", darshanSlot: "", numberOfPersons: 1 };

export default function DarshanPass() {
  const { user } = useAuth();
  const [slots, setSlots] = useState([]);
  const [passes, setPasses] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [payingId, setPayingId] = useState(null);

  const load = () => axiosInstance.get("/darshan-pass/my").then((res) => setPasses(res.data.data));

  useEffect(() => {
    load();
    axiosInstance.get("/metadata/darshan-slots").then((res) => setSlots(res.data.data));
  }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });
  const resetForm = () => { setForm(EMPTY_FORM); setEditingId(null); };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(""); setSuccess("");
    try {
      const payload = { ...form, numberOfPersons: Number(form.numberOfPersons) };
      if (editingId) {
        await axiosInstance.put(`/darshan-pass/${editingId}`, payload);
        setSuccess("Darshan pass updated.");
      } else {
        await axiosInstance.post("/darshan-pass", payload);
        setSuccess("Darshan pass created. Complete payment below to confirm your slot.");
      }
      resetForm();
      load();
    } catch (err) {
      const data = err.response?.data;
      setError(data?.data && typeof data.data === "object" ? Object.values(data.data).join(" · ") : data?.message || "Could not save pass.");
    }
  };

  const handleEdit = (p) => {
    setEditingId(p.id);
    setForm({ darshanDate: p.darshanDate, darshanSlot: p.darshanSlot, numberOfPersons: p.numberOfPersons });
  };

  const handleDelete = async (id) => { await axiosInstance.delete(`/darshan-pass/${id}`); load(); };

  const handlePay = (pass) => {
    setPayingId(pass.id);
    setError(""); setSuccess("");
    payWithRazorpay({
      referenceType: "DARSHAN_PASS",
      referenceId: pass.id,
      amount: pass.amount,
      user: { fullName: user.firstName + " " + user.lastName, email: user.email },
      onSuccess: () => { setSuccess("Payment successful! Your Darshan Pass is confirmed."); setPayingId(null); load(); },
      onError: (msg) => { setError(msg); setPayingId(null); },
    });
  };

  return (
    <section className="section container">
      <h2>Darshan Pass Booking</h2>

      <form onSubmit={handleSubmit} className="panel">
        <h3>{editingId ? "Edit Pass" : "Book a Darshan Pass"}</h3>
        <div className="form-row">
          <div><label>Darshan Date</label><input type="date" name="darshanDate" value={form.darshanDate} onChange={handleChange} required /></div>
          <div>
            <label>Darshan Slot</label>
            <select name="darshanSlot" value={form.darshanSlot} onChange={handleChange} required>
              <option value="">Select</option>
              {slots.map((s) => <option key={s} value={s}>{s.replaceAll("_", " ")}</option>)}
            </select>
          </div>
        </div>
        <label>Number of Persons (max 10)</label>
        <input type="number" min="1" max="10" name="numberOfPersons" value={form.numberOfPersons} onChange={handleChange} required />

        {error && <div className="error-msg">{error}</div>}
        {success && <div className="success-msg">{success}</div>}
        <div style={{ display: "flex", gap: 10, marginTop: 14 }}>
          <button className="btn btn-primary">{editingId ? "Update Pass" : "Book Now"}</button>
          {editingId && <button type="button" className="btn btn-outline-dark" onClick={resetForm}>Cancel Edit</button>}
        </div>
      </form>

      <h3>My Darshan Passes</h3>
      {passes.length === 0 ? <div className="empty-state">No Darshan passes yet.</div> : (
        <SearchSortTable
          searchKeys={["darshanDate", "darshanSlot", "status"]}
          searchPlaceholder="Search my Darshan passes…"
          columns={[
            { key: "darshanDate", label: "Date" }, { key: "darshanSlot", label: "Slot" }, { key: "numberOfPersons", label: "Persons" },
            { key: "amount", label: "Amount" }, { key: "status", label: "Status" }, { key: "actions", label: "", sortable: false },
          ]}
          rows={passes}
          renderRow={(p) => (
            <tr key={p.id}>
              <td>{p.darshanDate}</td><td>{p.darshanSlot.replaceAll("_", " ")}</td><td>{p.numberOfPersons}</td><td>₹{p.amount}</td>
              <td><span className={`badge badge-${p.status}`}>{p.status}</span></td>
              <td style={{ display: "flex", gap: 6, flexWrap: "wrap" }}>
                {p.status === "PENDING" && (
                  <>
                    <button className="btn btn-primary btn-sm" disabled={payingId === p.id} onClick={() => handlePay(p)}>
                      {payingId === p.id ? "Processing…" : "Pay Now"}
                    </button>
                    <button className="btn btn-outline-dark btn-sm" onClick={() => handleEdit(p)}>Edit</button>
                  </>
                )}
                <button className="btn btn-danger btn-sm" onClick={() => handleDelete(p.id)}>Cancel</button>
              </td>
            </tr>
          )}
        />
      )}
    </section>
  );
}
