import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import { Toaster } from "react-hot-toast";
import Login from "./pages/Login";
import Signup from "./pages/Signup";
import ProtectedRoute from "./components/ProtectedRoute";
import AppLayout from "./components/AppLayout";
import Dashboard from "./components/Dashboard";
import Jobs from "./pages/Jobs";
import Applications from "./pages/Applications";
import AiSuite from "./pages/AiSuite";
import Drives from "./pages/Drives";
import Interviews from "./pages/Interviews";
import Offers from "./pages/Offers";
import Analytics from "./pages/Analytics";
import Profile from "./pages/Profile";
import Companies from "./pages/Companies";
import ForgotPassword from "./pages/ForgotPassword";
import ResetPassword from "./pages/ResetPassword";
import VerifyEmail from "./pages/VerifyEmail";
import AdminUsers from "./pages/AdminUsers";
import OAuth2Redirect from "./pages/OAuth2Redirect";

function App() {
  return (
    <BrowserRouter>
      <Toaster position="top-right" />
      <Routes>
        {/* Public Routes */}
        <Route path="/" element={<Navigate to="/login" replace />} />
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />
        <Route path="/reset-password" element={<ResetPassword />} />
        <Route path="/verify-email" element={<VerifyEmail />} />
        <Route path="/oauth2/redirect" element={<OAuth2Redirect />} />

        {/* Protected Routes (Requires JWT) */}
        <Route element={<ProtectedRoute />}>
          <Route element={<AppLayout />}>
            <Route path="/dashboard" element={<Dashboard />} />
            <Route path="/jobs" element={<Jobs />} />
            <Route path="/companies" element={<Companies />} />
            <Route path="/applications" element={<Applications />} />
            <Route path="/ai-suite" element={<AiSuite />} />
            <Route path="/drives" element={<Drives />} />
            <Route path="/interviews" element={<Interviews />} />
            <Route path="/offers" element={<Offers />} />
            <Route path="/profile" element={<Profile />} />

            {/* TPO Admin Only */}
            <Route element={<ProtectedRoute allowedRoles={["TPO_ADMIN", "ADMIN"]} />}>
              <Route path="/analytics" element={<Analytics />} />
              <Route path="/admin/users" element={<AdminUsers />} />
            </Route>
          </Route>
        </Route>

        {/* Fallback */}
        <Route path="*" element={<Navigate to="/dashboard" replace />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
