import { Link } from "react-router-dom";
import { formatDate, formatExperience, formatSalary, JOB_TYPE_LABELS } from "../utils/format";

const badge = "rounded bg-gray-100 px-2 py-1 text-xs text-gray-700";

export default function JobCard({ job }) {
  return (
    <li className="rounded-lg border border-gray-200 bg-white p-5 shadow-sm hover:shadow">
      <Link to={`/jobs/${job.id}`} className="text-lg font-semibold text-blue-700 hover:underline">
        {job.title}
      </Link>
      <p className="mt-1 text-sm text-gray-600">
        {job.companyName} · {job.location}
      </p>
      <div className="mt-3 flex flex-wrap gap-2">
        <span className={badge}>{JOB_TYPE_LABELS[job.jobType] ?? job.jobType}</span>
        <span className={badge}>{formatExperience(job.minExperience, job.maxExperience)}</span>
        <span className={badge}>{formatSalary(job.minSalary, job.maxSalary)}</span>
        {job.applicationDeadline && <span className={badge}>Apply by {formatDate(job.applicationDeadline)}</span>}
      </div>
      {job.skills.length > 0 && (
        <div className="mt-3 flex flex-wrap gap-2">
          {job.skills.map((skill) => (
            <span key={skill} className="rounded bg-blue-50 px-2 py-1 text-xs text-blue-700">
              {skill}
            </span>
          ))}
        </div>
      )}
    </li>
  );
}