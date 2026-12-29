import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { motion } from "framer-motion";
import {
  ArrowRight,
  CheckCircle2,
  Eye,
  EyeOff,
  Lock,
  Mail,
  Phone,
  Sparkles,
  User,
} from "lucide-react";
import toast from "react-hot-toast";
import { signup } from "../services/authService";
import useAuthStore from "../store/authStore";
import OAuthButtons from "../components/OAuthButtons";
import "../styles/auth.css";

type UserRole = "STUDENT" | "RECRUITER";

function Signup() {
  const navigate = useNavigate();
  const loginUser = useAuthStore((state) => state.login);

  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [password, setPassword] = useState("");
  const [role, setRole] = useState<UserRole>("STUDENT");
  const [showPassword, setShowPassword] = useState(false);
  const [isPasswordFocused, setIsPasswordFocused] = useState(false);
  const [loading, setLoading] = useState(false);

  const [errors, setErrors] = useState({
    firstName: "",
    lastName: "",
    email: "",
    password: "",
  });

  const hideEyes = isPasswordFocused && !showPassword;

  const validateSignup = () => {
    const newErrors = {
      firstName: "",
      lastName: "",
      email: "",
      password: "",
    };
    let isValid = true;

    if (!firstName.trim()) {
      newErrors.firstName = "First name is required";
      isValid = false;
    }
    if (!lastName.trim()) {
      newErrors.lastName = "Last name is required";
      isValid = false;
    }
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
    } else if (password.length < 6) {
      newErrors.password = "Minimum 6 characters";
      isValid = false;
    }

    setErrors(newErrors);
    return isValid;
  };

  const handleSignup = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (!validateSignup()) return;

    setLoading(true);
    try {
      const data = await signup({
        firstName: firstName.trim(),
        lastName: lastName.trim(),
        email: email.trim(),
        password,
        phone: phone.trim() || undefined,
        role,
      });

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
        true
      );

      toast.success("Account created! Welcome to CampusHire.");
      navigate("/dashboard", { replace: true });
    } catch (error: any) {
      const backendMsg = error.response?.data?.message;
      toast.error(backendMsg || "Registration failed. Please try again.");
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
        <span>AI Career Roadmap</span>
      </motion.div>

      <motion.div
        className="floating-glass-chip chip-right"
        animate={{ y: [0, 12, 0] }}
        transition={{ duration: 5.5, repeat: Infinity, ease: "easeInOut" }}
      >
        <CheckCircle2 size={18} color="#10b981" />
        <span>QR Drive Admit Pass</span>
      </motion.div>

      {/* Main Spatial Glass Shell */}
      <motion.div
        className="auth-wrapper"
        style={{ maxWidth: "480px" }}
        initial={{ opacity: 0, y: 24, scale: 0.97 }}
        animate={{ opacity: 1, y: 0, scale: 1 }}
        transition={{ duration: 0.45, ease: [0.22, 1, 0.36, 1] }}
      >
        <div className="auth-header">
          <h1>Create Account</h1>
          <p>Start your CampusHire journey today</p>
        </div>

        {/* Interactive Peeking Mascot */}
        <div className="mascot-stage">
          <svg width="120" height="86" viewBox="0 0 120 86" fill="none">
            <path
              d="M22 86C22 65 38 56 60 56C82 56 98 65 98 86"
              fill="#A78BFA"
            />
            <circle cx="60" cy="40" r="24" fill="#FDE2C8" />
            <path
              d="M36 37C36 22 47 13 60 13C73 13 84 22 84 37C80 28 71 25 60 25C49 25 40 28 36 37Z"
              fill="#4C1D95"
            />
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
            <path
              d="M54 50C57 53 63 53 66 50"
              stroke="#9D174D"
              strokeWidth="2.4"
              strokeLinecap="round"
            />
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
          <form className="auth-form" onSubmit={handleSignup}>
            {/* Role Selector (Public registration: Student or Recruiter only) */}
            <div
              className="role-selector"
              style={{ gridTemplateColumns: "repeat(2, 1fr)" }}
            >
              {(
                [
                  { value: "STUDENT", label: "Student" },
                  { value: "RECRUITER", label: "Recruiter" },
                ] as const
              ).map((item) => (
                <button
                  key={item.value}
                  type="button"
                  className={`role-pill ${role === item.value ? "active" : ""}`}
                  onClick={() => setRole(item.value)}
                >
                  {item.label}
                </button>
              ))}
            </div>

            {/* First & Last Name */}
            <div className="auth-name-row">
              <div>
                <div
                  className={`pill-input-group ${
                    errors.firstName ? "is-invalid" : ""
                  }`}
                >
                  <span className="pill-icon-badge">
                    <User size={15} />
                  </span>
                  <input
                    type="text"
                    placeholder="First name"
                    value={firstName}
                    onChange={(e) => {
                      setFirstName(e.target.value);
                      if (e.target.value.trim()) {
                        setErrors((prev) => ({ ...prev, firstName: "" }));
                      }
                    }}
                  />
                </div>
                {errors.firstName && (
                  <small className="text-danger ps-3">{errors.firstName}</small>
                )}
              </div>

              <div>
                <div
                  className={`pill-input-group ${
                    errors.lastName ? "is-invalid" : ""
                  }`}
                >
                  <span className="pill-icon-badge">
                    <User size={15} />
                  </span>
                  <input
                    type="text"
                    placeholder="Last name"
                    value={lastName}
                    onChange={(e) => {
                      setLastName(e.target.value);
                      if (e.target.value.trim()) {
                        setErrors((prev) => ({ ...prev, lastName: "" }));
                      }
                    }}
                  />
                </div>
                {errors.lastName && (
                  <small className="text-danger ps-3">{errors.lastName}</small>
                )}
              </div>
            </div>

            {/* Email Pill */}
            <div>
              <div
                className={`pill-input-group ${
                  errors.email ? "is-invalid" : ""
                }`}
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

            {/* Phone Pill (Optional) */}
            <div>
              <div className="pill-input-group">
                <span className="pill-icon-badge">
                  <Phone size={16} />
                </span>
                <input
                  type="tel"
                  placeholder="Phone (optional)"
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                />
              </div>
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
                  placeholder="Password (min 6 chars)"
                  value={password}
                  onFocus={() => setIsPasswordFocused(true)}
                  onBlur={() => setIsPasswordFocused(false)}
                  onChange={(e) => {
                    setPassword(e.target.value);
                    if (e.target.value.length >= 6) {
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

            <motion.button
              type="submit"
              className="auth-submit-btn"
              disabled={loading}
              whileHover={{ y: -2 }}
              whileTap={{ scale: 0.98 }}
            >
              <span>{loading ? "Creating account..." : "Sign Up"}</span>
              {!loading && <ArrowRight size={16} />}
            </motion.button>
          </form>

          <OAuthButtons />

          <div className="auth-footer">
            Already have an account? <Link to="/login">Login</Link>
          </div>
        </div>
      </motion.div>
    </div>
  );
}

export default Signup;