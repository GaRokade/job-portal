import { Link } from "react-router-dom";

export default function ForbiddenPage() {
  return (
    <div className="py-16 text-center">
      <h1 className="text-3xl font-bold">403</h1>
      <p className="mt-2 text-gray-600">You do not have permission to open this page.</p>
      <Link to="/jobs" className="mt-4 inline-block text-blue-700 hover:underline">Back to jobs</Link>
    </div>
  );
}