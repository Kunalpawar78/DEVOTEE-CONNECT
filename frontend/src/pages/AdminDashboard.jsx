import { useEffect, useState } from "react";
import axiosInstance from "../api/axiosInstance";
import { useAuth } from "../context/AuthContext.jsx";
import paymentAxios from "../api/paymentAxios.js";

export default function AdminDashboard() {
  const { user } = useAuth();
  const isSuperAdmin = user?.userRole === "SUPER_ADMIN";

  const TABS = [
    "Overview",
    "Users",
    ...(isSuperAdmin ? ["Pending Admins"] : []),
    "Aarti",
    "Darshan Pass",
    "Pooja Booking",
    "Accommodation",
    "Donations",
    "Payments",
  ];

  const [tab, setTab] = useState("Overview");

  return (
    <section className="section container">
      <h2>Admin Dashboard</h2>
      <div className="tabs">
        {TABS.map((t) => (
          <div
            key={t}
            className={`tab ${tab === t ? "active" : ""}`}
            onClick={() => setTab(t)}
          >
            {t}
          </div>
        ))}
      </div>

      {tab === "Overview" && <Overview />}
      {tab === "Users" && <UsersAdmin />}
      {tab === "Pending Admins" && isSuperAdmin && <PendingAdmins />}
      {tab === "Aarti" && (
        <BookingAdmin
          endpoint="aarti"
          columns={[
            "aartiType",
            "aartiDate",
            "scheduledTime",
            "numberOfPersons",
            "amount",
          ]}
          dateField="aartiDate"
          typeFilter={{
            param: "aartiType",
            metadataEndpoint: "aarti-types",
            label: "Aarti Type",
          }}
        />
      )}
      {tab === "Darshan Pass" && (
        <BookingAdmin
          endpoint="darshan-pass"
          columns={["darshanDate", "darshanSlot", "numberOfPersons", "amount"]}
          dateField="darshanDate"
        />
      )}
      {tab === "Pooja Booking" && (
        <BookingAdmin
          endpoint="pooja-booking"
          columns={[
            "poojaType",
            "poojaDate",
            "preferredTime",
            "devoteeName",
            "amount",
          ]}
          dateField="poojaDate"
          typeFilter={{
            param: "poojaType",
            metadataEndpoint: "pooja-types",
            label: "Pooja Type",
          }}
        />
      )}
      {tab === "Accommodation" && (
        <BookingAdmin
          endpoint="accommodation"
          columns={[
            "roomType",
            "checkInDate",
            "checkOutDate",
            "numberOfRooms",
            "amount",
          ]}
          dateField="checkInDate"
          typeFilter={{
            param: "roomType",
            metadataEndpoint: "room-types",
            label: "Room Type",
          }}
        />
      )}
      {tab === "Donations" && <DonationsAdmin />}
      {tab === "Payments" && <PaymentsAdmin />}
    </section>
  );
}

/* ---------------- Overview (dashboard stats) ---------------- */
function Overview() {
  const [stats, setStats] = useState(null);

  useEffect(() => {
    axiosInstance
      .get("/dashboard/stats")
      .then((res) => setStats(res.data.data));
  }, []);

  if (!stats) return <div className="empty-state">Loading stats...</div>;

  const cards = [
    { label: "Total Users", value: stats.totalUsers },
    { label: "Today's Bookings", value: stats.todayBookingsCount },
    { label: "Today's Check-ins", value: stats.todayCheckInsCount },
    { label: "Pending Confirmations", value: stats.pendingConfirmationsCount },
    {
      label: "Revenue This Month",
      value: `₹${stats.revenueThisMonth.toLocaleString()}`,
    },
    {
      label: "Revenue All Time",
      value: `₹${stats.revenueAllTime.toLocaleString()}`,
    },
    {
      label: "Bhasma Aarti Seats Booked Today",
      value: stats.bhasmaAartiSeatsBookedToday,
    },
    {
      label: "Bhasma Aarti Seats Remaining Today",
      value: stats.bhasmaAartiSeatsRemainingToday,
    },
  ];

  return (
    <>
      <div className="stat-grid">
        {cards.map((c) => (
          <div className="stat-card" key={c.label}>
            <div className="num">{c.value}</div>
            <div className="label">{c.label}</div>
          </div>
        ))}
      </div>

      <div className="panel">
        <h3 style={{ marginTop: 0 }}>Total Bookings by Type</h3>
        <div className="stat-grid">
          <div className="stat-card">
            <div className="num">{stats.totalDarshanPasses}</div>
            <div className="label">Darshan Passes</div>
          </div>
          <div className="stat-card">
            <div className="num">{stats.totalAartiBookings}</div>
            <div className="label">Aarti Bookings</div>
          </div>
          <div className="stat-card">
            <div className="num">{stats.totalPoojaBookings}</div>
            <div className="label">Pooja Bookings</div>
          </div>
          <div className="stat-card">
            <div className="num">{stats.totalAccommodationBookings}</div>
            <div className="label">Accommodations</div>
          </div>
          <div className="stat-card">
            <div className="num">{stats.totalDonations}</div>
            <div className="label">Donations</div>
          </div>
        </div>
      </div>
    </>
  );
}

