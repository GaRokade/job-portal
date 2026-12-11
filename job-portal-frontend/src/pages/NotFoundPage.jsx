import { Link } from "react-router-dom";

export default function NotFoundPage() {
  return (
    <div className="py-16 text-center">
      <h1 className="text-3xl font-bold">404</h1>
      <p className="mt-2 text-gray-600">This page does not exist.</p>
      <Link to="/jobs" className="mt-4 inline-block text-blue-700 hover:underline">Back to jobs</Link>
    </div>
  );
}