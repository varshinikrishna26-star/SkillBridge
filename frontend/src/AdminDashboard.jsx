import React, { useEffect, useState } from "react";

function AdminDashboard({ onBackToHome }) {
  const API = "http://localhost:8082";

  const [dashboard, setDashboard] = useState(null);
  const [users, setUsers] = useState([]);
  const [courses, setCourses] = useState([]);

  const [loading, setLoading] = useState(true);
  const [usersLoading, setUsersLoading] = useState(true);
  const [coursesLoading, setCoursesLoading] = useState(true);

  const [error, setError] = useState("");
  const [usersError, setUsersError] = useState("");
  const [coursesError, setCoursesError] = useState("");
  const [courseMessage, setCourseMessage] = useState("");

  const [selectedRole, setSelectedRole] = useState("ALL");

  const [showCourseForm, setShowCourseForm] = useState(false);
  const [editingCourseId, setEditingCourseId] = useState(null);
  const [savingCourse, setSavingCourse] = useState(false);

  const [courseForm, setCourseForm] = useState({
    title: "",
    description: "",
    category: "",
    level: "Beginner",
    duration: "",
    mentorId: "",
  });

  // GET JWT TOKEN
  const getToken = () => {
    return localStorage.getItem("token");
  };

  // CORRECT AUTHORIZATION HEADERS
  const getHeaders = () => {
    const token = getToken();

    if (!token) {
      throw new Error("Login session expired. Please login again.");
    }

    return {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    };
  };

  // COMMON API ERROR HANDLER
  const getErrorMessage = async (response) => {
    const responseText = await response.text();

    if (response.status === 401 || response.status === 403) {
      return `Access denied (${response.status}). Please check your login role and JWT authorization.`;
    }

    if (!response.ok) {
      return responseText || `Request failed (${response.status})`;
    }

    return "";
  };

  // INITIAL LOAD
  useEffect(() => {
    fetchDashboard();
    fetchUsers();
    fetchCourses();
  }, []);

  // FETCH ADMIN DASHBOARD STATISTICS
  const fetchDashboard = async () => {
    setLoading(true);
    setError("");

    try {
      const response = await fetch(`${API}/api/dashboard/admin`, {
        method: "GET",
        headers: getHeaders(),
      });

      if (!response.ok) {
        throw new Error(await getErrorMessage(response));
      }

      const data = await response.json();
      setDashboard(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  // FETCH ALL USERS
  const fetchUsers = async () => {
    setUsersLoading(true);
    setUsersError("");

    try {
      const response = await fetch(`${API}/api/users/admin/all`, {
        method: "GET",
        headers: getHeaders(),
      });

      if (!response.ok) {
        throw new Error(await getErrorMessage(response));
      }

      const data = await response.json();
      setUsers(Array.isArray(data) ? data : []);
    } catch (err) {
      setUsersError(err.message);
    } finally {
      setUsersLoading(false);
    }
  };

  // FETCH ALL COURSES
  const fetchCourses = async () => {
    setCoursesLoading(true);
    setCoursesError("");

    try {
      const response = await fetch(`${API}/api/courses`, {
        method: "GET",
        headers: getHeaders(),
      });

      if (!response.ok) {
        throw new Error(await getErrorMessage(response));
      }

      const data = await response.json();
      setCourses(Array.isArray(data) ? data : []);
    } catch (err) {
      setCoursesError(err.message);
    } finally {
      setCoursesLoading(false);
    }
  };

  // RESET COURSE FORM
  const resetCourseForm = () => {
    setCourseForm({
      title: "",
      description: "",
      category: "",
      level: "Beginner",
      duration: "",
      mentorId: "",
    });

    setEditingCourseId(null);
    setShowCourseForm(false);
  };

  // OPEN ADD COURSE FORM
  const openAddCourseForm = () => {
    setCourseMessage("");

    setCourseForm({
      title: "",
      description: "",
      category: "",
      level: "Beginner",
      duration: "",
      mentorId: "",
    });

    setEditingCourseId(null);
    setShowCourseForm(true);
  };

  // OPEN EDIT COURSE FORM
  const openEditCourseForm = (course) => {
    setCourseMessage("");

    const assignedMentorId =
      course.mentor?.id ??
      course.mentorId ??
      "";

    setCourseForm({
      title: course.title || "",
      description: course.description || "",
      category: course.category || "",
      level: course.level || "Beginner",
      duration: course.duration || "",
      mentorId: assignedMentorId
        ? String(assignedMentorId)
        : "",
    });

    setEditingCourseId(course.id);
    setShowCourseForm(true);
  };

  // HANDLE COURSE FORM INPUT
  const handleCourseChange = (e) => {
    const { name, value } = e.target;

    setCourseForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  // ADD OR UPDATE COURSE
  const handleCourseSubmit = async (e) => {
    e.preventDefault();
    setCourseMessage("");

    if (!courseForm.mentorId) {
      setCourseMessage("Please select a mentor.");
      return;
    }

    setSavingCourse(true);

    try {
      const mentorId = courseForm.mentorId;

      const courseData = {
        title: courseForm.title,
        description: courseForm.description,
        category: courseForm.category,
        level: courseForm.level,
        duration: courseForm.duration,
      };

      let url;
      let method;

      if (editingCourseId !== null) {
        url = `${API}/api/courses/admin/${editingCourseId}?mentorId=${mentorId}`;
        method = "PUT";
      } else {
        url = `${API}/api/courses/admin?mentorId=${mentorId}`;
        method = "POST";
      }

      const response = await fetch(url, {
        method,
        headers: getHeaders(),
        body: JSON.stringify(courseData),
      });

      if (!response.ok) {
        throw new Error(await getErrorMessage(response));
      }

      setCourseMessage(
        editingCourseId !== null
          ? "Course updated successfully!"
          : "Course added successfully!"
      );

      resetCourseForm();

      await fetchCourses();
      await fetchDashboard();
    } catch (err) {
      setCourseMessage(err.message);
    } finally {
      setSavingCourse(false);
    }
  };

  // DASHBOARD STATISTICS
  const cards = [
    {
      title: "Total Users",
      value: dashboard?.totalUsers ?? 0,
      icon: "👥",
      color: "#6366f1",
    },
    {
      title: "Total Students",
      value: dashboard?.totalStudents ?? 0,
      icon: "🎓",
      color: "#0ea5e9",
    },
    {
      title: "Total Mentors",
      value: dashboard?.totalMentors ?? 0,
      icon: "👨‍🏫",
      color: "#10b981",
    },
    {
      title: "Total Courses",
      value: dashboard?.totalCourses ?? 0,
      icon: "📚",
      color: "#f59e0b",
    },
    {
      title: "Total Enrollments",
      value: dashboard?.totalEnrollments ?? 0,
      icon: "📝",
      color: "#ec4899",
    },
    {
      title: "Total Quizzes",
      value: dashboard?.totalQuizzes ?? 0,
      icon: "📋",
      color: "#8b5cf6",
    },
  ];

  // FILTER USERS
  const filteredUsers =
    selectedRole === "ALL"
      ? users
      : users.filter((user) => user.role === selectedRole);

  // GET MENTORS
  const mentors = users.filter(
    (user) => user.role === "MENTOR"
  );

  // LOADING SCREEN
  if (loading) {
    return (
      <h2 style={styles.loading}>
        Loading Admin Dashboard...
      </h2>
    );
  }

  // DASHBOARD ERROR
  if (error) {
    return (
      <div style={styles.errorPage}>
        <h2>Unable to load Admin Dashboard</h2>
        <p>{error}</p>

        <button
          style={styles.refreshButton}
          onClick={fetchDashboard}
        >
          Try Again
        </button>

        <button
          style={styles.backButton}
          onClick={onBackToHome}
        >
          Back to SkillBridge
        </button>
      </div>
    );
  }

  return (
    <div style={styles.container}>

      {/* HEADER */}
      <header style={styles.header}>
        <div>
          <h1 style={styles.heading}>
            Admin Dashboard
          </h1>

          <p style={styles.subtitle}>
            Welcome, SkillBridge Admin!
          </p>
        </div>

        <div style={styles.buttonGroup}>
          <button
            style={styles.backButton}
            onClick={onBackToHome}
          >
            ← Back to SkillBridge
          </button>

          <button
            style={styles.refreshButton}
            onClick={() => {
              fetchDashboard();
              fetchUsers();
              fetchCourses();
            }}
          >
            ↻ Refresh
          </button>
        </div>
      </header>

      {/* DASHBOARD STATISTICS */}
      <div style={styles.grid}>
        {cards.map((card) => (
          <div
            key={card.title}
            style={{
              ...styles.card,
              borderTop: `5px solid ${card.color}`,
            }}
          >
            <div style={styles.cardTop}>
              <span style={styles.icon}>
                {card.icon}
              </span>

              <span
                style={{
                  ...styles.badge,
                  color: card.color,
                }}
              >
                Overview
              </span>
            </div>

            <h2 style={styles.number}>
              {card.value}
            </h2>

            <p style={styles.cardTitle}>
              {card.title}
            </p>
          </div>
        ))}
      </div>

      {/* USER MANAGEMENT */}
      <section style={styles.section}>
        <div style={styles.usersHeader}>
          <div>
            <h2 style={styles.sectionHeading}>
              👥 User Management
            </h2>

            <p style={styles.subtitle}>
              View all registered students, mentors and administrators.
            </p>
          </div>

          <button
            style={styles.refreshUsersButton}
            onClick={fetchUsers}
          >
            ↻ Refresh Users
          </button>
        </div>

        {/* ROLE FILTERS */}
        <div style={styles.filterGroup}>
          {["ALL", "STUDENT", "MENTOR", "ADMIN"].map(
            (role) => (
              <button
                key={role}
                onClick={() => setSelectedRole(role)}
                style={{
                  ...styles.filterButton,
                  background:
                    selectedRole === role
                      ? "#4f46e5"
                      : "#e2e8f0",
                  color:
                    selectedRole === role
                      ? "white"
                      : "#334155",
                }}
              >
                {role === "ALL" ? "All Users" : role}
              </button>
            )
          )}
        </div>

        {usersLoading ? (
          <p style={styles.message}>
            Loading users...
          </p>
        ) : usersError ? (
          <div style={styles.errorMessage}>
            <p>{usersError}</p>
            <button onClick={fetchUsers}>
              Try Again
            </button>
          </div>
        ) : filteredUsers.length === 0 ? (
          <p style={styles.message}>
            No users found.
          </p>
        ) : (
          <div style={styles.tableContainer}>
            <table style={styles.table}>
              <thead>
                <tr>
                  <th style={styles.th}>User ID</th>
                  <th style={styles.th}>Full Name</th>
                  <th style={styles.th}>Email</th>
                  <th style={styles.th}>Role</th>
                  <th style={styles.th}>Created At</th>
                </tr>
              </thead>

              <tbody>
                {filteredUsers.map((user) => (
                  <tr key={user.id}>
                    <td style={styles.td}>
                      {user.id}
                    </td>

                    <td style={styles.td}>
                      {user.fullName}
                    </td>

                    <td style={styles.td}>
                      {user.email}
                    </td>

                    <td style={styles.td}>
                      <span
                        style={{
                          ...styles.roleBadge,
                          background:
                            user.role === "ADMIN"
                              ? "#ede9fe"
                              : user.role === "MENTOR"
                              ? "#d1fae5"
                              : "#dbeafe",
                          color:
                            user.role === "ADMIN"
                              ? "#6d28d9"
                              : user.role === "MENTOR"
                              ? "#047857"
                              : "#1d4ed8",
                        }}
                      >
                        {user.role}
                      </span>
                    </td>

                    <td style={styles.td}>
                      {user.createdAt
                        ? new Date(
                            user.createdAt
                          ).toLocaleDateString()
                        : "-"}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {!usersLoading && !usersError && (
          <p style={styles.userCount}>
            Showing {filteredUsers.length} user(s)
          </p>
        )}
      </section>

      {/* COURSE MANAGEMENT */}
      <section style={styles.section}>
        <div style={styles.usersHeader}>
          <div>
            <h2 style={styles.sectionHeading}>
              📚 Course Management
            </h2>

            <p style={styles.subtitle}>
              Manage courses and assign mentors.
            </p>
          </div>

          <div style={styles.buttonGroup}>
            <button
              style={styles.refreshUsersButton}
              onClick={fetchCourses}
            >
              ↻ Refresh Courses
            </button>

            <button
              style={styles.addCourseButton}
              onClick={openAddCourseForm}
            >
              + Add New Course
            </button>
          </div>
        </div>

        {/* COURSE FORM */}
        {showCourseForm && (
          <form
            style={styles.courseForm}
            onSubmit={handleCourseSubmit}
          >
            <h3 style={styles.formHeading}>
              {editingCourseId !== null
                ? "✏️ Edit Course"
                : "➕ Add New Course"}
            </h3>

            <label style={styles.label}>
              Course Title
            </label>

            <input
              style={styles.input}
              type="text"
              name="title"
              value={courseForm.title}
              onChange={handleCourseChange}
              placeholder="Enter course title"
              required
            />

            <label style={styles.label}>
              Description
            </label>

            <textarea
              style={styles.textarea}
              name="description"
              value={courseForm.description}
              onChange={handleCourseChange}
              placeholder="Enter course description"
              rows="4"
              required
            />

            <label style={styles.label}>
              Category
            </label>

            <input
              style={styles.input}
              type="text"
              name="category"
              value={courseForm.category}
              onChange={handleCourseChange}
              placeholder="Example: Programming"
              required
            />

            <label style={styles.label}>
              Level
            </label>

            <select
              style={styles.input}
              name="level"
              value={courseForm.level}
              onChange={handleCourseChange}
            >
              <option value="Beginner">Beginner</option>
              <option value="Intermediate">Intermediate</option>
              <option value="Advanced">Advanced</option>
            </select>

            <label style={styles.label}>
              Duration
            </label>

            <input
              style={styles.input}
              type="text"
              name="duration"
              value={courseForm.duration}
              onChange={handleCourseChange}
              placeholder="Example: 6 Weeks"
              required
            />

            <label style={styles.label}>
              Assign Mentor
            </label>

            <select
              style={styles.input}
              name="mentorId"
              value={courseForm.mentorId}
              onChange={handleCourseChange}
              required
            >
              <option value="">
                Select a mentor
              </option>

              {mentors.map((mentor) => (
                <option
                  key={mentor.id}
                  value={mentor.id}
                >
                  {mentor.fullName} ({mentor.email})
                </option>
              ))}
            </select>

            {mentors.length === 0 && (
              <p style={styles.errorMessage}>
                No mentors available. Register a mentor first.
              </p>
            )}

            <div style={styles.formButtons}>
              <button
                type="submit"
                style={styles.saveButton}
                disabled={
                  savingCourse || mentors.length === 0
                }
              >
                {savingCourse
                  ? "Saving..."
                  : editingCourseId !== null
                  ? "Update Course"
                  : "Save Course"}
              </button>

              <button
                type="button"
                style={styles.cancelButton}
                onClick={resetCourseForm}
              >
                Cancel
              </button>
            </div>
          </form>
        )}

        {courseMessage && (
          <p style={styles.courseMessage}>
            {courseMessage}
          </p>
        )}

        {/* COURSE TABLE */}
        {coursesLoading ? (
          <p style={styles.message}>
            Loading courses...
          </p>
        ) : coursesError ? (
          <div style={styles.errorMessage}>
            <p>{coursesError}</p>
            <button onClick={fetchCourses}>
              Try Again
            </button>
          </div>
        ) : courses.length === 0 ? (
          <p style={styles.message}>
            No courses available.
          </p>
        ) : (
          <div style={styles.tableContainer}>
            <table style={styles.table}>
              <thead>
                <tr>
                  <th style={styles.th}>Course ID</th>
                  <th style={styles.th}>Course Title</th>
                  <th style={styles.th}>Category</th>
                  <th style={styles.th}>Level</th>
                  <th style={styles.th}>Duration</th>
                  <th style={styles.th}>Assigned Mentor</th>
                  <th style={styles.th}>Action</th>
                </tr>
              </thead>

              <tbody>
                {courses.map((course) => (
                  <tr key={course.id}>
                    <td style={styles.td}>
                      {course.id}
                    </td>

                    <td style={styles.td}>
                      {course.title}
                    </td>

                    <td style={styles.td}>
                      {course.category}
                    </td>

                    <td style={styles.td}>
                      {course.level}
                    </td>

                    <td style={styles.td}>
                      {course.duration}
                    </td>

                    <td style={styles.td}>
                      {course.mentor?.fullName ||
                        course.mentorName ||
                        course.mentor?.email ||
                        "-"}
                    </td>

                    <td style={styles.td}>
                      <button
                        style={styles.editButton}
                        onClick={() =>
                          openEditCourseForm(course)
                        }
                      >
                        ✏️ Edit
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {!coursesLoading && !coursesError && (
          <p style={styles.userCount}>
            Showing {courses.length} course(s)
          </p>
        )}
      </section>

      {/* FOOTER */}
      <footer style={styles.footer}>
        SkillBridge – Smart Learning & Mentorship Platform
      </footer>
    </div>
  );
}

// DASHBOARD STYLES
const styles = {
  loading: {
    textAlign: "center",
    padding: "40px",
  },

  errorPage: {
    textAlign: "center",
    color: "red",
    padding: "30px",
  },

  container: {
    minHeight: "100vh",
    padding: "35px",
    background: "#f1f5f9",
    fontFamily: "Arial, sans-serif",
  },

  header: {
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
    flexWrap: "wrap",
    gap: "15px",
    marginBottom: "35px",
  },

  heading: {
    color: "#172554",
    fontSize: "32px",
    margin: 0,
  },

  subtitle: {
    color: "#64748b",
    fontSize: "15px",
  },

  buttonGroup: {
    display: "flex",
    gap: "12px",
    flexWrap: "wrap",
  },

  backButton: {
    padding: "12px 20px",
    background: "#0f172a",
    color: "white",
    border: "none",
    borderRadius: "8px",
    cursor: "pointer",
    margin: "5px",
  },

  refreshButton: {
    padding: "12px 22px",
    background: "#4f46e5",
    color: "white",
    border: "none",
    borderRadius: "8px",
    cursor: "pointer",
  },

  grid: {
    display: "grid",
    gridTemplateColumns: "repeat(auto-fit, minmax(230px, 1fr))",
    gap: "22px",
  },

  card: {
    background: "white",
    padding: "25px",
    borderRadius: "14px",
    boxShadow: "0 4px 12px rgba(0,0,0,0.06)",
  },

  cardTop: {
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
  },

  icon: {
    fontSize: "32px",
  },

  badge: {
    fontSize: "12px",
    fontWeight: "bold",
  },

  number: {
    fontSize: "36px",
    color: "#172554",
    margin: "20px 0 5px",
  },

  cardTitle: {
    color: "#64748b",
    fontSize: "16px",
    margin: 0,
  },

  section: {
    background: "white",
    marginTop: "35px",
    padding: "25px",
    borderRadius: "14px",
    boxShadow: "0 4px 12px rgba(0,0,0,0.06)",
  },

  usersHeader: {
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
    flexWrap: "wrap",
    gap: "15px",
  },

  sectionHeading: {
    color: "#172554",
    fontSize: "24px",
    margin: "0 0 10px",
  },

  refreshUsersButton: {
    padding: "11px 18px",
    background: "#0ea5e9",
    color: "white",
    border: "none",
    borderRadius: "8px",
    cursor: "pointer",
  },

  addCourseButton: {
    padding: "11px 18px",
    background: "#10b981",
    color: "white",
    border: "none",
    borderRadius: "8px",
    cursor: "pointer",
    fontWeight: "bold",
  },

  filterGroup: {
    display: "flex",
    gap: "10px",
    flexWrap: "wrap",
    margin: "25px 0",
  },

  filterButton: {
    padding: "10px 18px",
    border: "none",
    borderRadius: "8px",
    cursor: "pointer",
    fontWeight: "bold",
  },

  tableContainer: {
    width: "100%",
    overflowX: "auto",
  },

  table: {
    width: "100%",
    borderCollapse: "collapse",
    minWidth: "750px",
  },

  th: {
    background: "#eef2ff",
    color: "#172554",
    padding: "15px",
    textAlign: "left",
    borderBottom: "2px solid #cbd5e1",
  },

  td: {
    padding: "15px",
    borderBottom: "1px solid #e2e8f0",
    color: "#334155",
  },

  roleBadge: {
    padding: "6px 12px",
    borderRadius: "20px",
    fontSize: "12px",
    fontWeight: "bold",
  },

  message: {
    textAlign: "center",
    padding: "25px",
    color: "#64748b",
  },

  errorMessage: {
    textAlign: "center",
    padding: "20px",
    color: "red",
  },

  userCount: {
    color: "#64748b",
    marginTop: "15px",
    fontSize: "14px",
  },

  courseForm: {
    background: "#f8fafc",
    padding: "25px",
    borderRadius: "12px",
    marginTop: "25px",
    border: "1px solid #e2e8f0",
    maxWidth: "750px",
  },

  formHeading: {
    color: "#172554",
    marginTop: 0,
    marginBottom: "20px",
  },

  label: {
    display: "block",
    color: "#334155",
    fontWeight: "bold",
    marginBottom: "8px",
    marginTop: "15px",
  },

  input: {
    width: "100%",
    boxSizing: "border-box",
    padding: "12px",
    border: "1px solid #cbd5e1",
    borderRadius: "8px",
    fontSize: "15px",
    background: "white",
  },

  textarea: {
    width: "100%",
    boxSizing: "border-box",
    padding: "12px",
    border: "1px solid #cbd5e1",
    borderRadius: "8px",
    fontSize: "15px",
    resize: "vertical",
    fontFamily: "Arial, sans-serif",
  },

  formButtons: {
    display: "flex",
    gap: "12px",
    marginTop: "22px",
    flexWrap: "wrap",
  },

  saveButton: {
    padding: "12px 22px",
    background: "#4f46e5",
    color: "white",
    border: "none",
    borderRadius: "8px",
    cursor: "pointer",
  },

  cancelButton: {
    padding: "12px 22px",
    background: "#64748b",
    color: "white",
    border: "none",
    borderRadius: "8px",
    cursor: "pointer",
  },

  editButton: {
    padding: "8px 14px",
    background: "#f59e0b",
    color: "white",
    border: "none",
    borderRadius: "7px",
    cursor: "pointer",
  },

  courseMessage: {
    marginTop: "15px",
    color: "#047857",
    fontWeight: "bold",
  },

  footer: {
    textAlign: "center",
    color: "#64748b",
    marginTop: "50px",
  },
};

export default AdminDashboard;