/* ---------------- Reusable filter + pagination bar ---------------- */
function FilterBar({
  statuses,
  showStatus,
  typeFilter,
  typeOptions,
  filters,
  setFilters,
  onSearch,
  onReset,
}) {
  return (
    <div className="panel">
      <div
        className="form-row"
        style={{ gridTemplateColumns: "repeat(auto-fit, minmax(160px, 1fr))" }}
      >
        {showStatus && (
          <div>
            <label>Status</label>
            <select
              value={filters.status}
              onChange={(e) =>
                setFilters({ ...filters, status: e.target.value })
              }
            >
              <option value="">All</option>
              {statuses.map((s) => (
                <option key={s} value={s}>
                  {s}
                </option>
              ))}
            </select>
          </div>
        )}
        {typeFilter && (
          <div>
            <label>{typeFilter.label}</label>
            <select
              value={filters.type}
              onChange={(e) => setFilters({ ...filters, type: e.target.value })}
            >
              <option value="">All</option>
              {typeOptions.map((t) => (
                <option key={t} value={t}>
                  {t.replaceAll("_", " ")}
                </option>
              ))}
            </select>
          </div>
        )}
        <div>
          <label>From Date</label>
          <input
            type="date"
            value={filters.fromDate}
            onChange={(e) =>
              setFilters({ ...filters, fromDate: e.target.value })
            }
          />
        </div>
        <div>
          <label>To Date</label>
          <input
            type="date"
            value={filters.toDate}
            onChange={(e) => setFilters({ ...filters, toDate: e.target.value })}
          />
        </div>
        <div>
          <label>Search (name / email)</label>
          <input
            placeholder="e.g. Ravi Sharma"
            value={filters.search}
            onChange={(e) => setFilters({ ...filters, search: e.target.value })}
          />
        </div>
      </div>
      <div style={{ marginTop: 14, display: "flex", gap: 10 }}>
        <button className="btn btn-primary btn-sm" onClick={onSearch}>
          Search
        </button>
        <button className="btn btn-outline-dark btn-sm" onClick={onReset}>
          Reset
        </button>
      </div>
    </div>
  );
}

function PaginationBar({ pageData, page, setPage }) {
  if (!pageData) return null;
  return (
    <div
      style={{
        display: "flex",
        justifyContent: "space-between",
        alignItems: "center",
        marginTop: 14,
      }}
    >
      <span style={{ fontSize: 13, color: "#7a6d5f" }}>
        Page {pageData.pageNumber + 1} of {pageData.totalPages || 1} —{" "}
        {pageData.totalElements} total
      </span>
      <div style={{ display: "flex", gap: 8 }}>
        <button
          className="btn btn-outline-dark btn-sm"
          disabled={page === 0}
          onClick={() => setPage(page - 1)}
        >
          Previous
        </button>
        <button
          className="btn btn-outline-dark btn-sm"
          disabled={pageData.last}
          onClick={() => setPage(page + 1)}
        >
          Next
        </button>
      </div>
    </div>
  );
}

