import { useState, useCallback, useRef } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import { Mail, Lock, ArrowRight, AlertCircle, CheckCircle } from "lucide-react";
import API from "../services/api";
import { useAuth } from "../context/AuthContext";

// Validation rules matching backend constraints
const VALIDATION_RULES = {
  email: {
    pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
    message: "Email should be valid",
  },
  password: {
    minLength: 6,
    message: "Password should have at least 6 characters",
  },
};

const ERROR_MESSAGES = {
  INVALID_CREDENTIALS: "Invalid email or password.",
  EMAIL_REQUIRED: "Email is required.",
  PASSWORD_REQUIRED: "Password is required.",
  NETWORK_ERROR: "Network error. Please check your connection.",
  SERVER_ERROR: "Server error. Please try again later.",
  EMAIL_INVALID: "Email should be valid.",
  PASSWORD_TOO_SHORT: "Password should have at least 6 characters.",
};

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const formRef = useRef(null);

  // State management
  const [data, setData] = useState({ email: "", password: "" });
  const [errors, setErrors] = useState({ email: "", password: "" });
  const [loading, setLoading] = useState(false);
  const [apiError, setApiError] = useState("");
  const [touched, setTouched] = useState({ email: false, password: false });

  const successMessage = location.state?.message;

  // Validation function
  const validateField = useCallback((name, value) => {
    let error = "";

    if (name === "email") {
      if (!value.trim()) {
        error = ERROR_MESSAGES.EMAIL_REQUIRED;
      } else if (!VALIDATION_RULES.email.pattern.test(value)) {
        error = ERROR_MESSAGES.EMAIL_INVALID;
      }
    } else if (name === "password") {
      if (!value) {
        error = ERROR_MESSAGES.PASSWORD_REQUIRED;
      } else if (value.length < VALIDATION_RULES.password.minLength) {
        error = ERROR_MESSAGES.PASSWORD_TOO_SHORT;
      }
    }

    return error;
  }, []);

  // Validate all fields
  const validateForm = useCallback(() => {
    const emailError = validateField("email", data.email);
    const passwordError = validateField("password", data.password);

    setErrors({ email: emailError, password: passwordError });

    return !emailError && !passwordError;
  }, [data, validateField]);

  // Handle input change with real-time validation
  const handleChange = useCallback((e) => {
    const { name, value } = e.target;

    setData((prev) => ({ ...prev, [name]: value }));

    // Validate on change if field was touched
    if (touched[name]) {
      const error = validateField(name, value);
      setErrors((prev) => ({ ...prev, [name]: error }));
    }

    // Clear API error when user starts typing
    if (apiError) {
      setApiError("");
    }
  }, [touched, validateField, apiError]);

  // Handle field blur - mark as touched and validate
  const handleBlur = useCallback((e) => {
    const { name } = e.target;

    setTouched((prev) => ({ ...prev, [name]: true }));

    const error = validateField(name, data[name]);
    setErrors((prev) => ({ ...prev, [name]: error }));
  }, [data, validateField]);

  // Handle form submission
  const handleSubmit = async (e) => {
    e.preventDefault();

    // Validate form
    if (!validateForm()) {
      return;
    }

    setLoading(true);
    setApiError("");

    try {
      // Sanitize input
      const sanitizedData = {
        email: data.email.trim().toLowerCase(),
        password: data.password,
      };

      const res = await API.post("/auth/login", sanitizedData, {
        timeout: 10000, // 10 second timeout
      });

      // Validate response structure
      if (!res.data || !res.data.token) {
        throw new Error("Invalid response from server");
      }

      login(res.data);
      navigate("/");
    } catch (err) {
      // Handle different error types
      if (err.response?.status === 401) {
        setApiError(ERROR_MESSAGES.INVALID_CREDENTIALS);
      } else if (err.response?.status === 429) {
        setApiError(
          "Too many login attempts. Please try again in a few minutes."
        );
      } else if (err.code === "ECONNABORTED") {
        setApiError(ERROR_MESSAGES.NETWORK_ERROR);
      } else if (!err.response) {
        setApiError(ERROR_MESSAGES.NETWORK_ERROR);
      } else if (err.response?.status >= 500) {
        setApiError(ERROR_MESSAGES.SERVER_ERROR);
      } else {
        setApiError(
          err.response?.data?.message || ERROR_MESSAGES.INVALID_CREDENTIALS
        );
      }

      // Log error for debugging (in production, send to monitoring service)
      console.error("Login error:", err);
    } finally {
      setLoading(false);
    }
  };

  const isFormValid =
    !errors.email && !errors.password && data.email && data.password;
  const hasErrors = errors.email || errors.password;

  return (
    <div className="min-h-screen bg-gradient-to-br from-indigo-50 via-white to-blue-50 flex flex-col justify-center py-12 sm:px-6 lg:px-8">
      <div className="sm:mx-auto sm:w-full sm:max-w-md">
        {/* Logo */}
        <div className="flex justify-center">
          <div className="text-3xl font-bold bg-gradient-to-r from-indigo-600 to-blue-600 bg-clip-text text-transparent">
            Spendiq
          </div>
        </div>

        {/* Heading */}
        <h2 className="mt-6 text-center text-3xl font-extrabold text-gray-900 tracking-tight">
          Sign in to your account
        </h2>

        {/* Sign up link */}
        <p className="mt-2 text-center text-sm text-gray-600">
          Or{" "}
          <Link
            to="/signup"
            className="font-medium text-indigo-600 hover:text-indigo-500 transition-colors focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 rounded"
          >
            create a new account
          </Link>
        </p>
      </div>

      {/* Form Container */}
      <div className="mt-8 sm:mx-auto sm:w-full sm:max-w-md">
        <div className="bg-white/80 backdrop-blur-xl py-8 px-4 shadow-xl shadow-indigo-900/5 sm:rounded-2xl sm:px-10 border border-white/20">
          <form
            ref={formRef}
            className="space-y-6"
            onSubmit={handleSubmit}
            noValidate
          >
            {/* Success Message */}
            {successMessage && (
              <div className="bg-green-50 border-l-4 border-green-500 p-4 rounded-md flex gap-3 animate-in slide-in-from-top">
                <CheckCircle className="h-5 w-5 text-green-600 flex-shrink-0 mt-0.5" />
                <p className="text-sm text-green-700">{successMessage}</p>
              </div>
            )}

            {/* API Error Message */}
            {apiError && (
              <div className="bg-red-50 border-l-4 border-red-500 p-4 rounded-md flex gap-3 animate-in slide-in-from-top">
                <AlertCircle className="h-5 w-5 text-red-600 flex-shrink-0 mt-0.5" />
                <p className="text-sm text-red-700">{apiError}</p>
              </div>
            )}

            {/* Email Field */}
            <div>
              <label
                className="block text-sm font-medium text-gray-700"
                htmlFor="email"
              >
                Email address
              </label>
              <div className="mt-1 relative rounded-md shadow-sm">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                  <Mail
                    className={`h-5 w-5 transition-colors ${
                      errors.email && touched.email
                        ? "text-red-400"
                        : "text-gray-400"
                    }`}
                  />
                </div>
                <input
                  id="email"
                  name="email"
                  type="email"
                  autoComplete="email"
                  required
                  disabled={loading}
                  className={`block w-full pl-10 pr-3 py-3 border rounded-xl transition-all outline-none bg-gray-50/50 disabled:opacity-50 disabled:cursor-not-allowed ${
                    errors.email && touched.email
                      ? "border-red-300 focus:ring-2 focus:ring-red-500 focus:border-transparent"
                      : "border-gray-200 focus:ring-2 focus:ring-indigo-500 focus:border-transparent"
                  }`}
                  placeholder="you@example.com"
                  value={data.email}
                  onChange={handleChange}
                  onBlur={handleBlur}
                  aria-invalid={errors.email && touched.email ? "true" : "false"}
                  aria-describedby={
                    errors.email && touched.email ? "email-error" : undefined
                  }
                />
                {errors.email && touched.email && (
                  <p id="email-error" className="mt-2 text-sm text-red-600">
                    {errors.email}
                  </p>
                )}
              </div>
            </div>

            {/* Password Field */}
            <div>
              <div className="flex items-center justify-between">
                <label
                  className="block text-sm font-medium text-gray-700"
                  htmlFor="password"
                >
                  Password
                </label>
                <Link
                  to="/forgot-password"
                  className="text-sm text-indigo-600 hover:text-indigo-500 font-medium transition-colors focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 rounded"
                >
                  Forgot password?
                </Link>
              </div>
              <div className="mt-1 relative rounded-md shadow-sm">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                  <Lock
                    className={`h-5 w-5 transition-colors ${
                      errors.password && touched.password
                        ? "text-red-400"
                        : "text-gray-400"
                    }`}
                  />
                </div>
                <input
                  id="password"
                  name="password"
                  type="password"
                  autoComplete="current-password"
                  required
                  disabled={loading}
                  className={`block w-full pl-10 pr-3 py-3 border rounded-xl transition-all outline-none bg-gray-50/50 disabled:opacity-50 disabled:cursor-not-allowed ${
                    errors.password && touched.password
                      ? "border-red-300 focus:ring-2 focus:ring-red-500 focus:border-transparent"
                      : "border-gray-200 focus:ring-2 focus:ring-indigo-500 focus:border-transparent"
                  }`}
                  placeholder="••••••••"
                  value={data.password}
                  onChange={handleChange}
                  onBlur={handleBlur}
                  aria-invalid={
                    errors.password && touched.password ? "true" : "false"
                  }
                  aria-describedby={
                    errors.password && touched.password
                      ? "password-error"
                      : undefined
                  }
                />
                {errors.password && touched.password && (
                  <p id="password-error" className="mt-2 text-sm text-red-600">
                    {errors.password}
                  </p>
                )}
              </div>
            </div>

            {/* Submit Button */}
            <div>
              <button
                type="submit"
                disabled={loading || (touched.email && touched.password && hasErrors)}
                className="w-full flex justify-center items-center gap-2 py-3 px-4 border border-transparent rounded-xl shadow-sm text-sm font-medium text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 transition-all disabled:opacity-70 disabled:cursor-not-allowed disabled:hover:bg-indigo-600"
              >
                {loading ? (
                  <>
                    <div className="animate-spin">
                      <div className="h-4 w-4 border-2 border-white border-t-transparent rounded-full" />
                    </div>
                    Signing in...
                  </>
                ) : (
                  <>
                    Sign in
                    <ArrowRight size={18} />
                  </>
                )}
              </button>
            </div>
          </form>
        </div>

        {/* Helper Text */}
        <p className="mt-4 text-center text-xs text-gray-500">
          We keep your login information secure and encrypted.
        </p>
      </div>
    </div>
  );
}

