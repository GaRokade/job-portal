import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { getJob } from "../api/jobApi";
import ErrorMessage from "../components/ErrorMessage";
import { useAuth } from "../context/AuthContext";
import { getErrorInfo, isCanceled } from "../utils/errors";
import { formatDate, formatExperience, formatSalary, JOB_TYPE_LABELS } from "../utils/format";
import { ROLES } from "../utils/roles";

export default function JobDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const [job, setJob] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const controller = new AbortController();
    setLoading(true);
    setError("");
    getJob(id, controller.signal)
      .then(setJob)
      .catch((err) => {
        if (isCanceled(err)) return;
        setJob(null);
        const info = getErrorInfo(err);
        setError(info.status === 404 ? "This job does not exist or was removed." : info.message);
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, [id]);

  if (loading) return <p className="text-sm text-gray-500">Loading job...</p>;

  if (error) {
    return (
      <div className="space-y-4">
        <ErrorMessage message={error} />
        <Link to="/jobs" className="text-sm text-blue-700 hover:underline">← Back to jobs</Link>
      </div>
    );
  }

  return (
    <article className="space-y-5">
      <Link to="/jobs" className="text-sm text-blue-700 hover:underline">← Back to jobs</Link>
      <header className="rounded-lg border border-gray-200 bg-white p-6 shadow-sm">
        <h1 className="text-2xl font-bold">{job.title}</h1>
        <p className="mt-1 text-gray-600">{job.companyName} · {job.location}</p>
        <dl className="mt-4 grid gap-3 text-sm sm:grid-cols-2">
          <div><dt className="text-gray-500">Job type</dt><dd>{JOB_TYPE_LABELS[job.jobType] ?? job.jobType}</dd></div>
          <div><dt className="text-gray-500">Experience</dt><dd>{formatExperience(job.minExperience, job.maxExperience)}</dd></div>
          <div><dt className="text-gray-500">Salary</dt><dd>{formatSalary(job.minSalary, job.maxSalary)}</dd></div>
          <div><dt className="text-gray-500">Apply by</dt><dd>{job.applicationDeadline ? formatDate(job.applicationDeadline) : "No deadline"}</dd></div>
        </dl>
        {job.skills.length > 0 && (
          <div className="mt-4 flex flex-wrap gap-2">
            {job.skills.map((skill) => (
              <span key={skill} className="rounded bg-blue-50 px-2 py-1 text-xs text-blue-700">{skill}</span>
            ))}
          </div>
        )}
      </header>

      <section className="rounded-lg border border-gray-200 bg-white p-6 shadow-sm">
        <h2 className="mb-2 text-lg font-semibold">Description</h2>
        <p className="whitespace-pre-line text-sm leading-relaxed text-gray-800">{job.description}</p>
      </section>

      <section className="rounded-lg border border-gray-200 bg-white p-6 shadow-sm">
        {!user && (
          <p className="text-sm">
            <Link to="/login" className="text-blue-700 hover:underline">Log in</Link> as a candidate to apply for this job.
          </p>
        )}
        {user?.role === ROLES.CANDIDATE && (
          <button disabled className="cursor-not-allowed rounded bg-gray-300 px-5 py-2 text-sm text-gray-600">
            Apply (coming in Module 18)
          </button>
        )}
        {user && user.role !== ROLES.CANDIDATE && (
          <p className="text-sm text-gray-600">Only candidates can apply for jobs.</p>
        )}
      </section>
    </article>
  );
}