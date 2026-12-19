import React, { useEffect, useState } from "react";
import MentorCourses from "./MentorCourses";

function MentorDashboard({ onBackToHome }) {

const [dashboard, setDashboard] = useState(null);
const [error, setError] = useState("");

useEffect(() => {

    const fetchDashboard = async () => {

        try {

            const token = localStorage.getItem("token");

            const response = await fetch(
                "http://localhost:8082/api/dashboard/mentor",
                {
                    method: "GET",
                    headers: {
                        Authorization: `Bearer ${token}`,
                        "Content-Type": "application/json"
                    }
                }
            );

            if (!response.ok) {
                throw new Error("Failed to load mentor dashboard");
            }

            const data = await response.json();
            setDashboard(data);

        } catch (err) {

            console.error("Dashboard error:", err);
            setError(err.message);

        }

    };

    fetchDashboard();

}, []);

if (error) {
    return <p>{error}</p>;
}

if (!dashboard) {
    return <p>Loading mentor dashboard...</p>;
}

return (

    <div className="mentor-dashboard" style={{ padding: "25px" }}>

        <div style={{
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            marginBottom: "20px",
            flexWrap: "wrap",
            gap: "10px"
        }}>

            <h2>Mentor Dashboard</h2>

            <button
                onClick={onBackToHome}
                style={{
                    padding: "10px 18px",
                    backgroundColor: "#2563eb",
                    color: "white",
                    border: "none",
                    borderRadius: "8px",
                    cursor: "pointer"
                }}
            >
                🏠 Back to SkillBridge
            </button>

        </div>

        <h3>
            Welcome, {dashboard.mentorName || "Mentor"}!
        </h3>

        <div className="dashboard-stats">

            <div className="stat-card">
                <h4>Total Courses</h4>
                <p>{dashboard.totalCourses ?? 0}</p>
            </div>

            <div className="stat-card">
                <h4>Total Students</h4>
                <p>{dashboard.totalEnrolledStudents ?? 0}</p>
            </div>

            <div className="stat-card">
                <h4>Total Lessons</h4>
                <p>{dashboard.totalLessons ?? 0}</p>
            </div>

            <div className="stat-card">
                <h4>Total Quizzes</h4>
                <p>{dashboard.totalQuizzes ?? 0}</p>
            </div>

        </div>

        <MentorCourses />

    </div>

);

}

export default MentorDashboard;