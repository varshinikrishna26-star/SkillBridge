import { useEffect, useState } from "react";
import Course from "./Course.jsx";
import MyCourses from "./MyCourses.jsx";
import Lessons from "./Lessons.jsx";
import Quiz from "./Quiz.jsx";

function StudentDashboard({ onShowCertificates }) {

  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [activeSection, setActiveSection] = useState("dashboard");
  const [selectedCourse, setSelectedCourse] = useState(null);

  useEffect(() => {
    fetchDashboard();
  }, []);

  const fetchDashboard = async () => {
    try {
      setLoading(true);
      setError("");

      const token = localStorage.getItem("token");

      if (!token) {
        throw new Error("Student login token not found. Please log in again.");
      }

      const response = await fetch(
        "http://localhost:8082/api/dashboard/student",
        {
          method: "GET",
          headers: {
            Authorization: "Bearer " + token,
            "Content-Type": "application/json",
          },
        }
      );

      if (!response.ok) {
        throw new Error(
          "Unable to load dashboard. HTTP Status: " + response.status
        );
      }

      const data = await response.json();
      setDashboard(data);

    } catch (err) {
      setError(err.message);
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

    window.location.href = "/";
  };

  // BUTTON STYLE
  const buttonStyle = {
    padding: "12px 25px",
    background: "#4169e1",
    color: "white",
    border: "none",
    borderRadius: "8px",
    margin: "10px",
    cursor: "pointer",
    fontSize: "15px",
  };

  const completionPercentage = Math.min(
    100,
    Math.max(
      0,
      Number(dashboard?.courseCompletionPercentage) || 0
    )
  );

  return (
    <div
      style={{
        padding: "30px",
        background: "#f4f6ff",
        minHeight: "100vh",
      }}
    >

      {/* DASHBOARD SECTION */}
      {activeSection === "dashboard" && (
        <>
          {loading ? (
            <h2>Loading Student Dashboard...</h2>
          ) : error ? (
            <>
              <h3 style={{ color: "red" }}>{error}</h3>

              <button style={buttonStyle} onClick={fetchDashboard}>
                Retry
              </button>
            </>
          ) : dashboard ? (
            <>
              <h1 style={{ color: "#4169e1" }}>
                Student Dashboard 🎓
              </h1>

              <h2>Welcome, {dashboard.studentName}!</h2>

              <div className="dashboard-container">

                <div className="dashboard-card">
                  <h3>Enrolled Courses</h3>
                  <h2>{dashboard.enrolledCourses}</h2>
                </div>

                <div className="dashboard-card">
                  <h3>Completed Lessons</h3>
                  <h2>{dashboard.completedLessons}</h2>
                </div>

                <div className="dashboard-card">
                  <h3>Total Quiz Attempts</h3>
                  <h2>{dashboard.totalQuizAttempts}</h2>
                </div>

                <div className="dashboard-card">
                  <h3>Passed Quizzes</h3>
                  <h2>{dashboard.passedQuizzes}</h2>
                </div>

                <div className="dashboard-card">
                  <h3>Failed Quizzes</h3>
                  <h2>{dashboard.failedQuizzes}</h2>
                </div>

                <div className="dashboard-card">
                  <h3>Quiz Pass Percentage</h3>
                  <h2>{dashboard.quizPassPercentage}%</h2>
                </div>

                {/* COURSE COMPLETION */}
                <div
                  className="dashboard-card"
                  style={{
                    gridColumn: "1 / -1",
                    padding: "25px",
                  }}
                >
                  <h3>Overall Course Completion 📊</h3>

                  <h2 style={{ color: "#16a085" }}>
                    {completionPercentage.toFixed(2)}%
                  </h2>

                  <div
                    style={{
                      width: "100%",
                      height: "18px",
                      background: "#dfe6e9",
                      borderRadius: "20px",
                      overflow: "hidden",
                      marginTop: "15px",
                    }}
                  >
                    <div
                      style={{
                        width: completionPercentage + "%",
                        height: "100%",
                        background: "#16a085",
                        borderRadius: "20px",
                        transition: "width 0.5s ease",
                      }}
                    />
                  </div>

                  <p>
                    You have completed {completionPercentage}% of your
                    enrolled course lessons.
                  </p>
                </div>

              </div>
            </>
          ) : (
            <h3>No dashboard data available.</h3>
          )}

          {/* NAVIGATION BUTTONS */}

          <button
            style={buttonStyle}
            onClick={() => setActiveSection("courses")}
          >
            Explore Courses →
          </button>

          <button
            style={buttonStyle}
            onClick={() => setActiveSection("myCourses")}
          >
            My Enrolled Courses 📚
          </button>

          <button
            style={{ ...buttonStyle, background: "#8e44ad" }}
            onClick={() => setActiveSection("quizzes")}
          >
            Quiz Management 📝
          </button>

          {/* MY CERTIFICATES BUTTON */}
          <button
            style={{
              ...buttonStyle,
              background: "#16a085",
            }}
            onClick={() => {
              if (onShowCertificates) {
                onShowCertificates();
              }
            }}
          >
            🏆 My Certificates
          </button>

          <button
            style={{ ...buttonStyle, background: "#e74c3c" }}
            onClick={handleLogout}
          >
            Logout
          </button>

        </>
      )}

      {/* AVAILABLE COURSES */}
      {activeSection === "courses" && (
        <>
          <button
            style={buttonStyle}
            onClick={() => setActiveSection("dashboard")}
          >
            ← Back to Dashboard
          </button>

          <Course />
        </>
      )}

      {/* MY ENROLLED COURSES */}
      {activeSection === "myCourses" && (
        <>
          <button
            style={buttonStyle}
            onClick={() => setActiveSection("dashboard")}
          >
            ← Back to Dashboard
          </button>

          <MyCourses
            onViewLessons={(course) => {
              setSelectedCourse(course);
              setActiveSection("lessons");
            }}
          />
        </>
      )}

      {/* LESSONS SECTION */}
      {activeSection === "lessons" && selectedCourse && (
        <>
          <button
            style={buttonStyle}
            onClick={() => setActiveSection("myCourses")}
          >
            ← Back to My Courses
          </button>

          <Lessons
            courseId={selectedCourse.id}
            courseTitle={selectedCourse.title}
          />
        </>
      )}

      {/* QUIZ SECTION */}
      {activeSection === "quizzes" && (
        <>
          <button
            style={buttonStyle}
            onClick={() => setActiveSection("dashboard")}
          >
            ← Back to Dashboard
          </button>

          <Quiz />
        </>
      )}

    </div>
  );
}

export default StudentDashboard;