import { useState } from "react";
import { JOB_TYPE_LABELS } from "../utils/format";
import TextField from "./TextField";

export const FILTER_KEYS = ["keyword", "location", "jobType", "experience", "minSalary", "skills"];

export default function JobFilters({ initial, onSubmit, onReset }) {
  const [form, setForm] = useState(initial);
  const update = (e) => setForm((current) => ({ ...current, [e.target.name]: e.target.value }));

  return (
    <form
      onSubmit={(e) => {
        e.preventDefault();
        onSubmit(form);
      }}
      className="grid gap-4 rounded-lg border border-gray-200 bg-white p-5 shadow-sm sm:grid-cols-2 lg:grid-cols-3"
    >
      <TextField label="Keyword (title or company)" name="keyword" value={form.keyword} onChange={update} maxLength={100} />
      <TextField label="Location" name="location" value={form.location} onChange={update} maxLength={100} />
      <div>
        <label htmlFor="jobType" className="block text-sm font-medium text-gray-700">Job type</label>
        <select
          id="jobType"
          name="jobType"
          value={form.jobType}
          onChange={update}
          className="mt-1 w-full rounded border border-gray-300 px-3 py-2 text-sm"
        >
          <option value="">Any</option>
          {Object.entries(JOB_TYPE_LABELS).map(([value, label]) => (
            <option key={value} value={value}>{label}</option>
          ))}
        </select>
      </div>
      <TextField label="Your experience (years)" name="experience" type="number" min="0" max="50" value={form.experience} onChange={update} />
      <TextField label="Minimum salary (₹ per year)" name="minSalary" type="number" min="0" value={form.minSalary} onChange={update} />
      <TextField label="Skills (comma separated, max 10)" name="skills" value={form.skills} onChange={update} placeholder="Java, Docker" />
      <div className="flex gap-3 sm:col-span-2 lg:col-span-3">
        <button type="submit" className="rounded bg-blue-600 px-5 py-2 text-sm font-medium text-white hover:bg-blue-700">
          Search
        </button>
        <button type="button" onClick={onReset} className="rounded border border-gray-300 px-5 py-2 text-sm hover:bg-gray-100">
          Clear
        </button>
      </div>
    </form>
  );
}