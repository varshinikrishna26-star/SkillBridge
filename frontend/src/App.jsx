import { useState, useEffect } from "react";
import "./App.css";

import StudentDashboard from "./StudentDashboard";
import MentorDashboard from "./MentorDashboard";
import AdminDashboard from "./AdminDashboard";
import Certificate from "./pages/Certificate";

function App() {

    const [showLogin, setShowLogin] = useState(false);
    const [showRegister, setShowRegister] = useState(false);
    const [role, setRole] = useState("STUDENT");

    const [isLoggedIn, setIsLoggedIn] = useState(
        Boolean(localStorage.getItem("token"))
    );

    const [showHomePage, setShowHomePage] = useState(false);
    const [showCertificates, setShowCertificates] = useState(false);

    const [loginData, setLoginData] = useState({
        email: "",
        password: ""
    });

    const [registerData, setRegisterData] = useState({
        fullName: "",
        email: "",
        password: ""
    });

    const [loading, setLoading] = useState(false);

    // DATABASE COURSES
    const [courses, setCourses] = useState([]);
    const [coursesLoading, setCoursesLoading] = useState(true);
    const [coursesError, setCoursesError] = useState("");

    const userRole = localStorage.getItem("userRole");

    // FETCH COURSES FROM MYSQL THROUGH SPRING BOOT
    useEffect(() => {

        const fetchCourses = async () => {

            try {

                setCoursesLoading(true);
                setCoursesError("");

                const response = await fetch(
                    "http://localhost:8082/api/courses"
                );

                if (!response.ok) {
                    throw new Error("Unable to load courses.");
                }

                const data = await response.json();

                setCourses(Array.isArray(data) ? data : []);

            } catch (error) {

                console.error("Course loading error:", error);
                setCoursesError(error.message);

            } finally {

                setCoursesLoading(false);

            }

        };

        fetchCourses();

    }, []);

    const styles = {

        overlay: {
            position: "fixed",
            inset: 0,
            background: "rgba(15,23,42,0.75)",
            display: "flex",
            justifyContent: "center",
            alignItems: "center",
            zIndex: 1000,
            padding: "15px"
        },

        modal: {
            background: "white",
            padding: "30px",
            borderRadius: "18px",
            width: "380px",
            maxWidth: "100%",
            position: "relative",
            boxShadow: "0 20px 50px rgba(0,0,0,0.2)",
            maxHeight: "90vh",
            overflowY: "auto"
        },

        input: {
            width: "100%",
            padding: "13px",
            margin: "10px 0",
            border: "1px solid #d1d5db",
            borderRadius: "8px",
            boxSizing: "border-box",
            fontSize: "14px"
        },

        button: {
            padding: "13px 22px",
            background: "#4169e1",
            color: "white",
            border: "none",
            borderRadius: "8px",
            cursor: "pointer",
            fontWeight: "bold",
            fontSize: "14px"
        },

        close: {
            position: "absolute",
            right: "15px",
            top: "10px",
            border: "none",
            background: "transparent",
            fontSize: "28px",
            cursor: "pointer"
        }

    };

    const openLogin = () => {
        setShowLogin(true);
        setShowRegister(false);
    };

    const openRegister = (selectedRole = "STUDENT") => {
        setRole(selectedRole);
        setShowRegister(true);
        setShowLogin(false);
    };

    // COURSE ICON
    const getCourseIcon = (course) => {

        const text = (
            (course.title || "") + " " +
            (course.category || "")
        ).toLowerCase();

        if (text.includes("java")) return "☕";
        if (text.includes("python")) return "🐍";
        if (text.includes("artificial intelligence") || text.includes("ai")) return "🤖";
        if (text.includes("web")) return "🌐";
        if (text.includes("data")) return "📊";

        return "💻";

    };

    // LOGIN
    const handleLogin = async (e) => {

        e.preventDefault();
        setLoading(true);

        try {

            const response = await fetch(
                "http://localhost:8082/api/auth/login",
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(loginData)
                }
            );

            const responseText = await response.text();

            let data = {};

            try {
                data = responseText ? JSON.parse(responseText) : {};
            } catch {
                data = { message: responseText };
            }

            if (!response.ok) {
                throw new Error(
                    data.message ||
                    data.error ||
                    responseText ||
                    "Login failed"
                );
            }

            const token = data.token || data.accessToken || data.jwt;

            if (!token) {
                throw new Error("JWT token not found.");
            }

            if (!data.role) {
                throw new Error("User role not found.");
            }

            localStorage.setItem("token", token);
            localStorage.setItem("userId", data.id);
            localStorage.setItem("userRole", data.role);
            localStorage.setItem("userName", data.fullName);
            localStorage.setItem("userEmail", data.email);

            setIsLoggedIn(true);
            setShowHomePage(false);
            setShowCertificates(false);
            setShowLogin(false);

            setLoginData({
                email: "",
                password: ""
            });

            alert("Login successful!");

        } catch (error) {

            alert("Login failed: " + error.message);

        } finally {

            setLoading(false);

        }

    };

    // REGISTRATION
    const handleRegister = async (e) => {

        e.preventDefault();
        setLoading(true);

        try {

            const response = await fetch(
                "http://localhost:8082/api/users/register",
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        ...registerData,
                        role: role
                    })
                }
            );

            const responseText = await response.text();

            let data = {};

            try {
                data = responseText ? JSON.parse(responseText) : {};
            } catch {
                data = { message: responseText };
            }

            if (!response.ok) {
                throw new Error(
                    data.message ||
                    data.error ||
                    responseText ||
                    "Registration failed"
                );
            }

            alert("Registration successful! Please login.");

            setShowRegister(false);
            setShowLogin(true);

            setLoginData({
                email: registerData.email,
                password: ""
            });

            setRegisterData({
                fullName: "",
                email: "",
                password: ""
            });

        } catch (error) {

            alert("Registration failed: " + error.message);

        } finally {

            setLoading(false);

        }

    };

    // LOGOUT
    const handleLogout = () => {

        localStorage.removeItem("token");
        localStorage.removeItem("userId");
        localStorage.removeItem("userRole");
        localStorage.removeItem("userName");
        localStorage.removeItem("userEmail");

        setIsLoggedIn(false);
        setShowHomePage(false);
        setShowCertificates(false);

        alert("Logged out successfully!");

    };

    // CERTIFICATE PAGE
    if (isLoggedIn && showCertificates) {

        return (
            <div style={{
                minHeight: "100vh",
                background: "#f5f7ff"
            }}>

                <button
                    onClick={() => setShowCertificates(false)}
                    style={{
                        margin: "20px",
                        padding: "12px 20px",
                        background: "#4169e1",
                        color: "white",
                        border: "none",
                        borderRadius: "8px",
                        cursor: "pointer",
                        fontWeight: "bold"
                    }}
                >
                    ← Back to Dashboard
                </button>

                <Certificate />

            </div>
        );

    }

    // DASHBOARD NAVIGATION
    if (isLoggedIn && !showHomePage) {

        if (userRole === "STUDENT") {

            return (
                <StudentDashboard
                    onShowCertificates={() => setShowCertificates(true)}
                />
            );

        }

        if (userRole === "MENTOR") {

            return (
                <MentorDashboard
                    onBackToHome={() => setShowHomePage(true)}
                />
            );

        }

        if (userRole === "ADMIN") {

            return (
                <AdminDashboard
                    onBackToHome={() => setShowHomePage(true)}
                />
            );

        }

    }

    // HOME PAGE
    return (

        <div style={{
            fontFamily: "Arial, sans-serif",
            color: "#25234a",
            background: "#ffffff"
        }}>

            {/* NAVIGATION */}
            <nav style={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                padding: "18px 7%",
                background: "#ffffff",
                boxShadow: "0 3px 15px rgba(0,0,0,0.06)",
                flexWrap: "wrap",
                gap: "15px"
            }}>

                <h2 style={{
                    color: "#4169e1",
                    margin: 0,
                    fontSize: "27px"
                }}>
                    🎓 SkillBridge
                </h2>

                <div style={{
                    display: "flex",
                    alignItems: "center",
                    gap: "20px",
                    flexWrap: "wrap"
                }}>

                    <a href="#home">Home</a>
                    <a href="#courses">Courses</a>
                    <a href="#about">About</a>
                    <a href="#contact">Contact</a>

                    {isLoggedIn && (
                        <button
                            style={styles.button}
                            onClick={handleLogout}
                        >
                            Logout
                        </button>
                    )}

                    <button
                        style={{
                            ...styles.button,
                            background: "white",
                            color: "#4169e1",
                            border: "1px solid #4169e1"
                        }}
                        onClick={openLogin}
                    >
                        Login
                    </button>

                    <button
                        style={styles.button}
                        onClick={() => openRegister("STUDENT")}
                    >
                        Get Started
                    </button>

                </div>

            </nav>

            {/* HERO SECTION */}
            <section
                id="home"
                style={{
                    display: "flex",
                    justifyContent: "space-between",
                    alignItems: "center",
                    padding: "85px 8%",
                    background: "linear-gradient(120deg,#eef3ff,#ffffff)",
                    flexWrap: "wrap",
                    gap: "40px"
                }}
            >

                <div style={{ maxWidth: "570px" }}>

                    <p style={{
                        color: "#4169e1",
                        letterSpacing: "3px",
                        fontWeight: "bold"
                    }}>
                        LEARN. CONNECT. GROW.
                    </p>

                    <h1 style={{
                        fontSize: "clamp(36px,5vw,55px)",
                        lineHeight: "1.2",
                        color: "#25234a"
                    }}>
                        Build Your Skills.
                        <br />

                        <span style={{ color: "#4169e1" }}>
                            Shape Your Future.
                        </span>
                    </h1>

                    <p style={{
                        color: "#64748b",
                        lineHeight: "1.9",
                        fontSize: "16px"
                    }}>
                        Discover new opportunities, learn from expert
                        mentors and develop the skills you need to
                        achieve your career goals.
                    </p>

                    <div style={{
                        display: "flex",
                        gap: "12px",
                        flexWrap: "wrap",
                        marginTop: "25px"
                    }}>

                        <button
                            style={styles.button}
                            onClick={() => document.getElementById("courses")?.scrollIntoView({
                                behavior: "smooth"
                            })}
                        >
                            Explore Courses →
                        </button>

                        <button
                            style={{
                                ...styles.button,
                                background: "white",
                                color: "#4169e1",
                                border: "1px solid #4169e1"
                            }}
                            onClick={() => openRegister("MENTOR")}
                        >
                            Become a Mentor
                        </button>

                    </div>

                    {/* STATISTICS */}
                    <div style={{
                        display: "flex",
                        gap: "45px",
                        flexWrap: "wrap",
                        marginTop: "45px"
                    }}>

                        <div>
                            <h2 style={{ color: "#4169e1" }}>500+</h2>
                            <p>Students</p>
                        </div>

                        <div>
                            <h2 style={{ color: "#4169e1" }}>
                                {courses.length}+
                            </h2>
                            <p>Courses</p>
                        </div>

                        <div>
                            <h2 style={{ color: "#4169e1" }}>50+</h2>
                            <p>Mentors</p>
                        </div>

                    </div>

                </div>

                {/* HERO CARD */}
                <div style={{
                    background: "white",
                    padding: "45px",
                    borderRadius: "22px",
                    textAlign: "center",
                    minWidth: "250px",
                    maxWidth: "350px",
                    flex: "1",
                    boxShadow: "0 15px 40px rgba(65,105,225,0.12)"
                }}>

                    <div style={{ fontSize: "65px" }}>
                        📚
                    </div>

                    <h2>Learn Something New</h2>

                    <p style={{ color: "#64748b" }}>
                        Your journey to success starts here.
                    </p>

                    <h3>Learning Progress</h3>

                    <progress
                        value="85"
                        max="100"
                        style={{ width: "100%", height: "12px" }}
                    />

                    <p style={{ color: "#4169e1", fontWeight: "bold" }}>
                        85% Completed 🎓
                    </p>

                </div>

            </section>

            {/* DATABASE COURSES */}
            <section
                id="courses"
                style={{
                    padding: "75px 7%",
                    background: "#ffffff"
                }}
            >

                <div style={{
                    textAlign: "center",
                    marginBottom: "40px"
                }}>

                    <p style={{
                        color: "#4169e1",
                        letterSpacing: "2px",
                        fontWeight: "bold"
                    }}>
                        LEARN NEW SKILLS
                    </p>

                    <h2 style={{ fontSize: "32px" }}>
                        Explore Popular Courses
                    </h2>

                    <p style={{ color: "#64748b" }}>
                        Learn from industry experts and build your future.
                    </p>

                </div>

                {coursesLoading && (
                    <p style={{ textAlign: "center", color: "#4169e1" }}>
                        Loading courses from SkillBridge...
                    </p>
                )}

                {!coursesLoading && coursesError && (
                    <p style={{
                        textAlign: "center",
                        color: "red"
                    }}>
                        {coursesError} Please check whether the backend is running.
                    </p>
                )}

                {!coursesLoading && !coursesError && courses.length === 0 && (
                    <p style={{ textAlign: "center", color: "#64748b" }}>
                        No courses available at the moment.
                    </p>
                )}

                {!coursesLoading && !coursesError && courses.length > 0 && (

                    <div style={{
                        display: "grid",
                        gridTemplateColumns: "repeat(auto-fit,minmax(240px,1fr))",
                        gap: "25px"
                    }}>

                        {courses.map((course) => (

                            <div
                                key={course.id}
                                style={{
                                    padding: "28px",
                                    borderRadius: "15px",
                                    background: "#f8faff",
                                    border: "1px solid #e5eaf5",
                                    boxShadow: "0 5px 15px rgba(0,0,0,0.04)"
                                }}
                            >

                                <div style={{ fontSize: "42px" }}>
                                    {getCourseIcon(course)}
                                </div>

                                <h3>{course.title}</h3>

                                <p style={{
                                    color: "#64748b",
                                    lineHeight: "1.7"
                                }}>
                                    {course.description}
                                </p>

                                <p style={{
                                    color: "#4169e1",
                                    fontWeight: "bold"
                                }}>
                                    {course.level} · {course.duration}
                                </p>

                                <p style={{
                                    color: "#64748b",
                                    fontSize: "13px"
                                }}>
                                    Category: {course.category}
                                </p>

                                <p style={{
                                    color: "#64748b",
                                    fontSize: "13px"
                                }}>
                                    Mentor: {course.mentor?.fullName || "Not assigned"}
                                </p>

                                <button
                                    style={styles.button}
                                    onClick={() => openRegister("STUDENT")}
                                >
                                    Join SkillBridge →
                                </button>

                            </div>

                        ))}

                    </div>

                )}

            </section>

            {/* ABOUT */}
            <section
                id="about"
                style={{
                    padding: "70px 8%",
                    textAlign: "center",
                    background: "#eef3ff"
                }}
            >

                <h2 style={{ fontSize: "32px" }}>
                    About SkillBridge
                </h2>

                <p style={{
                    maxWidth: "750px",
                    margin: "20px auto",
                    lineHeight: "1.9",
                    color: "#64748b"
                }}>
                    SkillBridge is a smart learning and mentorship
                    platform that connects students with mentors.
                    Students can explore courses, access lessons,
                    enroll in learning programs and test their
                    knowledge through quizzes. Mentors can create
                    courses and guide learners on their learning journey.
                </p>

                <button
                    style={styles.button}
                    onClick={() => openRegister("STUDENT")}
                >
                    Join SkillBridge
                </button>

            </section>

            {/* CONTACT */}
            <section
                id="contact"
                style={{
                    padding: "50px 8%",
                    textAlign: "center"
                }}
            >

                <h2>Start Your Learning Journey Today!</h2>

                <p style={{ color: "#64748b" }}>
                    Connect, learn and grow with SkillBridge.
                </p>

                <button
                    style={styles.button}
                    onClick={() => openRegister("STUDENT")}
                >
                    Create Your Account
                </button>

            </section>

            {/* FOOTER */}
            <footer style={{
                background: "#25234a",
                color: "white",
                textAlign: "center",
                padding: "25px"
            }}>

                <h2>🎓 SkillBridge</h2>

                <p>Learn. Connect. Grow.</p>

                <p style={{ color: "#cbd5e1" }}>
                    © 2026 SkillBridge. All Rights Reserved.
                </p>

            </footer>

            {/* LOGIN MODAL */}
            {showLogin && (

                <div style={styles.overlay}>

                    <div style={styles.modal}>

                        <button
                            style={styles.close}
                            onClick={() => setShowLogin(false)}
                        >
                            ×
                        </button>

                        <h2 style={{
                            textAlign: "center",
                            color: "#4169e1"
                        }}>
                            Welcome Back!
                        </h2>

                        <p style={{ textAlign: "center" }}>
                            Login to your SkillBridge account
                        </p>

                        <form onSubmit={handleLogin}>

                            <input
                                style={styles.input}
                                type="email"
                                placeholder="Email Address"
                                required
                                value={loginData.email}
                                onChange={(e) =>
                                    setLoginData({
                                        ...loginData,
                                        email: e.target.value
                                    })
                                }
                            />

                            <input
                                style={styles.input}
                                type="password"
                                placeholder="Password"
                                required
                                value={loginData.password}
                                onChange={(e) =>
                                    setLoginData({
                                        ...loginData,
                                        password: e.target.value
                                    })
                                }
                            />

                            <button
                                type="submit"
                                style={{ ...styles.button, width: "100%" }}
                                disabled={loading}
                            >
                                {loading ? "Please wait..." : "Login"}
                            </button>

                        </form>

                        <p style={{ textAlign: "center" }}>
                            Don't have an account?{" "}

                            <span
                                onClick={() => openRegister("STUDENT")}
                                style={{
                                    color: "#4169e1",
                                    cursor: "pointer"
                                }}
                            >
                                Register
                            </span>
                        </p>

                    </div>

                </div>

            )}

            {/* REGISTRATION MODAL */}
            {showRegister && (

                <div style={styles.overlay}>

                    <div style={styles.modal}>

                        <button
                            style={styles.close}
                            onClick={() => setShowRegister(false)}
                        >
                            ×
                        </button>

                        <h2 style={{
                            textAlign: "center",
                            color: "#4169e1"
                        }}>
                            Create Account
                        </h2>

                        <p style={{ textAlign: "center" }}>
                            Join the SkillBridge community
                        </p>

                        <form onSubmit={handleRegister}>

                            <input
                                style={styles.input}
                                type="text"
                                placeholder="Full Name"
                                required
                                value={registerData.fullName}
                                onChange={(e) =>
                                    setRegisterData({
                                        ...registerData,
                                        fullName: e.target.value
                                    })
                                }
                            />

                            <input
                                style={styles.input}
                                type="email"
                                placeholder="Email Address"
                                required
                                value={registerData.email}
                                onChange={(e) =>
                                    setRegisterData({
                                        ...registerData,
                                        email: e.target.value
                                    })
                                }
                            />

                            <input
                                style={styles.input}
                                type="password"
                                placeholder="Password"
                                required
                                minLength="6"
                                value={registerData.password}
                                onChange={(e) =>
                                    setRegisterData({
                                        ...registerData,
                                        password: e.target.value
                                    })
                                }
                            />

                            <label>Select Your Role</label>

                            <select
                                style={styles.input}
                                value={role}
                                onChange={(e) => setRole(e.target.value)}
                            >
                                <option value="STUDENT">Student</option>
                                <option value="MENTOR">Mentor</option>
                            </select>

                            <button
                                type="submit"
                                style={{ ...styles.button, width: "100%" }}
                                disabled={loading}
                            >
                                {loading ? "Please wait..." : "Register"}
                            </button>

                        </form>

                        <p style={{ textAlign: "center" }}>
                            Already have an account?{" "}

                            <span
                                onClick={openLogin}
                                style={{
                                    color: "#4169e1",
                                    cursor: "pointer"
                                }}
                            >
                                Login
                            </span>
                        </p>

                    </div>

                </div>

            )}

        </div>

    );

}

export default App;