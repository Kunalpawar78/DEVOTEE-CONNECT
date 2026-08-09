import { Link, Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

const SERVICES = [
  { icon: "◉", eyebrow: "Divya Seva", title: "Aarti Booking", text: "Reserve your sacred Aarti seva with a smooth, guided booking experience.", path: "/register" },
  { icon: "✦", eyebrow: "Darshan", title: "Darshan Pass", text: "Plan your visit, select a suitable slot and keep your pilgrimage peaceful.", path: "/register" },
  { icon: "ॐ", eyebrow: "Sankalp", title: "Pooja Booking", text: "Offer your sankalp with pooja services designed for devotees and families.", path: "/register" },
  { icon: "⌂", eyebrow: "Atithi Seva", title: "Accommodation", text: "Arrange your stay before the journey and focus on the divine experience.", path: "/register" },
  { icon: "✺", eyebrow: "Daan", title: "Temple Donation", text: "Contribute to temple seva securely and receive your digital donation record.", path: "/register" },
];

export default function Landing() {
  const { user } = useAuth();
  if (user) return <Navigate to={user.userRole === "ADMIN" ? "/admin" : "/dashboard"} replace />;

  return (
    <main className="landing-page">
      <section className="hero-mahakal">
        <div className="hero-glow hero-glow-one" />
        <div className="hero-glow hero-glow-two" />
        <div className="mandala mandala-left">ॐ</div>
        <div className="mandala mandala-right">ॐ</div>

        <div className="container hero-content">
          <div className="eyebrow-pill"><span>✦</span> THE CITY OF MAHAKAAL <span>✦</span></div>
          <div className="hero-symbol">ॐ</div>
          <p className="hero-kicker">SHREE MAHAKALESHWAR JYOTIRLINGA</p>
          <h1>Where devotion becomes <em>an experience.</em></h1>
          <div className="gold-rule"><span>◆</span></div>
          <p className="hero-copy">
            A graceful digital gateway for Darshan, Aarti, Pooja, accommodation and sacred seva at
            the Mahakaleshwar Temple, Ujjain.
          </p>
          <div className="hero-actions">
            <Link to="/register" className="btn btn-gold btn-lg">Begin Your Seva <span>→</span></Link>
            <Link to="/login" className="btn btn-ghost btn-lg">Devotee Login</Link>
          </div>
          <div className="hero-note"><span className="live-dot" /> Secure booking &amp; Razorpay payments</div>
        </div>

        <div className="hero-bottom-fade" />
      </section>

      <section className="trust-strip">
        <div className="container trust-grid">
          <div><strong>01</strong><span>Plan your pilgrimage</span></div>
          <div><strong>02</strong><span>Choose your sacred seva</span></div>
          <div><strong>03</strong><span>Pay securely online</span></div>
          <div><strong>04</strong><span>Arrive with peace of mind</span></div>
        </div>
      </section>

      <section className="section services-section">
        <div className="container">
          <div className="section-heading centered">
            <span className="section-eyebrow">A COMPLETE PILGRIMAGE COMPANION</span>
            <h2>Seva, Darshan &amp; <em>Sanskaar</em></h2>
            <p>Everything you need for a more serene and organised visit to Mahakal.</p>
          </div>

          <div className="service-grid">
            {SERVICES.map((service) => (
              <Link to={service.path} className="service-card" key={service.title}>
                <div className="service-icon">{service.icon}</div>
                <span className="service-eyebrow">{service.eyebrow}</span>
                <h3>{service.title}</h3>
                <p>{service.text}</p>
                <span className="service-link">Explore seva <span>↗</span></span>
              </Link>
            ))}
          </div>
        </div>
      </section>

      <section className="quote-section">
        <div className="container quote-inner">
          <div className="quote-symbol">ॐ</div>
          <p className="quote-text">“Mahakal is not merely a destination. It is a feeling carried back in the heart.”</p>
          <div className="gold-rule small"><span>◆</span></div>
          <span className="quote-caption">DEVOTEE CONNECT · UJJAIN</span>
        </div>
      </section>

      <section className="section journey-section">
        <div className="container journey-card">
          <div>
            <span className="section-eyebrow">YOUR JOURNEY, SIMPLIFIED</span>
            <h2>Come as a devotee. <em>Leave with memories.</em></h2>
            <p>Create your account and manage bookings, payments and your temple activity from one elegant dashboard.</p>
          </div>
          <Link to="/register" className="btn btn-dark btn-lg">Create Devotee Account <span>→</span></Link>
        </div>
      </section>
    </main>
  );
}
