export default function Pagination({ page, totalPages, onChange }) {
  if (totalPages <= 1) return null;
  const button =
    "rounded border border-gray-300 bg-white px-4 py-2 text-sm hover:bg-gray-100 disabled:cursor-not-allowed disabled:opacity-40";
  return (
    <nav className="mt-6 flex items-center justify-between" aria-label="Pagination">
      <button className={button} disabled={page <= 0} onClick={() => onChange(page - 1)}>
        Previous
      </button>
      <span className="text-sm text-gray-600">
        Page {page + 1} of {totalPages}
      </span>
      <button className={button} disabled={page >= totalPages - 1} onClick={() => onChange(page + 1)}>
        Next
      </button>
    </nav>
  );
}