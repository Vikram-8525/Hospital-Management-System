
import React, { useState } from "react";
import { useNavigate } from "react-router-dom";

import api from "../../services/api";

import "../../styles/auth.css";
import PublicNavbar from "../../components/common/PublicNavbar";

function ForgotPassword() {

    const navigate = useNavigate();

    const [loginEmail, setLoginEmail] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");

    // =========================================
    // SEND PASSWORD RESET EMAIL
    // =========================================

    const handleSubmit = async (e) => {

        e.preventDefault();

        setError("");
        setSuccess("");

        // =========================================
        // VALIDATION
        // =========================================

        if (!loginEmail.trim()) {

            setError("Email is required.");

            return;
        }

        try {

            setLoading(true);

            // =========================================
            // REQUEST PASSWORD RESET EMAIL
            // =========================================

            await api.post(
                "/auth/forgot-password",
                {
                    loginEmail: loginEmail.trim()
                }
            );

            // =========================================
            // SUCCESS
            // =========================================

            setSuccess(
                "If an enabled account exists with this email, you will receive a password reset link. Please check your inbox."
            );

        } catch (error) {

            console.error(
                "Forgot password error:",
                error
            );

            let message =
                "Unable to process your request. Please try again.";

            if (
                typeof error.response?.data === "string"
            ) {

                message = error.response.data;

            } else if (
                error.response?.data?.message
            ) {

                message = error.response.data.message;

            }

            setError(message);

        } finally {

            setLoading(false);

        }

    };

    // =========================================
    // RETURN
    // =========================================

    return (
        <>
            <PublicNavbar />

            <div className="auth-page">

                <div className="auth-card">

                    {/* =================================
                        LOGO
                    ================================= */}

                    <div className="auth-logo">

                        <div className="auth-logo-icon">
                            🏥
                        </div>

                    </div>

                    {/* =================================
                        HEADER
                    ================================= */}

                    <div className="auth-header">

                        <h1>
                            Forgot Password
                        </h1>

                        <p>
                            Reset your hospital account password
                        </p>

                    </div>

                    {/* =================================
                        ERROR
                    ================================= */}

                    {error && (

                        <div className="auth-error">
                            ⚠️ {error}
                        </div>

                    )}

                    {/* =================================
                        SUCCESS
                    ================================= */}

                    {success && (

                        <div className="auth-success">
                            ✓ {success}
                        </div>

                    )}

                    {/* =================================
                        INFORMATION
                    ================================= */}

                    <div className="auth-info">

                        Enter your registered login email.
                        We will send you a secure password
                        reset link.

                    </div>

                    {/* =================================
                        FORM
                    ================================= */}

                    <form
                        className="auth-form"
                        onSubmit={handleSubmit}
                    >

                        {/* =================================
                            EMAIL
                        ================================= */}

                        <div className="form-group">

                            <label htmlFor="loginEmail">
                                Login Email
                            </label>

                            <input
                                id="loginEmail"
                                type="email"
                                name="loginEmail"
                                placeholder="Enter your login email"
                                value={loginEmail}
                                onChange={(e) => {

                                    setLoginEmail(
                                        e.target.value
                                    );

                                    setError("");
                                    setSuccess("");

                                }}
                                autoComplete="email"
                                required
                            />

                        </div>

                        {/* =================================
                            SEND RESET LINK BUTTON
                        ================================= */}

                        <button
                            type="submit"
                            className="auth-primary-button"
                            disabled={loading}
                        >

                            {loading
                                ? "Sending..."
                                : "Send Reset Link"
                            }

                        </button>

                    </form>

                    {/* =================================
                        BACK TO LOGIN
                    ================================= */}

                    <div className="auth-divider">

                        <span>
                            Remember your password?
                        </span>

                    </div>

                    <button
                        type="button"
                        className="auth-secondary-button"
                        onClick={() => navigate("/login")}
                    >

                        Back to Login

                    </button>

                    {/* =================================
                        FOOTER
                    ================================= */}

                    <div className="auth-footer">

                        <p>
                            Hospital Management System
                        </p>

                        <span>
                            Secure Healthcare Management
                        </span>

                    </div>

                </div>

            </div>

        </>
    );

}

export default ForgotPassword;
