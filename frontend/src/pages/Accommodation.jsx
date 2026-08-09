import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import { payWithRazorpay } from "../api/payment";
import { useAuth } from "../context/AuthContext.jsx";
import SearchSortTable from "../components/SearchSortTable.jsx";

const EMPTY_FORM = { roomType: "", checkInDate: "", checkOutDate: "", numberOfGuests: 1, numberOfRooms: 1 };

export default function Accommodation() {
  const { user } = useAuth();
  const [roomTypes, setRoomTypes] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [payingId, setPayingId] = useState(null);

  const load = () => axiosInstance.get("/accommodation/my").then((res) => setBookings(res.data.data));

  useEffect(() => {
    load();
    axiosInstance.get("/metadata/room-types").then((res) => setRoomTypes(res.data.data));
  }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });
  const resetForm = () => { setForm(EMPTY_FORM); setEditingId(null); };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(""); setSuccess("");
    try {
      const payload = { ...form, numberOfGuests: Number(form.numberOfGuests), numberOfRooms: Number(form.numberOfRooms) };
      if (editingId) {
        await axiosInstance.put(`/accommodation/${editingId}`, payload);
        setSuccess("Accommodation booking updated.");
      } else {
        await axiosInstance.post("/accommodation", payload);
        setSuccess("Room reserved. Complete payment below to confirm.");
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
      roomType: b.roomType, checkInDate: b.checkInDate, checkOutDate: b.checkOutDate,
      numberOfGuests: b.numberOfGuests, numberOfRooms: b.numberOfRooms,
    });
  };

  const handleDelete = async (id) => { await axiosInstance.delete(`/accommodation/${id}`); load(); };

  const handlePay = (booking) => {
    setPayingId(booking.id);
    setError(""); setSuccess("");
    payWithRazorpay({
      referenceType: "ACCOMMODATION",
      referenceId: booking.id,
      amount: booking.amount,
      user: { fullName: user.firstName + " " + user.lastName, email: user.email },
      onSuccess: () => { setSuccess("Payment successful! Your room is confirmed."); setPayingId(null); load(); },
      onError: (msg) => { setError(msg); setPayingId(null); },
    });
  };

  return (
    <section className="section container">
      <h2>Accommodation Booking</h2>

      <form onSubmit={handleSubmit} className="panel">
        <h3>{editingId ? "Edit Booking" : "Book a Room"}</h3>
        <div className="form-row">
          <div>
            <label>Room Type</label>
            <select name="roomType" value={form.roomType} onChange={handleChange} required>
              <option value="">Select</option>
              {roomTypes.map((t) => <option key={t} value={t}>{t.replaceAll("_", " ")}</option>)}
            </select>
          </div>
          <div><label>Number of Rooms</label><input type="number" min="1" name="numberOfRooms" value={form.numberOfRooms} onChange={handleChange} required /></div>
        </div>
        <div className="form-row">
          <div><label>Check-in Date</label><input type="date" name="checkInDate" value={form.checkInDate} onChange={handleChange} required /></div>
          <div><label>Check-out Date</label><input type="date" name="checkOutDate" value={form.checkOutDate} onChange={handleChange} required /></div>
        </div>
        <label>Number of Guests</label>
        <input type="number" min="1" name="numberOfGuests" value={form.numberOfGuests} onChange={handleChange} required />

        {error && <div className="error-msg">{error}</div>}
        {success && <div className="success-msg">{success}</div>}
        <div style={{ display: "flex", gap: 10, marginTop: 14 }}>
          <button className="btn btn-primary">{editingId ? "Update Booking" : "Reserve Room"}</button>
          {editingId && <button type="button" className="btn btn-outline-dark" onClick={resetForm}>Cancel Edit</button>}
        </div>
      </form>

      <h3>My Accommodation Bookings</h3>
      {bookings.length === 0 ? <div className="empty-state">No accommodation bookings yet.</div> : (
        <SearchSortTable
          searchKeys={["roomType", "checkInDate", "checkOutDate", "status"]}
          searchPlaceholder="Search my accommodation bookings…"
          columns={[
            { key: "roomType", label: "Room" }, { key: "checkInDate", label: "Check-in" }, { key: "checkOutDate", label: "Check-out" },
            { key: "numberOfNights", label: "Nights" }, { key: "numberOfRooms", label: "Rooms" }, { key: "amount", label: "Amount" },
            { key: "status", label: "Status" }, { key: "actions", label: "", sortable: false },
          ]}
          rows={bookings}
          renderRow={(b) => (
            <tr key={b.id}>
              <td>{b.roomType.replaceAll("_", " ")}</td><td>{b.checkInDate}</td><td>{b.checkOutDate}</td>
              <td>{b.numberOfNights}</td><td>{b.numberOfRooms}</td><td>₹{b.amount}</td>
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
