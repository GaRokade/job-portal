import { useState } from "react";
import { Link, Navigate, useLocation } from "react-router-dom";
import ErrorMessage from "../components/ErrorMessage";
import TextField from "../components/TextField";
import { useAuth } from "../context/AuthContext";
import { getErrorInfo } from "../utils/errors";
import { homePathFor } from "../utils/roles";

export default function LoginPage() {
  const { user, login } = useAuth();
  const location = useLocation();
  const [form, setForm] = useState({ email: "", password: "" });
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const notice = location.state?.notice;
  const from = location.state?.from?.pathname;

  // Once logged in (or already logged in), leave this page
  if (user) {
    return <Navigate to={from ?? homePathFor(user.role)} replace />;
  }

  const update = (e) => setForm((current) => ({ ...current, [e.target.name]: e.target.value }));

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    setSubmitting(true);
    try {
      await login(form.email.trim(), form.password);   // success: the redirect above takes over
    } catch (err) {
      setError(getErrorInfo(err).message);
      setSubmitting(false);
    }
  }

  return (
    <div className="mx-auto max-w-md">
      <h1 className="mb-4 text-2xl font-bold">Log in</h1>
      {notice && (
        <div role="status" className="mb-4 rounded border border-green-300 bg-green-50 px-4 py-3 text-sm text-green-800">
          {notice}
        </div>
      )}
      <form onSubmit={handleSubmit} className="space-y-4 rounded-lg border border-gray-200 bg-white p-6 shadow-sm">
        <ErrorMessage message={error} />
        <TextField label="Email" name="email" type="email" autoComplete="username" required value={form.email} onChange={update} />
        <TextField label="Password" name="password" type="password" autoComplete="current-password" required value={form.password} onChange={update} />
        <button
          type="submit"
          disabled={submitting}
          className="w-full rounded bg-blue-600 py-2 text-sm font-medium text-white hover:bg-blue-700 disabled:opacity-50"
        >
          {submitting ? "Logging in..." : "Log in"}
        </button>
      </form>
      <p className="mt-4 text-sm text-gray-600">
        New here? <Link to="/register" className="text-blue-700 hover:underline">Create an account</Link>
      </p>
    </div>
  );
}