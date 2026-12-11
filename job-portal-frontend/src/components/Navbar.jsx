import { Link, NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { homePathFor, roleLabel } from "../utils/roles";

const linkClass = ({ isActive }) =>
  `text-sm ${isActive ? "font-semibold text-blue-700" : "text-gray-700 hover:text-blue-700"}`;

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate("/jobs");
  }

  return (
    <header className="border-b border-gray-200 bg-white">
      <div className="mx-auto flex max-w-5xl items-center justify-between px-4 py-3">
        <Link to="/jobs" className="text-lg font-bold text-blue-700">Job Portal</Link>
        <nav className="flex items-center gap-5">
          <NavLink to="/jobs" className={linkClass}>Jobs</NavLink>
          {user ? (
            <>
              <NavLink to={homePathFor(user.role)} className={linkClass}>Dashboard</NavLink>
              <span className="text-sm text-gray-500">
                {user.fullName} · {roleLabel(user.role)}
              </span>
              <button onClick={handleLogout} className="rounded border border-gray-300 px-3 py-1 text-sm hover:bg-gray-100">
                Logout
              </button>
            </>
          ) : (
            <>
              <NavLink to="/login" className={linkClass}>Login</NavLink>
              <NavLink to="/register" className={linkClass}>Register</NavLink>
            </>
          )}
        </nav>
      </div>
    </header>
  );
}