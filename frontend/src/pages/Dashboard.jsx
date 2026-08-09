import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import axiosInstance from "../api/axiosInstance";
import { useAuth } from "../context/AuthContext.jsx";

const MODULES = [
  { key: "aarti", label: "Aarti Bookings", short: "Aarti", path: "/aarti", icon: "◉", text: "Reserve your sacred Aarti seva." },
  { key: "darshan-pass", label: "Darshan Passes", short: "Darshan", path: "/darshan-pass", icon: "✦", text: "Plan your Darshan slot." },
  { key: "pooja-booking", label: "Pooja Bookings", short: "Pooja", path: "/pooja-booking", icon: "ॐ", text: "Offer your sankalp with devotion." },
  { key: "accommodation", label: "Accommodation", short: "Stay", path: "/accommodation", icon: "⌂", text: "Prepare a peaceful stay in Ujjain." },
  { key: "donation", label: "Donations", short: "Daan", path: "/donation", icon: "✺", text: "Support temple seva securely." },
];

export default function Dashboard() {
  const { user } = useAuth();
  const [counts, setCounts] = useState({});

  useEffect(() => {
    MODULES.forEach((m) => {
      axiosInstance
        .get(`/${m.key}/my`)
        .then((res) => setCounts((prev) => ({ ...prev, [m.key]: res.data.data.length })))
        .catch(() => setCounts((prev) => ({ ...prev, [m.key]: 0 })));
    });
  }, []);

  return (
    <main className="dashboard-page">
      <section className="dashboard-hero">
        <div className="container dashboard-hero-inner">
          <div>
            <span className="section-eyebrow">DEVOTEE DASHBOARD</span>
            <h1>Namaste, {user.firstName} <span>🙏</span></h1>
            <p>May your visit to Mahakal be peaceful, blessed and memorable.</p>
          </div>
          <div className="dashboard-om">ॐ</div>
        </div>
      </section>

      <section className="section container dashboard-content">
        <div className="dashboard-section-title">
          <div>
            <span className="section-eyebrow">YOUR TEMPLE ACTIVITY</span>
            <h2>A glance at your <em>seva</em></h2>
          </div>
          <Link to="/profile" className="btn btn-outline-dark">View Profile →</Link>
        </div>

        <div className="stat-grid premium-stats">
          {MODULES.map((m) => (
            <div className="stat-card premium-stat" key={m.key}>
              <span className="stat-icon">{m.icon}</span>
              <div className="num">{counts[m.key] ?? "…"}</div>
              <div className="label">{m.label}</div>
            </div>
          ))}
        </div>

        <div className="section-heading dashboard-heading">
          <span className="section-eyebrow">QUICK SEVA</span>
          <h2>What would you like to <em>do?</em></h2>
        </div>

        <div className="dashboard-service-grid">
          {MODULES.map((m) => (
            <Link to={m.path} className="dashboard-service-card" key={m.key}>
              <span className="dashboard-service-icon">{m.icon}</span>
              <div>
                <span className="service-eyebrow">{m.short}</span>
                <h3>{m.label}</h3>
                <p>{m.text}</p>
              </div>
              <span className="arrow-circle">→</span>
            </Link>
          ))}
        </div>
      </section>
    </main>
  );
}
