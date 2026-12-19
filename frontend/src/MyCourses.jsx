import { useEffect, useState } from "react";

function MyCourses({ onViewLessons }) {
const [courses, setCourses] = useState([]);
const [loading, setLoading] = useState(true);
const [error, setError] = useState("");

useEffect(() => {
fetchMyCourses();
}, []);

const fetchMyCourses = async () => {
try {
setLoading(true);
setError("");

  const token = localStorage.getItem("token");

  if (!token) {
    throw new Error("Please login again.");
  }

  const headers = {
    Authorization: `Bearer ${token}`,
    "Content-Type": "application/json",
  };

  // Fetch enrolled courses
  const response = await fetch(
    "http://localhost:8082/api/enrollments/my-courses",
    { headers }
  );

  if (!response.ok) {
    throw new Error("Unable to load your enrolled courses.");
  }

  const data = await response.json();

  const enrolledCourses = Array.isArray(data)
    ? data
    : data.content || [];

  // Fetch student's completed lesson records
  const progressResponse = await fetch(
    "http://localhost:8082/api/progress/my-progress",
    { headers }
  );

  if (!progressResponse.ok) {
    throw new Error("Unable to load learning progress.");
  }

  const progressData = await progressResponse.json();

  // Calculate progress separately for every course
  const updatedCourses = await Promise.all(
    enrolledCourses.map(async (item) => {
      const course = item.course || item;

      const lessonResponse = await fetch(
        `http://localhost:8082/api/lessons/course/${course.id}`,
        { headers }
      );

      if (!lessonResponse.ok) {
        throw new Error(
          `Unable to load lessons for ${course.title}.`
        );
      }

      const lessons = await lessonResponse.json();

      const lessonList = Array.isArray(lessons)
        ? lessons
        : lessons.content || [];

      const totalLessons = lessonList.length;

      const completedCount = lessonList.filter((lesson) =>
        progressData.some(
          (progress) =>
            String(progress.lessonId) === String(lesson.id) &&
            progress.status === "COMPLETED"
        )
      ).length;

      const percentage =
        totalLessons === 0
          ? 0
          : Math.round(
              (completedCount / totalLessons) * 100
            );

      return {
        ...course,
        totalLessons,
        completedCount,
        percentage,
      };
    })
  );

  setCourses(updatedCourses);

} catch (err) {
  setError(err.message);
} finally {
  setLoading(false);
}

};

if (loading) {
return <h2>Loading your courses...</h2>;
}

if (error) {
return (
<div>
<h3 style={{ color: "red" }}>{error}</h3>
<button onClick={fetchMyCourses}>Retry</button>
</div>
);
}

return (
<div style={{ padding: "30px" }}>
<h1 style={{ color: "#4169e1", textAlign: "center" }}>
My Enrolled Courses 📚
</h1>

  <div className="course-container">
    {courses.length === 0 ? (
      <h3>You haven't enrolled in any courses yet.</h3>
    ) : (
      courses.map((course) => (
        <div
          className="course-card"
          key={course.id}
          style={{
            background: "white",
            padding: "25px",
            borderRadius: "12px",
            margin: "15px",
            boxShadow: "0 3px 10px rgba(0,0,0,0.1)",
          }}
        >
          <h2>{course.title || "Course"}</h2>

          <p>
            {course.description ||
              "Continue your learning journey."}
          </p>

          <h3>Learning Progress 📊</h3>

          <h2 style={{ color: "#16a085" }}>
            {course.percentage}%
          </h2>

          <div
            style={{
              width: "100%",
              height: "15px",
              background: "#dfe6e9",
              borderRadius: "20px",
              overflow: "hidden",
            }}
          >
            <div
              style={{
                width: `${course.percentage}%`,
                height: "100%",
                background: "#16a085",
                transition: "width 0.5s ease",
              }}
            />
          </div>

          <p>
            Completed {course.completedCount} out of{" "}
            {course.totalLessons} lessons
          </p>

          <button
            onClick={() => onViewLessons(course)}
            style={{
              padding: "10px 20px",
              background: "#4169e1",
              color: "white",
              border: "none",
              borderRadius: "6px",
              cursor: "pointer",
            }}
          >
            View Lessons →
          </button>
        </div>
      ))
    )}
  </div>
</div>

);
}

export default MyCourses;