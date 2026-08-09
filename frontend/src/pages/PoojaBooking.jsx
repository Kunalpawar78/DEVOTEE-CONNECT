import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import { payWithRazorpay } from "../api/payment";
import { useAuth } from "../context/AuthContext.jsx";
import SearchSortTable from "../components/SearchSortTable.jsx";

const EMPTY_FORM = { poojaType: "", poojaDate: "", preferredTime: "", devoteeName: "", gotra: "", specialInstructions: "" };

export default function PoojaBooking() {
  const { user } = useAuth();
  const [poojaTypes, setPoojaTypes] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [payingId, setPayingId] = useState(null);

  const load = () => axiosInstance.get("/pooja-booking/my").then((res) => setBookings(res.data.data));

  useEffect(() => {
    load();
    axiosInstance.get("/metadata/pooja-types").then((res) => setPoojaTypes(res.data.data));
  }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });
  const resetForm = () => { setForm(EMPTY_FORM); setEditingId(null); };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(""); setSuccess("");
    try {
      if (editingId) {
        await axiosInstance.put(`/pooja-booking/${editingId}`, form);
        setSuccess("Pooja booking updated.");
      } else {
        await axiosInstance.post("/pooja-booking", form);
        setSuccess("Pooja booking created. Complete payment below to confirm.");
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
      poojaType: b.poojaType, poojaDate: b.poojaDate, preferredTime: b.preferredTime,
      devoteeName: b.devoteeName, gotra: b.gotra || "", specialInstructions: b.specialInstructions || "",
    });
  };

  const handleDelete = async (id) => { await axiosInstance.delete(`/pooja-booking/${id}`); load(); };

  const handlePay = (booking) => {
    setPayingId(booking.id);
    setError(""); setSuccess("");
    payWithRazorpay({
      referenceType: "POOJA_BOOKING",
      referenceId: booking.id,
      amount: booking.amount,
      user: { fullName: user.firstName + " " + user.lastName, email: user.email },
      onSuccess: () => { setSuccess("Payment successful! Your Pooja booking is confirmed."); setPayingId(null); load(); },
      onError: (msg) => { setError(msg); setPayingId(null); },
    });
  };

  return (
    <section className="section container">
      <h2>Pooja Booking</h2>

      <form onSubmit={handleSubmit} className="panel">
        <h3>{editingId ? "Edit Booking" : "Book a Pooja / Sankalp"}</h3>
        <div className="form-row">
          <div>
            <label>Pooja Type</label>
            <select name="poojaType" value={form.poojaType} onChange={handleChange} required>
              <option value="">Select</option>
              {poojaTypes.map((t) => <option key={t} value={t}>{t.replaceAll("_", " ")}</option>)}
            </select>
          </div>
          <div><label>Pooja Date</label><input type="date" name="poojaDate" value={form.poojaDate} onChange={handleChange} required /></div>
        </div>
        <div className="form-row">
          <div><label>Preferred Time</label><input type="time" name="preferredTime" value={form.preferredTime} onChange={handleChange} required /></div>
          <div><label>Devotee Name</label><input name="devoteeName" value={form.devoteeName} onChange={handleChange} required /></div>
        </div>
        <div className="form-row">
          <div><label>Gotra (optional)</label><input name="gotra" value={form.gotra} onChange={handleChange} /></div>
          <div><label>Special Instructions (optional)</label><input name="specialInstructions" value={form.specialInstructions} onChange={handleChange} /></div>
        </div>
        {error && <div className="error-msg">{error}</div>}
        {success && <div className="success-msg">{success}</div>}
        <div style={{ display: "flex", gap: 10, marginTop: 14 }}>
          <button className="btn btn-primary">{editingId ? "Update Booking" : "Book Now"}</button>
          {editingId && <button type="button" className="btn btn-outline-dark" onClick={resetForm}>Cancel Edit</button>}
        </div>
      </form>

      <h3>My Pooja Bookings</h3>
      {bookings.length === 0 ? <div className="empty-state">No Pooja bookings yet.</div> : (
        <SearchSortTable
          searchKeys={["poojaType", "poojaDate", "devoteeName", "status"]}
          searchPlaceholder="Search my Pooja bookings…"
          columns={[
            { key: "poojaType", label: "Type" }, { key: "poojaDate", label: "Date" }, { key: "preferredTime", label: "Time" },
            { key: "amount", label: "Amount" }, { key: "status", label: "Status" }, { key: "actions", label: "", sortable: false },
          ]}
          rows={bookings}
          renderRow={(b) => (
            <tr key={b.id}>
              <td>{b.poojaType.replaceAll("_", " ")}</td><td>{b.poojaDate}</td><td>{b.preferredTime}</td><td>₹{b.amount}</td>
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
