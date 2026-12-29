import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate, useSearchParams } from "react-router-dom";
import { motion } from "framer-motion";
import {
  ArrowRight,
  CheckCircle2,
  Eye,
  EyeOff,
  Lock,
  Mail,
  Sparkles,
} from "lucide-react";
import toast from "react-hot-toast";
import { login } from "../services/authService";
import useAuthStore from "../store/authStore";
import OAuthButtons from "../components/OAuthButtons";
import "../styles/auth.css";

function Login() {
  const navigate = useNavigate();
  const location = useLocation();
  const [searchParams, setSearchParams] = useSearchParams();
  const loginUser = useAuthStore((state) => state.login);

  useEffect(() => {
    const oauthError = searchParams.get("error");
    if (oauthError) {
      toast.error(oauthError);
      searchParams.delete("error");
      setSearchParams(searchParams, { replace: true });
    }
  }, [searchParams, setSearchParams]);

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [isPasswordFocused, setIsPasswordFocused] = useState(false);
  const [rememberMe, setRememberMe] = useState(false);
  const [loading, setLoading] = useState(false);

  const [errors, setErrors] = useState({ email: "", password: "" });

  const hideEyes = isPasswordFocused && !showPassword;

  const validateLogin = () => {
    const newErrors = { email: "", password: "" };
    let isValid = true;

    if (!email.trim()) {
      newErrors.email = "Email is required";
      isValid = false;
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      newErrors.email = "Enter a valid email address";
      isValid = false;
    }

    if (!password.trim()) {
      newErrors.password = "Password is required";
      isValid = false;
    }

    setErrors(newErrors);
    return isValid;
  };

  const handleLogin = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (!validateLogin()) return;

    setLoading(true);
    try {
      const data = await login({ email, password });

      loginUser(
        data.token,
        data.refreshToken,
        {
          userId: data.userId,
          email: data.email,
          firstName: data.firstName,
          lastName: data.lastName,
          role: data.role,
        },
        rememberMe
      );

      toast.success(`Welcome back, ${data.firstName}!`);
      const from =
        (location.state as { from?: { pathname?: string } })?.from?.pathname ||
        "/dashboard";
      navigate(from, { replace: true });
    } catch (error: any) {
      const status = error.response?.status;
      const backendMsg = error.response?.data?.message;

      if (status === 400 || status === 401 || status === 403) {
        setErrors((prev) => ({
          ...prev,
          password: backendMsg || "Invalid email or password",
        }));
      } else {
        toast.error(backendMsg || "Something went wrong. Please try again.");
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      {/* Spatial 3D Spheres */}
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

      {/* Floating Tilted Glass Cards */}
      <motion.div
        className="floating-glass-chip chip-left"
        animate={{ y: [0, -10, 0] }}
        transition={{ duration: 5, repeat: Infinity, ease: "easeInOut" }}
      >
        <Sparkles size={18} color="#7c3aed" />
        <span>Gemini ATS Score: 92%</span>
      </motion.div>

      <motion.div
        className="floating-glass-chip chip-right"
        animate={{ y: [0, 12, 0] }}
        transition={{ duration: 5.5, repeat: Infinity, ease: "easeInOut" }}
      >
        <CheckCircle2 size={18} color="#10b981" />
        <span>7-Point Eligibility Ready</span>
      </motion.div>

      {/* Main Spatial Glass Shell */}
      <motion.div
        className="auth-wrapper"
        initial={{ opacity: 0, y: 24, scale: 0.97 }}
        animate={{ opacity: 1, y: 0, scale: 1 }}
        transition={{ duration: 0.45, ease: [0.22, 1, 0.36, 1] }}
      >
        <div className="auth-header">
          <h1>Welcome Back</h1>
          <p>Login to continue your placement journey</p>
        </div>

        {/* Interactive Peeking Mascot */}
        <div className="mascot-stage">
          <svg width="120" height="86" viewBox="0 0 120 86" fill="none">
            {/* Hoodie shoulders */}
            <path
              d="M22 86C22 65 38 56 60 56C82 56 98 65 98 86"
              fill="#A78BFA"
            />
            {/* Head */}
            <circle cx="60" cy="40" r="24" fill="#FDE2C8" />
            {/* Hair */}
            <path
              d="M36 37C36 22 47 13 60 13C73 13 84 22 84 37C80 28 71 25 60 25C49 25 40 28 36 37Z"
              fill="#4C1D95"
            />
            {/* Eyes (open vs covered) */}
            {!hideEyes ? (
              <>
                <circle cx="51" cy="41" r="3" fill="#1E1B4B" />
                <circle cx="69" cy="41" r="3" fill="#1E1B4B" />
                <circle cx="52" cy="40" r="1" fill="#FFFFFF" />
                <circle cx="70" cy="40" r="1" fill="#FFFFFF" />
              </>
            ) : (
              <>
                <path
                  d="M46 41C48 44 54 44 56 41"
                  stroke="#1E1B4B"
                  strokeWidth="2.5"
                  strokeLinecap="round"
                />
                <path
                  d="M64 41C66 44 72 44 74 41"
                  stroke="#1E1B4B"
                  strokeWidth="2.5"
                  strokeLinecap="round"
                />
              </>
            )}
            {/* Smile */}
            <path
              d="M54 50C57 53 63 53 66 50"
              stroke="#9D174D"
              strokeWidth="2.4"
              strokeLinecap="round"
            />
            {/* Paws resting on card OR covering eyes */}
            <motion.circle
              cx="45"
              cy={hideEyes ? 42 : 74}
              r="7.5"
              fill="#FDE2C8"
              stroke="#E9D5FF"
              strokeWidth="2"
              animate={{ cy: hideEyes ? 42 : 74 }}
              transition={{ type: "spring", stiffness: 260, damping: 20 }}
            />
            <motion.circle
              cx="75"
              cy={hideEyes ? 42 : 74}
              r="7.5"
              fill="#FDE2C8"
              stroke="#E9D5FF"
              strokeWidth="2"
              animate={{ cy: hideEyes ? 42 : 74 }}
              transition={{ type: "spring", stiffness: 260, damping: 20 }}
            />
          </svg>
        </div>

        {/* Inner Clay-Glass Form Card */}
        <div className="auth-inner-card">
          <form className="auth-form" onSubmit={handleLogin}>
            {/* Email Pill */}
            <div>
              <div
                className={`pill-input-group ${errors.email ? "is-invalid" : ""}`}
              >
                <span className="pill-icon-badge">
                  <Mail size={16} />
                </span>
                <input
                  type="email"
                  placeholder="Email address"
                  value={email}
                  onChange={(e) => {
                    setEmail(e.target.value);
                    if (e.target.value.trim()) {
                      setErrors((prev) => ({ ...prev, email: "" }));
                    }
                  }}
                />
              </div>
              {errors.email && (
                <small className="text-danger ps-3">{errors.email}</small>
              )}
            </div>

            {/* Password Pill */}
            <div>
              <div
                className={`pill-input-group ${
                  errors.password ? "is-invalid" : ""
                }`}
              >
                <span className="pill-icon-badge">
                  <Lock size={16} />
                </span>
                <input
                  type={showPassword ? "text" : "password"}
                  placeholder="Password"
                  value={password}
                  onFocus={() => setIsPasswordFocused(true)}
                  onBlur={() => setIsPasswordFocused(false)}
                  onChange={(e) => {
                    setPassword(e.target.value);
                    if (e.target.value.trim()) {
                      setErrors((prev) => ({ ...prev, password: "" }));
                    }
                  }}
                />
                <button
                  type="button"
                  className="password-toggle-btn"
                  onClick={() => setShowPassword(!showPassword)}
                  aria-label="Toggle password visibility"
                >
                  {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
              {errors.password && (
                <small className="text-danger ps-3">{errors.password}</small>
              )}
            </div>

            <div className="auth-options" style={{ justifyContent: "space-between" }}>
              <label className="remember-me">
                <input
                  type="checkbox"
                  checked={rememberMe}
                  onChange={(e) => setRememberMe(e.target.checked)}
                />
                <span>Remember me</span>
              </label>
              <Link
                to="/forgot-password"
                style={{ fontSize: "0.85rem", color: "#7c3aed", textDecoration: "none", fontWeight: 500 }}
              >
                Forgot password?
              </Link>
            </div>

            <motion.button
              type="submit"
              className="auth-submit-btn"
              disabled={loading}
              whileHover={{ y: -2 }}
              whileTap={{ scale: 0.98 }}
            >
              <span>{loading ? "Signing in..." : "Login"}</span>
              {!loading && <ArrowRight size={16} />}
            </motion.button>
          </form>

          <OAuthButtons />

          <div className="auth-footer">
            Don&apos;t have an account? <Link to="/signup">Sign Up</Link>
          </div>
        </div>
      </motion.div>
    </div>
  );
}

export default Login;