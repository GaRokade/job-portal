import { Navigate, Route, Routes } from "react-router-dom";
import Layout from "./components/Layout";
import ProtectedRoute from "./components/ProtectedRoute";
import DashboardPlaceholder from "./pages/DashboardPlaceholder";
import ForbiddenPage from "./pages/ForbiddenPage";
import JobDetailPage from "./pages/JobDetailPage";
import JobListPage from "./pages/JobListPage";
import LoginPage from "./pages/LoginPage";
import NotFoundPage from "./pages/NotFoundPage";
import RegisterPage from "./pages/RegisterPage";
import { ROLES } from "./utils/roles";

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        {/* public */}
        <Route path="/" element={<Navigate to="/jobs" replace />} />
        <Route path="/jobs" element={<JobListPage />} />
        <Route path="/jobs/:id" element={<JobDetailPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />

        {/* protected, one block per role */}
        <Route element={<ProtectedRoute allowedRoles={[ROLES.CANDIDATE]} />}>
          <Route path="/candidate" element={<DashboardPlaceholder title="Candidate dashboard" apiPath="/candidate/dashboard" />} />
        </Route>
        <Route element={<ProtectedRoute allowedRoles={[ROLES.RECRUITER]} />}>
          <Route path="/recruiter" element={<DashboardPlaceholder title="Recruiter dashboard" apiPath="/recruiter/dashboard" />} />
        </Route>
        <Route element={<ProtectedRoute allowedRoles={[ROLES.ADMIN]} />}>
          <Route path="/admin" element={<DashboardPlaceholder title="Admin dashboard" apiPath="/admin/stats" />} />
        </Route>

        <Route path="/forbidden" element={<ForbiddenPage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  );
}