/* ---------------- Generic Booking Admin (Aarti / DarshanPass / PoojaBooking / Accommodation) ---------------- */
function BookingAdmin({ endpoint, columns, dateField, typeFilter }) {
  const [pageData, setPageData] = useState(null);
  const [statuses, setStatuses] = useState([]);
  const [typeOptions, setTypeOptions] = useState([]);
  const [updatingId, setUpdatingId] = useState(null);
  const [page, setPage] = useState(0);
  const [filters, setFilters] = useState({
    status: "",
    type: "",
    fromDate: "",
    toDate: "",
    search: "",
  });

  const load = () => {
    const params = { page, size: 10, sortBy: dateField, sortDir: "asc" };
    if (filters.status) params.status = filters.status;
    if (typeFilter && filters.type) params[typeFilter.param] = filters.type;
    if (filters.fromDate) params.fromDate = filters.fromDate;
    if (filters.toDate) params.toDate = filters.toDate;
    if (filters.search) params.search = filters.search;

    axiosInstance
      .get(`/${endpoint}/search`, { params })
      .then((res) => setPageData(res.data.data));
  };

  useEffect(() => {
    load();
    axiosInstance
      .get("/metadata/booking-statuses")
      .then((res) => setStatuses(res.data.data));
    if (typeFilter) {
      axiosInstance
        .get(`/metadata/${typeFilter.metadataEndpoint}`)
        .then((res) => setTypeOptions(res.data.data));
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [endpoint, page]);

  const handleSearch = () => {
    setPage(0);
    load();
  };
  const handleReset = () => {
    setFilters({ status: "", type: "", fromDate: "", toDate: "", search: "" });
    setPage(0);
    setTimeout(load, 0);
  };

  const handleStatusChange = async (id, status) => {
    setUpdatingId(id);
    try {
      await axiosInstance.patch(`/${endpoint}/${id}/status`, { status });
      load();
    } finally {
      setUpdatingId(null);
    }
  };

  const handleDelete = async (id) => {
    await axiosInstance.delete(`/${endpoint}/${id}`);
    load();
  };

  const formatCell = (val) =>
    typeof val === "string" ? val.replaceAll("_", " ") : val;

  return (
    <>
      <FilterBar
        statuses={statuses}
        showStatus={true}
        typeFilter={typeFilter}
        typeOptions={typeOptions}
        filters={filters}
        setFilters={setFilters}
        onSearch={handleSearch}
        onReset={handleReset}
      />

      {!pageData || pageData.content.length === 0 ? (
        <div className="empty-state">No records found.</div>
      ) : (
        <>
          <table>
            <thead>
              <tr>
                <th>User ID</th>
                {columns.map((c) => (
                  <th key={c}>{c}</th>
                ))}
                <th>Status</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {pageData.content.map((r) => (
                <tr key={r.id}>
                  <td>{r.userId}</td>
                  {columns.map((c) => (
                    <td key={c}>{formatCell(r[c])}</td>
                  ))}
                  <td>
                    <select
                      value={r.status}
                      disabled={updatingId === r.id}
                      onChange={(e) => handleStatusChange(r.id, e.target.value)}
                      style={{
                        width: "auto",
                        padding: "4px 8px",
                        fontSize: 12.5,
                      }}
                    >
                      {statuses.map((s) => (
                        <option key={s} value={s}>
                          {s}
                        </option>
                      ))}
                    </select>
                  </td>
                  <td>
                    <button
                      className="btn btn-danger btn-sm"
                      onClick={() => handleDelete(r.id)}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          <PaginationBar pageData={pageData} page={page} setPage={setPage} />
        </>
      )}
    </>
  );
}

/* ---------------- Donations (read-only, with search) ---------------- */
function DonationsAdmin() {
  const [pageData, setPageData] = useState(null);
  const [donationTypes, setDonationTypes] = useState([]);
  const [paymentModes, setPaymentModes] = useState([]);
  const [page, setPage] = useState(0);
  const [filters, setFilters] = useState({
    donationType: "",
    paymentMode: "",
    fromDate: "",
    toDate: "",
    search: "",
  });

  const load = () => {
    const params = { page, size: 10, sortBy: "donationDate", sortDir: "desc" };
    if (filters.donationType) params.donationType = filters.donationType;
    if (filters.paymentMode) params.paymentMode = filters.paymentMode;
    if (filters.fromDate) params.fromDate = filters.fromDate;
    if (filters.toDate) params.toDate = filters.toDate;
    if (filters.search) params.search = filters.search;

    axiosInstance
      .get("/donation/search", { params })
      .then((res) => setPageData(res.data.data));
  };

  useEffect(() => {
    load();
    axiosInstance
      .get("/metadata/donation-types")
      .then((res) => setDonationTypes(res.data.data));
    axiosInstance
      .get("/metadata/payment-modes")
      .then((res) => setPaymentModes(res.data.data));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page]);

  const handleSearch = () => {
    setPage(0);
    load();
  };
  const handleReset = () => {
    setFilters({
      donationType: "",
      paymentMode: "",
      fromDate: "",
      toDate: "",
      search: "",
    });
    setPage(0);
    setTimeout(load, 0);
  };

  return (
    <>
      <div className="panel">
        <div
          className="form-row"
          style={{
            gridTemplateColumns: "repeat(auto-fit, minmax(160px, 1fr))",
          }}
        >
          <div>
            <label>Donation Type</label>
            <select
              value={filters.donationType}
              onChange={(e) =>
                setFilters({ ...filters, donationType: e.target.value })
              }
            >
              <option value="">All</option>
              {donationTypes.map((t) => (
                <option key={t} value={t}>
                  {t.replaceAll("_", " ")}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label>Payment Mode</label>
            <select
              value={filters.paymentMode}
              onChange={(e) =>
                setFilters({ ...filters, paymentMode: e.target.value })
              }
            >
              <option value="">All</option>
              {paymentModes.map((m) => (
                <option key={m} value={m}>
                  {m}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label>From Date</label>
            <input
              type="date"
              value={filters.fromDate}
              onChange={(e) =>
                setFilters({ ...filters, fromDate: e.target.value })
              }
            />
          </div>
          <div>
            <label>To Date</label>
            <input
              type="date"
              value={filters.toDate}
              onChange={(e) =>
                setFilters({ ...filters, toDate: e.target.value })
              }
            />
          </div>
          <div>
            <label>Search (donor name)</label>
            <input
              placeholder="e.g. Ravi Sharma"
              value={filters.search}
              onChange={(e) =>
                setFilters({ ...filters, search: e.target.value })
              }
            />
          </div>
        </div>
        <div style={{ marginTop: 14, display: "flex", gap: 10 }}>
          <button className="btn btn-primary btn-sm" onClick={handleSearch}>
            Search
          </button>
          <button className="btn btn-outline-dark btn-sm" onClick={handleReset}>
            Reset
          </button>
        </div>
      </div>

      {!pageData || pageData.content.length === 0 ? (
        <div className="empty-state">No donations found.</div>
      ) : (
        <>
          <table>
            <thead>
              <tr>
                <th>User ID</th>
                <th>Donor</th>
                <th>Type</th>
                <th>Amount</th>
                <th>Mode</th>
                <th>Receipt No.</th>
                <th>Date</th>
              </tr>
            </thead>
            <tbody>
              {pageData.content.map((d) => (
                <tr key={d.id}>
                  <td>{d.userId}</td>
                  <td>{d.donorName}</td>
                  <td>{d.donationType.replaceAll("_", " ")}</td>
                  <td>₹{d.amount}</td>
                  <td>{d.paymentMode}</td>
                  <td>{d.receiptNumber}</td>
                  <td>{d.donationDate}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <PaginationBar pageData={pageData} page={page} setPage={setPage} />
        </>
      )}
    </>
  );
}

/* ---------------- Payments (read-only, unchanged — no search endpoint built for this yet) ---------------- */
function PaymentsAdmin() {
  const [payments, setPayments] = useState([]);
  useEffect(() => {
    paymentAxios.get("/payments").then((res) => setPayments(res.data.data));
  }, []);

  return payments.length === 0 ? (
    <div className="empty-state">No payments recorded yet.</div>
  ) : (
    <table>
      <thead>
        <tr>
          <th>User ID</th>
          <th>Reference Type</th>
          <th>Reference ID</th>
          <th>Amount</th>
          <th>Razorpay Order ID</th>
          <th>Status</th>
        </tr>
      </thead>
      <tbody>
        {payments.map((p) => (
          <tr key={p.id}>
            <td>{p.userId}</td>
            <td>{p.referenceType.replaceAll("_", " ")}</td>
            <td>{p.referenceId ?? "-"}</td>
            <td>₹{p.amount}</td>
            <td style={{ fontSize: 12 }}>{p.razorpayOrderId}</td>
            <td>
              <span className={`badge badge-${p.status}`}>{p.status}</span>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

/* ---------------- Pending Admins (SUPER_ADMIN only) ---------------- */
function PendingAdmins() {
  const [pending, setPending] = useState([]);
  const [busyId, setBusyId] = useState(null);

  const load = () =>
    axiosInstance
      .get("/users/pending")
      .then((res) => setPending(res.data.data));
  useEffect(() => {
    load();
  }, []);

  const handleApprove = async (id) => {
    setBusyId(id);
    try {
      await axiosInstance.put(`/users/${id}/approve`);
      load();
    } finally {
      setBusyId(null);
    }
  };

  const handleReject = async (id) => {
    if (!window.confirm("Reject this admin registration request?")) return;
    setBusyId(id);
    try {
      await axiosInstance.put(`/users/${id}/reject`);
      load();
    } finally {
      setBusyId(null);
    }
  };

  return pending.length === 0 ? (
    <div className="empty-state">No pending admin requests.</div>
  ) : (
    <table>
      <thead>
        <tr>
          <th>Name</th>
          <th>Email</th>
          <th>Mobile</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        {pending.map((u) => (
          <tr key={u.id}>
            <td>
              {u.firstName} {u.lastName}
            </td>
            <td>{u.email}</td>
            <td>{u.mobileNo}</td>
            <td style={{ display: "flex", gap: 8 }}>
              <button
                className="btn btn-primary btn-sm"
                disabled={busyId === u.id}
                onClick={() => handleApprove(u.id)}
              >
                Approve
              </button>
              <button
                className="btn btn-danger btn-sm"
                disabled={busyId === u.id}
                onClick={() => handleReject(u.id)}
              >
                Reject
              </button>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

/* ---------------- Users (unchanged — no search endpoint built for this yet) ---------------- */
function UsersAdmin() {
  const [users, setUsers] = useState([]);
  const load = () =>
    axiosInstance.get("/users").then((res) => setUsers(res.data.data));
  useEffect(() => {
    load();
  }, []);

  const handleDelete = async (id) => {
    if (!window.confirm("Delete this user account? This cannot be undone."))
      return;
    await axiosInstance.delete(`/users/${id}`);
    load();
  };

  return users.length === 0 ? (
    <div className="empty-state">No users found.</div>
  ) : (
    <table>
      <thead>
        <tr>
          <th>Name</th>
          <th>Email</th>
          <th>Mobile</th>
          <th>Role</th>
          <th>Status</th>
          <th>Gender</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        {users.map((u) => (
          <tr key={u.id}>
            <td>
              {u.firstName} {u.lastName}
            </td>
            <td>{u.email}</td>
            <td>{u.mobileNo}</td>
            <td>
              <span className="tag">{u.userRole}</span>
            </td>
            <td>
              {/* Regular USER accounts have no approval workflow, so there's
                  nothing meaningful to show — only ADMIN rows carry a real
                  PENDING/APPROVED/REJECTED status worth surfacing here. */}
              {u.userRole === "ADMIN" ? (
                <span className={`tag status-${u.accountStatus?.toLowerCase()}`}>
                  {u.accountStatus}
                </span>
              ) : (
                "—"
              )}
            </td>
            <td>{u.gender}</td>
            <td>
              {/* USER accounts, and any ADMIN row that isn't a live approved
                  admin (i.e. still PENDING or already REJECTED), can be
                  removed here. An APPROVED admin should be managed
                  deliberately, not casually deleted from this table. */}
              {(u.userRole === "USER" ||
                (u.userRole === "ADMIN" && u.accountStatus !== "APPROVED")) && (
                <button
                  className="btn btn-danger btn-sm"
                  onClick={() => handleDelete(u.id)}
                >
                  Delete
                </button>
              )}
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
