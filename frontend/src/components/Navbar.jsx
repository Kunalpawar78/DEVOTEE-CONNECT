import { useState } from "react";
import { NavLink, Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const isAdmin =
    user?.userRole === "ADMIN" || user?.userRole === "SUPER_ADMIN";

  const closeMenu = () => setOpen(false);

  const handleLogout = () => {
    logout();
    closeMenu();
    navigate("/");
  };

  const linkClass = ({ isActive }) => `nav-link ${isActive ? "active" : ""}`;

  return (
    <nav className={`navbar ${isAdmin ? "navbar-admin" : ""}`}>
      <div className="container navbar-inner">
        <Link
          to={user ? (isAdmin ? "/admin" : "/dashboard") : "/"}
          className="brand"
          onClick={closeMenu}
        >
          <span className="brand-mark">{isAdmin ? "✦" : "ॐ"}</span>
          <span className="brand-copy">
            <strong>{isAdmin ? "Temple Administration" : "Mahakal"}</strong>
            <small>
              {isAdmin ? "Seva Management Portal" : "Devotee Connect"}
            </small>
          </span>
        </Link>

        <button
          className="nav-toggle"
          type="button"
          aria-label="Toggle navigation"
          aria-expanded={open}
          onClick={() => setOpen((v) => !v)}
        >
          <span />
          <span />
          <span />
        </button>

        <div className={`nav-links ${open ? "open" : ""}`}>
          {user && isAdmin && (
            <>
              <NavLink to="/admin" className={linkClass} onClick={closeMenu}>
                Dashboard
              </NavLink>
              <NavLink to="/profile" className={linkClass} onClick={closeMenu}>
                Profile
              </NavLink>
            </>
          )}

          {user && !isAdmin && (
            <>
              <NavLink
                to="/dashboard"
                className={linkClass}
                onClick={closeMenu}
              >
                Home
              </NavLink>
              <NavLink to="/aarti" className={linkClass} onClick={closeMenu}>
                Aarti
              </NavLink>
              <NavLink
                to="/darshan-pass"
                className={linkClass}
                onClick={closeMenu}
              >
                Darshan
              </NavLink>
              <NavLink
                to="/pooja-booking"
                className={linkClass}
                onClick={closeMenu}
              >
                Pooja
              </NavLink>
              <NavLink
                to="/accommodation"
                className={linkClass}
                onClick={closeMenu}
              >
                Stay
              </NavLink>
              <NavLink to="/donation" className={linkClass} onClick={closeMenu}>
                Daan
              </NavLink>
              <NavLink
                to="/my-payments"
                className={linkClass}
                onClick={closeMenu}
              >
                Payments
              </NavLink>
              <NavLink to="/profile" className={linkClass} onClick={closeMenu}>
                Profile
              </NavLink>
            </>
          )}

          {!user ? (
            <>
              <NavLink to="/login" className="nav-link" onClick={closeMenu}>
                Login
              </NavLink>
              <Link
                to="/register"
                className="btn btn-primary nav-register"
                onClick={closeMenu}
              >
                Begin Seva
              </Link>
            </>
          ) : (
            <button
              className="btn btn-outline nav-logout"
              onClick={handleLogout}
            >
              Sign out
            </button>
          )}
        </div>
      </div>
    </nav>
  );
}
