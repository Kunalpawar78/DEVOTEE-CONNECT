import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import SearchSortTable from "../components/SearchSortTable.jsx";
import paymentAxios from "../api/paymentAxios.js";

export default function MyPayments() {
  const [payments, setPayments] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    paymentAxios
      .get("/payments/my")
      .then((res) => setPayments(res.data.data))
      .finally(() => setLoading(false));
  }, []);

  return (
    <section className="section container">
      <h2>My Payments</h2>
      <p style={{ color: "#7a6d5f" }}>
        Every Razorpay transaction you've made across all bookings and
        donations.
      </p>

      {loading && <p>Loading…</p>}
      {!loading && payments.length === 0 && (
        <div className="empty-state">No payments yet.</div>
      )}
      {!loading && payments.length > 0 && (
        <SearchSortTable
          searchKeys={["referenceType", "razorpayOrderId", "status"]}
          searchPlaceholder="Search my payments…"
          columns={[
            { key: "referenceType", label: "Reference Type" },
            { key: "amount", label: "Amount" },
            { key: "razorpayOrderId", label: "Razorpay Order ID" },
            { key: "status", label: "Status" },
          ]}
          rows={payments}
          renderRow={(p) => (
            <tr key={p.id}>
              <td>{p.referenceType.replaceAll("_", " ")}</td>
              <td>₹{p.amount}</td>
              <td style={{ fontSize: 12 }}>{p.razorpayOrderId}</td>
              <td>
                <span className={`badge badge-${p.status}`}>{p.status}</span>
              </td>
            </tr>
          )}
        />
      )}
    </section>
  );
}
