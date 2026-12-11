const inr = new Intl.NumberFormat("en-IN", {
  style: "currency",
  currency: "INR",
  maximumFractionDigits: 0,
});

export function formatSalary(min, max) {
  if (min == null && max == null) return "Salary not disclosed";
  if (min != null && max != null) return `${inr.format(min)} – ${inr.format(max)}`;
  return min != null ? `From ${inr.format(min)}` : `Up to ${inr.format(max)}`;
}

export function formatExperience(min, max) {
  if (min == null && max == null) return "Any experience";
  if (min != null && max != null) return `${min}–${max} yrs`;
  return min != null ? `${min}+ yrs` : `Up to ${max} yrs`;
}

export function formatDate(value) {
  if (!value) return "";
  // a date-only value like "2027-12-31" must be read as local time, or it can shift by a day
  const date = new Date(value.length === 10 ? `${value}T00:00:00` : value);
  return date.toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });
}

export const JOB_TYPE_LABELS = {
  FULL_TIME: "Full time",
  PART_TIME: "Part time",
  INTERNSHIP: "Internship",
  CONTRACT: "Contract",
  REMOTE: "Remote",
};