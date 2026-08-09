import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import { payWithRazorpay } from "../api/payment";
import { useAuth } from "../context/AuthContext.jsx";
import SearchSortTable from "../components/SearchSortTable.jsx";

const EMPTY_FORM = { donationType: "", amount: "", donorName: "", panNumber: "", paymentMode: "" };
const PAN_THRESHOLD = 2000;

export default function Donation() {
  const { user } = useAuth();
  const [donationTypes, setDonationTypes] = useState([]);
  const [paymentModes, setPaymentModes] = useState([]);
  const [donations, setDonations] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading] = useState(false);

  const load = () => axiosInstance.get("/donation/my").then((res) => setDonations(res.data.data));

  useEffect(() => {
    load();
    axiosInstance.get("/metadata/donation-types").then((res) => setDonationTypes(res.data.data));
    axiosInstance.get("/metadata/payment-modes").then((res) => setPaymentModes(res.data.data));
    setForm((f) => ({ ...f, donorName: `${user.firstName} ${user.lastName}` }));
  }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });
  const panRequired = Number(form.amount) >= PAN_THRESHOLD;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(""); setSuccess("");

    if (panRequired && !form.panNumber) {
      setError(`PAN number is required for donations of ₹${PAN_THRESHOLD} or more.`);
      return;
    }

    const payload = { ...form, amount: Number(form.amount) };
    setLoading(true);

    try {
      if (form.paymentMode === "CASH") {
        // Offline / counter donation - recorded directly, no online gateway needed.
        await axiosInstance.post("/donation", payload);
        setSuccess("🙏 Donation recorded successfully. Receipt generated.");
        setForm({ ...EMPTY_FORM, donorName: form.donorName });
        load();
      } else {
        // Online payment - open Razorpay first, donation row is created only after verified payment.
        payWithRazorpay({
          referenceType: "DONATION",
          referenceId: null,
          amount: payload.amount,
          user: { fullName: user.firstName + " " + user.lastName, email: user.email },
          donationRequest: payload,
          onSuccess: () => {
            setSuccess("🙏 Thank you! Your donation was received and a receipt was generated.");
            setForm({ ...EMPTY_FORM, donorName: form.donorName });
            load();
          },
          onError: (msg) => setError(msg),
        });
      }
    } catch (err) {
      const data = err.response?.data;
      setError(data?.data && typeof data.data === "object" ? Object.values(data.data).join(" · ") : data?.message || "Could not process donation.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="section container">
      <h2>Make a Donation (Daan)</h2>

      <form onSubmit={handleSubmit} className="panel" style={{ maxWidth: 560 }}>
        <div className="form-row">
          <div>
            <label>Donation Type</label>
            <select name="donationType" value={form.donationType} onChange={handleChange} required>
              <option value="">Select</option>
              {donationTypes.map((t) => <option key={t} value={t}>{t.replaceAll("_", " ")}</option>)}
            </select>
          </div>
          <div><label>Amount (₹)</label><input type="number" min="1" name="amount" value={form.amount} onChange={handleChange} required /></div>
        </div>

        <label>Donor Name</label>
        <input name="donorName" value={form.donorName} onChange={handleChange} required />

        <label>PAN Number {panRequired && <span style={{ color: "var(--danger)" }}>(required for ₹{PAN_THRESHOLD}+)</span>}</label>
        <input name="panNumber" value={form.panNumber} onChange={handleChange} placeholder="ABCDE1234F" required={panRequired} />

        <label>Payment Mode</label>
        <select name="paymentMode" value={form.paymentMode} onChange={handleChange} required>
          <option value="">Select</option>
          {paymentModes.map((m) => <option key={m} value={m}>{m === "CASH" ? "CASH (offline, recorded by counter)" : m.replaceAll("_", " ")}</option>)}
        </select>
        <p className="hint">Choosing UPI / Card / Net Banking opens secure Razorpay checkout. Cash donations are recorded directly.</p>

        {error && <div className="error-msg">{error}</div>}
        {success && <div className="success-msg">{success}</div>}

        <button className="btn btn-primary" style={{ width: "100%", marginTop: 16 }} disabled={loading}>
          {loading ? "Processing…" : form.paymentMode === "CASH" ? "Record Donation" : "Proceed to Pay"}
        </button>
      </form>

      <h3>My Donations</h3>
      {donations.length === 0 ? <div className="empty-state">No donations yet.</div> : (
        <SearchSortTable
          searchKeys={["donationType", "paymentMode", "receiptNumber"]}
          searchPlaceholder="Search my donations…"
          columns={[
            { key: "donationType", label: "Type" }, { key: "amount", label: "Amount" }, { key: "paymentMode", label: "Mode" },
            { key: "receiptNumber", label: "Receipt No." }, { key: "donationDate", label: "Date" },
          ]}
          rows={donations}
          renderRow={(d) => (
            <tr key={d.id}>
              <td>{d.donationType.replaceAll("_", " ")}</td><td>₹{d.amount}</td><td>{d.paymentMode}</td>
              <td>{d.receiptNumber}</td><td>{d.donationDate}</td>
            </tr>
          )}
        />
      )}
    </section>
  );
}
