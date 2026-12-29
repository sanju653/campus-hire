import { useState } from "react";
import { Link } from "react-router-dom";
import { motion } from "framer-motion";
import { ArrowLeft, ArrowRight, CheckCircle2, Mail } from "lucide-react";
import toast from "react-hot-toast";
import { forgotPassword } from "../services/authService";
import "../styles/auth.css";

function ForgotPassword() {
  const [email, setEmail] = useState("");
  const [loading, setLoading] = useState(false);
  const [submitted, setSubmitted] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (!email.trim() || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      setError("Enter a valid email address");
      return;
    }

    setError("");
    setLoading(true);
    try {
      const msg = await forgotPassword(email.trim());
      setSubmitted(true);
      toast.success(msg);
    } catch (err: any) {
      toast.error(
        err.response?.data?.message || "Could not process request. Try again."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <motion.div
        className="spatial-sphere sphere-1"
        animate={{ y: [0, 14, 0] }}
        transition={{ duration: 6, repeat: Infinity, ease: "easeInOut" }}
      />
      <motion.div
        className="spatial-sphere sphere-2"
        animate={{ y: [0, -16, 0] }}
        transition={{ duration: 7, repeat: Infinity, ease: "easeInOut" }}
      />

      <motion.div
        className="auth-wrapper"
        initial={{ opacity: 0, y: 24, scale: 0.97 }}
        animate={{ opacity: 1, y: 0, scale: 1 }}
        transition={{ duration: 0.45, ease: [0.22, 1, 0.36, 1] }}
      >
        <div className="auth-header">
          <h1>Forgot Password</h1>
          <p>Enter your registered email to receive a reset link</p>
        </div>

        <div className="auth-inner-card">
          {submitted ? (
            <div style={{ textAlign: "center", padding: "1rem 0" }}>
              <CheckCircle2
                size={42}
                color="#10b981"
                style={{ marginBottom: "0.75rem" }}
              />
              <h3 style={{ marginBottom: "0.5rem" }}>Check your email</h3>
              <p style={{ color: "#64748b", fontSize: "0.95rem" }}>
                If an account exists for <strong>{email}</strong>, a password
                reset link has been sent (check the backend console log in dev
                mode).
              </p>
              <div className="auth-footer" style={{ marginTop: "1.25rem" }}>
                <Link to="/reset-password">Have a reset token?</Link>
              </div>
            </div>
          ) : (
            <form className="auth-form" onSubmit={handleSubmit}>
              <div>
                <div className={`pill-input-group ${error ? "is-invalid" : ""}`}>
                  <span className="pill-icon-badge">
                    <Mail size={16} />
                  </span>
                  <input
                    type="email"
                    placeholder="Email address"
                    value={email}
                    onChange={(e) => {
                      setEmail(e.target.value);
                      if (error) setError("");
                    }}
                  />
                </div>
                {error && <small className="text-danger ps-3">{error}</small>}
              </div>

              <motion.button
                type="submit"
                className="auth-submit-btn"
                disabled={loading}
                whileHover={{ y: -2 }}
                whileTap={{ scale: 0.98 }}
              >
                <span>{loading ? "Sending..." : "Send Reset Link"}</span>
                {!loading && <ArrowRight size={16} />}
              </motion.button>
            </form>
          )}

          <div className="auth-footer">
            <Link
              to="/login"
              style={{ display: "inline-flex", alignItems: "center", gap: 6 }}
            >
              <ArrowLeft size={14} /> Back to Login
            </Link>
          </div>
        </div>
      </motion.div>
    </div>
  );
}

export default ForgotPassword;
