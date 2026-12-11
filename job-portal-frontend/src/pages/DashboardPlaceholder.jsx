import { useEffect, useState } from "react";
import { getJson } from "../api/dashboardApi";
import ErrorMessage from "../components/ErrorMessage";
import { useAuth } from "../context/AuthContext";
import { getErrorInfo, isCanceled } from "../utils/errors";

/** Temporary page: proves login, the token header and role protection work end to end. */
export default function DashboardPlaceholder({ title, apiPath }) {
  const { user } = useAuth();
  const [data, setData] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    const controller = new AbortController();
    getJson(apiPath, controller.signal)
      .then(setData)
      .catch((err) => {
        if (!isCanceled(err)) setError(`${getErrorInfo(err).message}`);
      });
    return () => controller.abort();
  }, [apiPath]);

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">{title}</h1>
      <p className="text-sm text-gray-600">Welcome, {user.fullName}. Real screens arrive in Module 18.</p>
      <ErrorMessage message={error} />
      {data && (
        <pre className="overflow-x-auto rounded bg-gray-900 p-4 text-xs text-green-300">
          {JSON.stringify(data, null, 2)}
        </pre>
      )}
    </div>
  );
}