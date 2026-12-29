import { useEffect } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import toast from "react-hot-toast";
import useAuthStore from "../store/authStore";
import "../styles/auth.css";

function OAuth2Redirect() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const loginUser = useAuthStore((state) => state.login);

  useEffect(() => {
    const error = searchParams.get("error");
    if (error) {
      toast.error(error);
      navigate("/login", { replace: true });
      return;
    }

    const token = searchParams.get("token");
    const refreshToken = searchParams.get("refreshToken");
    const userId = searchParams.get("userId");
    const email = searchParams.get("email");
    const firstName = searchParams.get("firstName") || "User";
    const lastName = searchParams.get("lastName") || "";
    const role = searchParams.get("role") || "STUDENT";

    if (token && refreshToken && userId && email) {
      loginUser(
        token,
        refreshToken,
        {
          userId: Number(userId),
          email,
          firstName,
          lastName,
          role,
        },
        true
      );
      toast.success(`Welcome, ${firstName}!`);
      navigate("/dashboard", { replace: true });
    } else {
      toast.error("OAuth login failed: missing authentication tokens.");
      navigate("/login", { replace: true });
    }
  }, [searchParams, loginUser, navigate]);

  return (
    <div className="auth-page">
      <div className="auth-wrapper" style={{ textAlign: "center" }}>
        <div className="auth-inner-card" style={{ padding: "2rem" }}>
          <h3 style={{ marginBottom: "0.5rem" }}>Signing you in...</h3>
          <p style={{ color: "#64748b", margin: 0 }}>
            Completing your OAuth login, please wait.
          </p>
        </div>
      </div>
    </div>
  );
}

export default OAuth2Redirect;
