import { useEffect, useState } from "react";

function Lessons({ courseId, courseTitle }) {
const [lessons, setLessons] = useState([]);
const [progress, setProgress] = useState([]);
const [loading, setLoading] = useState(true);
const [error, setError] = useState("");
const [message, setMessage] = useState("");

useEffect(() => {
loadData();
}, [courseId]);

const getHeaders = () => {
const token = localStorage.getItem("token");

if (!token) {
  throw new Error("Please login again.");
}

return {
  Authorization: `Bearer ${token}`,
  "Content-Type": "application/json",
};

};

const loadData = async () => {
try {
setLoading(true);
setError("");

  const headers = getHeaders();

  const [lessonResponse, progressResponse] = await Promise.all([
    fetch(
      `http://localhost:8082/api/lessons/course/${courseId}`,
      { headers }
    ),
    fetch(
      "http://localhost:8082/api/progress/my-progress",
      { headers }
    ),
  ]);

  if (!lessonResponse.ok || !progressResponse.ok) {
    throw new Error("Unable to load lessons or progress.");
  }

  const lessonData = await lessonResponse.json();
  const progressData = await progressResponse.json();

  setLessons(
    Array.isArray(lessonData)
      ? lessonData
      : lessonData.content || []
  );

  setProgress(Array.isArray(progressData) ? progressData : []);

} catch (err) {
  setError(err.message);
} finally {
  setLoading(false);
}

};

const getLessonStatus = (lessonId) => {
const record = progress.find(
(item) => String(item.lessonId) === String(lessonId)
);

return record?.status || "NOT_STARTED";

};

// START LESSON
const handleStartLesson = async (lessonId) => {
try {
setMessage("");

  const response = await fetch(
    `http://localhost:8082/api/progress/start/${lessonId}`,
    {
      method: "POST",
      headers: getHeaders(),
    }
  );

  if (!response.ok) {
    throw new Error("Unable to start lesson.");
  }

  setMessage("Lesson started successfully! 🚀");

  await loadData();

} catch (err) {
  setMessage(err.message);
}

};

// COMPLETE LESSON
const handleCompleteLesson = async (lessonId) => {
try {
setMessage("");

  const response = await fetch(
    `http://localhost:8082/api/progress/complete/${lessonId}`,
    {
      method: "PUT",
      headers: getHeaders(),
    }
  );

  if (!response.ok) {
    throw new Error("Unable to complete lesson.");
  }

  setMessage("Lesson completed successfully! 🎉");

  await loadData();

} catch (err) {
  setMessage(err.message);
}

};

if (loading) {
return <h2>Loading lessons...</h2>;
}

if (error) {
return <h3 style={{ color: "red" }}>{error}</h3>;
}

return (
<div style={{ padding: "30px" }}>

  <h1 style={{ color: "#4169e1" }}>
    {courseTitle} - Lessons 📚
  </h1>

  {message && (
    <h3 style={{ color: "green" }}>
      {message}
    </h3>
  )}

  {lessons.length === 0 ? (
    <h3>No lessons available for this course.</h3>
  ) : (
    lessons.map((lesson) => {

      const status = getLessonStatus(lesson.id);

      return (
        <div
          key={lesson.id}
          style={{
            background: "white",
            padding: "25px",
            margin: "20px 0",
            borderRadius: "12px",
            boxShadow: "0 3px 10px rgba(0,0,0,0.1)",
          }}
        >

          <h2>{lesson.title}</h2>

          <p>
            <strong>Lesson Order:</strong>{" "}
            {lesson.lessonOrder}
          </p>

          <p>
            <strong>Duration:</strong>{" "}
            {lesson.duration} minutes
          </p>

          <p>
            <strong>Content:</strong>
          </p>

          <p>{lesson.content}</p>

          <h3>
            Status:{" "}
            <span
              style={{
                color:
                  status === "COMPLETED"
                    ? "#27ae60"
                    : status === "IN_PROGRESS"
                    ? "#e67e22"
                    : "#7f8c8d",
              }}
            >
              {status.replace("_", " ")}
            </span>
          </h3>

          {status === "NOT_STARTED" && (
            <button
              onClick={() => handleStartLesson(lesson.id)}
              style={{
                padding: "10px 20px",
                background: "#4169e1",
                color: "white",
                border: "none",
                borderRadius: "6px",
                cursor: "pointer",
              }}
            >
              Start Lesson 🚀
            </button>
          )}

          {status === "IN_PROGRESS" && (
            <button
              onClick={() => handleCompleteLesson(lesson.id)}
              style={{
                padding: "10px 20px",
                background: "#16a085",
                color: "white",
                border: "none",
                borderRadius: "6px",
                cursor: "pointer",
              }}
            >
              Mark as Completed ✓
            </button>
          )}

          {status === "COMPLETED" && (
            <button
              disabled
              style={{
                padding: "10px 20px",
                background: "#27ae60",
                color: "white",
                border: "none",
                borderRadius: "6px",
              }}
            >
              ✓ Completed
            </button>
          )}

        </div>
      );
    })
  )}

</div>

);
}

export default Lessons;