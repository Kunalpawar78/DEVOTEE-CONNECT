import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import { payWithRazorpay } from "../api/payment";
import { useAuth } from "../context/AuthContext.jsx";
import SearchSortTable from "../components/SearchSortTable.jsx";

const EMPTY_FORM = { aartiType: "", aartiDate: "", attendeeName: "", idProofType: "", idProofNumber: "", numberOfPersons: 1 };

export default function Aarti() {
  const { user } = useAuth();
  const [aartiTypes, setAartiTypes] = useState([]);
  const [idProofTypes, setIdProofTypes] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [payingId, setPayingId] = useState(null);

  const load = () => axiosInstance.get("/aarti/my").then((res) => setBookings(res.data.data));

  useEffect(() => {
    load();
    axiosInstance.get("/metadata/aarti-types").then((res) => setAartiTypes(res.data.data));
    axiosInstance.get("/metadata/id-proof-types").then((res) => setIdProofTypes(res.data.data));
  }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const resetForm = () => { setForm(EMPTY_FORM); setEditingId(null); };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(""); setSuccess("");
    try {
      const payload = { ...form, numberOfPersons: Number(form.numberOfPersons) };
      if (editingId) {
        await axiosInstance.put(`/aarti/${editingId}`, payload);
        setSuccess("Aarti booking updated.");
      } else {
        await axiosInstance.post("/aarti", payload);
        setSuccess("Aarti booking created. Complete payment below to confirm your slot.");
      }
      resetForm();
      load();
    } catch (err) {
      const data = err.response?.data;
      setError(data?.data && typeof data.data === "object" ? Object.values(data.data).join(" · ") : data?.message || "Could not save booking.");
    }
  };

  const handleEdit = (b) => {
    setEditingId(b.id);
    setForm({
      aartiType: b.aartiType, aartiDate: b.aartiDate, attendeeName: b.attendeeName,
      idProofType: b.idProofType, idProofNumber: b.idProofNumber, numberOfPersons: b.numberOfPersons,
    });
  };

  const handleDelete = async (id) => {
    await axiosInstance.delete(`/aarti/${id}`);
    load();
  };

  const handlePay = (booking) => {
    setPayingId(booking.id);
    setError(""); setSuccess("");
    payWithRazorpay({
      referenceType: "AARTI",
      referenceId: booking.id,
      amount: booking.amount,
      user: { fullName: user.firstName + " " + user.lastName, email: user.email },
      onSuccess: () => { setSuccess("Payment successful! Your Aarti booking is confirmed."); setPayingId(null); load(); },
      onError: (msg) => { setError(msg); setPayingId(null); },
    });
  };

  return (
    <section className="section container">
      <h2>Aarti Booking</h2>

      <form onSubmit={handleSubmit} className="panel">
        <h3>{editingId ? "Edit Booking" : "Book an Aarti"}</h3>
        <div className="form-row">
          <div>
            <label>Aarti Type</label>
            <select name="aartiType" value={form.aartiType} onChange={handleChange} required>
              <option value="">Select</option>
              {aartiTypes.map((t) => <option key={t} value={t}>{t.replaceAll("_", " ")}</option>)}
            </select>
          </div>
          <div><label>Aarti Date</label><input type="date" name="aartiDate" value={form.aartiDate} onChange={handleChange} required /></div>
        </div>
        <div className="form-row">
          <div><label>Attendee Name</label><input name="attendeeName" value={form.attendeeName} onChange={handleChange} required /></div>
          <div><label>Number of Persons (max 4)</label><input type="number" min="1" max="4" name="numberOfPersons" value={form.numberOfPersons} onChange={handleChange} required /></div>
        </div>
        <div className="form-row">
          <div>
            <label>ID Proof Type</label>
            <select name="idProofType" value={form.idProofType} onChange={handleChange} required>
              <option value="">Select</option>
              {idProofTypes.map((t) => <option key={t} value={t}>{t.replaceAll("_", " ")}</option>)}
            </select>
          </div>
          <div><label>ID Proof Number</label><input name="idProofNumber" value={form.idProofNumber} onChange={handleChange} required /></div>
        </div>
        {error && <div className="error-msg">{error}</div>}
        {success && <div className="success-msg">{success}</div>}
        <div style={{ display: "flex", gap: 10, marginTop: 14 }}>
          <button className="btn btn-primary">{editingId ? "Update Booking" : "Book Now"}</button>
          {editingId && <button type="button" className="btn btn-outline-dark" onClick={resetForm}>Cancel Edit</button>}
        </div>
      </form>

      <h3>My Aarti Bookings</h3>
      {bookings.length === 0 ? <div className="empty-state">No Aarti bookings yet.</div> : (
        <SearchSortTable
          searchKeys={["aartiType", "aartiDate", "status"]}
          searchPlaceholder="Search my Aarti bookings…"
          columns={[
            { key: "aartiType", label: "Type" }, { key: "aartiDate", label: "Date" }, { key: "scheduledTime", label: "Time" },
            { key: "numberOfPersons", label: "Persons" }, { key: "amount", label: "Amount" }, { key: "status", label: "Status" },
            { key: "actions", label: "", sortable: false },
          ]}
          rows={bookings}
          renderRow={(b) => (
            <tr key={b.id}>
              <td>{b.aartiType.replaceAll("_", " ")}</td><td>{b.aartiDate}</td><td>{b.scheduledTime}</td>
              <td>{b.numberOfPersons}</td><td>₹{b.amount}</td>
              <td><span className={`badge badge-${b.status}`}>{b.status}</span></td>
              <td style={{ display: "flex", gap: 6, flexWrap: "wrap" }}>
                {b.status === "PENDING" && (
                  <>
                    <button className="btn btn-primary btn-sm" disabled={payingId === b.id} onClick={() => handlePay(b)}>
                      {payingId === b.id ? "Processing…" : "Pay Now"}
                    </button>
                    <button className="btn btn-outline-dark btn-sm" onClick={() => handleEdit(b)}>Edit</button>
                  </>
                )}
                <button className="btn btn-danger btn-sm" onClick={() => handleDelete(b.id)}>Cancel</button>
              </td>
            </tr>
          )}
        />
      )}
    </section>
  );
}
