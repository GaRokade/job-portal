import { useState } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import * as authApi from "../api/authApi";
import ErrorMessage from "../components/ErrorMessage";
import TextField from "../components/TextField";
import { useAuth } from "../context/AuthContext";
import { getErrorInfo } from "../utils/errors";
import { homePathFor, ROLES } from "../utils/roles";

/** Mirrors the server rules for fast feedback. The server still validates everything. */
function validate(f) {
  const errors = {};
  if (!f.fullName.trim()) errors.fullName = "Full name is required";
  if (!/^\S+@\S+\.\S+$/.test(f.email.trim())) errors.email = "Enter a valid email address";
  if (f.password.length < 8 || f.password.length > 72) {
    errors.password = "Password must be 8 to 72 characters";
  } else if (!/(?=.*[a-z])(?=.*[A-Z])(?=.*\d)/.test(f.password)) {
    errors.password = "Use an uppercase letter, a lowercase letter and a digit";
  }
  if (f.phone.trim() && !/^[6-9]\d{9}$/.test(f.phone.trim())) {
    errors.phone = "Enter a valid 10-digit mobile number";
  }
  if (f.role === ROLES.RECRUITER && !f.companyName.trim()) {
    errors.companyName = "Company name is required for recruiters";
  }
  return errors;
}

export default function RegisterPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    fullName: "", email: "", password: "", phone: "", role: ROLES.CANDIDATE, companyName: "",
  });
  const [fieldErrors, setFieldErrors] = useState({});
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  if (user) {
    return <Navigate to={homePathFor(user.role)} replace />;
  }

  const update = (e) => setForm((current) => ({ ...current, [e.target.name]: e.target.value }));

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    const problems = validate(form);
    setFieldErrors(problems);
    if (Object.keys(problems).length > 0) return;

    // Optional fields must be left OUT when empty: the server rejects "" for phone (pattern check)
    const payload = {
      fullName: form.fullName.trim(),
      email: form.email.trim(),
      password: form.password,
      role: form.role,
    };
    if (form.phone.trim()) payload.phone = form.phone.trim();
    if (form.role === ROLES.RECRUITER) payload.companyName = form.companyName.trim();

    setSubmitting(true);
    try {
      await authApi.register(payload);
      const notice = form.role === ROLES.RECRUITER
        ? "Account created. A recruiter account must be approved by an admin before you can post jobs. You can log in now."
        : "Account created. You can log in now.";
      navigate("/login", { replace: true, state: { notice } });
    } catch (err) {
      const info = getErrorInfo(err);
      setFieldErrors(info.fieldErrors);   // field-by-field messages from the server's "errors" map
      setError(info.message);
      setSubmitting(false);
    }
  }

  return (
    <div className="mx-auto max-w-md">
      <h1 className="mb-4 text-2xl font-bold">Create an account</h1>
      <form onSubmit={handleSubmit} noValidate className="space-y-4 rounded-lg border border-gray-200 bg-white p-6 shadow-sm">
        <ErrorMessage message={error} />
        <div>
          <label htmlFor="role" className="block text-sm font-medium text-gray-700">I am a</label>
          <select id="role" name="role" value={form.role} onChange={update} className="mt-1 w-full rounded border border-gray-300 px-3 py-2 text-sm">
            <option value={ROLES.CANDIDATE}>Candidate (looking for jobs)</option>
            <option value={ROLES.RECRUITER}>Recruiter (hiring)</option>
          </select>
        </div>
        <TextField label="Full name" name="fullName" value={form.fullName} onChange={update} error={fieldErrors.fullName} maxLength={100} />
        <TextField label="Email" name="email" type="email" autoComplete="username" value={form.email} onChange={update} error={fieldErrors.email} maxLength={150} />
        <TextField label="Password" name="password" type="password" autoComplete="new-password" value={form.password} onChange={update} error={fieldErrors.password} />
        <TextField label="Phone (optional)" name="phone" value={form.phone} onChange={update} error={fieldErrors.phone} maxLength={10} />
        {form.role === ROLES.RECRUITER && (
          <TextField label="Company name" name="companyName" value={form.companyName} onChange={update} error={fieldErrors.companyName} maxLength={150} />
        )}
        <button
          type="submit"
          disabled={submitting}
          className="w-full rounded bg-blue-600 py-2 text-sm font-medium text-white hover:bg-blue-700 disabled:opacity-50"
        >
          {submitting ? "Creating account..." : "Register"}
        </button>
      </form>
      <p className="mt-4 text-sm text-gray-600">
        Already registered? <Link to="/login" className="text-blue-700 hover:underline">Log in</Link>
      </p>
    </div>
  );
}