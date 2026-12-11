import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { searchJobs } from "../api/jobApi";
import ErrorMessage from "../components/ErrorMessage";
import JobCard from "../components/JobCard";
import JobFilters, { FILTER_KEYS } from "../components/JobFilters";
import Pagination from "../components/Pagination";
import { getErrorInfo, isCanceled } from "../utils/errors";

const PAGE_SIZE = 10;
const API_KEYS = [...FILTER_KEYS, "sortBy", "direction", "page"];   // only these URL params ever reach the API

const SORT_OPTIONS = [
  { label: "Newest first", value: "createdAt:desc" },
  { label: "Oldest first", value: "createdAt:asc" },
  { label: "Title A–Z", value: "title:asc" },
  { label: "Highest salary", value: "maxSalary:desc" },
];

export default function JobListPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const query = searchParams.toString();
  const rawPage = Number(searchParams.get("page") ?? 0);
  const page = Number.isInteger(rawPage) && rawPage >= 0 ? rawPage : 0;
  const sortValue = `${searchParams.get("sortBy") ?? "createdAt"}:${searchParams.get("direction") ?? "desc"}`;

  // Whenever the URL changes, fetch. The cleanup cancels the previous request, so a slow old
  // response can never overwrite a newer one (and React StrictMode's double run is harmless).
  useEffect(() => {
    const controller = new AbortController();
    const params = { size: PAGE_SIZE };
    const current = new URLSearchParams(query);
    API_KEYS.forEach((key) => {
      const value = current.get(key);
      if (value) params[key] = value;      // empty values are never sent (an empty "experience" would be a 400)
    });

    setLoading(true);
    setError("");
    searchJobs(params, controller.signal)
      .then(setResult)
      .catch((err) => {
        if (isCanceled(err)) return;
        setResult(null);
        setError(getErrorInfo(err).message);
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });

    return () => controller.abort();
  }, [query]);

  function applyFilters(form) {
    const next = new URLSearchParams();
    FILTER_KEYS.forEach((key) => {
      const value = String(form[key] ?? "").trim();
      if (value) next.set(key, value);
    });
    if (next.get("skills")) {
      // "Java, Docker" -> "Java,Docker": the backend splits a comma list into the skills filter
      next.set("skills", next.get("skills").split(",").map((s) => s.trim()).filter(Boolean).join(","));
    }
    ["sortBy", "direction"].forEach((key) => {
      if (searchParams.get(key)) next.set(key, searchParams.get(key));
    });
    setSearchParams(next);           // no "page": a new search starts on the first page
  }

  function clearFilters() {
    setSearchParams(new URLSearchParams());
  }

  function changeSort(e) {
    const [sortBy, direction] = e.target.value.split(":");
    const next = new URLSearchParams(searchParams);
    next.set("sortBy", sortBy);
    next.set("direction", direction);
    next.delete("page");
    setSearchParams(next);
  }

  function changePage(newPage) {
    const next = new URLSearchParams(searchParams);
    next.set("page", String(newPage));
    setSearchParams(next);
    window.scrollTo({ top: 0 });
  }

  const initialFilters = Object.fromEntries(FILTER_KEYS.map((key) => [key, searchParams.get(key) ?? ""]));
  // When the filters in the URL change (back button, Clear), a new key rebuilds the form with fresh values
  const filtersKey = FILTER_KEYS.map((key) => searchParams.get(key) ?? "").join("|");

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">Find your next job</h1>

      <JobFilters key={filtersKey} initial={initialFilters} onSubmit={applyFilters} onReset={clearFilters} />

      <ErrorMessage message={error} />
      {loading && !result && <p className="text-sm text-gray-500">Loading jobs...</p>}

      {result && (
        <section className={loading ? "opacity-60" : ""}>
          <div className="mb-3 flex items-center justify-between">
            <p className="text-sm text-gray-600">
              {result.totalElements} {result.totalElements === 1 ? "job" : "jobs"} found
            </p>
            <label className="text-sm text-gray-600">
              Sort:{" "}
              <select value={sortValue} onChange={changeSort} className="rounded border border-gray-300 px-2 py-1 text-sm">
                {SORT_OPTIONS.map((option) => (
                  <option key={option.value} value={option.value}>{option.label}</option>
                ))}
              </select>
            </label>
          </div>

          {result.content.length === 0 ? (
            <p className="rounded border border-dashed border-gray-300 bg-white p-8 text-center text-sm text-gray-500">
              No jobs match your search. Try fewer filters.
            </p>
          ) : (
            <ul className="space-y-4">
              {result.content.map((job) => <JobCard key={job.id} job={job} />)}
            </ul>
          )}

          <Pagination page={result.page} totalPages={result.totalPages} onChange={changePage} />
        </section>
      )}
    </div>
  );
}