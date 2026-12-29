import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { motion } from "framer-motion";
import { ArrowLeft, CheckCircle2, Mail, XCircle } from "lucide-react";
import toast from "react-hot-toast";
import { resendVerification, verifyEmail } from "../services/authService";
import "../styles/auth.css";

function VerifyEmail() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get("token") || "";

  const [status, setStatus] = useState<"idle" | "loading" | "success" | "error">(
    token ? "loading" : "idle"
  );
  const [message, setMessage] = useState("");
  const [email, setEmail] = useState("");
  const [resending, setResending] = useState(false);

  useEffect(() => {
    if (!token) return;
    verifyEmail(token)
      .then((msg) => {
        setStatus("success");
        setMessage(msg);
      })
      .catch((err: any) => {
        setStatus("error");
        setMessage(
          err.response?.data?.message || "Invalid or expired verification link."
        );
      });
  }, [token]);

  const handleResend = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (!email.trim()) return;
    setResending(true);
    try {
      const msg = await resendVerification(email.trim());
      toast.success(msg);
    } catch (err: any) {
      toast.error(
        err.response?.data?.message || "Could not resend verification email."
      );
    } finally {
      setResending(false);
    }
  };

  return (
    <div className="auth-page">
      <motion.div
        className="auth-wrapper"
        initial={{ opacity: 0, y: 24, scale: 0.97 }}
        animate={{ opacity: 1, y: 0, scale: 1 }}
        transition={{ duration: 0.45, ease: [0.22, 1, 0.36, 1] }}
      >
        <div className="auth-header">
          <h1>Email Verification</h1>
          <p>Confirm your CampusHire account email</p>
        </div>

        <div className="auth-inner-card" style={{ textAlign: "center" }}>
          {status === "loading" && <p>Verifying your email...</p>}

          {status === "success" && (
            <div style={{ padding: "1rem 0" }}>
              <CheckCircle2 size={42} color="#10b981" />
              <h3 style={{ marginTop: "0.75rem" }}>Verified!</h3>
              <p style={{ color: "#64748b" }}>{message}</p>
            </div>
          )}

          {status === "error" && (
            <div style={{ padding: "1rem 0" }}>
              <XCircle size={42} color="#ef4444" />
              <h3 style={{ marginTop: "0.75rem" }}>Verification Failed</h3>
              <p style={{ color: "#64748b" }}>{message}</p>
            </div>
          )}

          {(status === "idle" || status === "error") && (
            <form
              className="auth-form"
              onSubmit={handleResend}
              style={{ marginTop: "1rem", textAlign: "left" }}
            >
              <div className="pill-input-group">
                <span className="pill-icon-badge">
                  <Mail size={16} />
                </span>
                <input
                  type="email"
                  placeholder="Enter email to resend verification"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                />
              </div>
              <button
                type="submit"
                className="auth-submit-btn"
                disabled={resending}
              >
                {resending ? "Sending..." : "Resend Verification Email"}
              </button>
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

export default VerifyEmail;
