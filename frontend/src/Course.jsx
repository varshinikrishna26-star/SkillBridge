import { useEffect, useState } from "react";
import CourseReviews from "./CourseReviews";

function Course() {
  const [courses, setCourses] = useState([]);
  const [ratings, setRatings] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    fetchCourses();
  }, []);

  const fetchCourses = async () => {
    try {
      const token = localStorage.getItem("token");

      const response = await fetch(
        "http://localhost:8082/api/courses",
        {
          method: "GET",
          headers: {
            Authorization: "Bearer " + token,
            "Content-Type": "application/json",
          },
        }
      );

      if (!response.ok) {
        throw new Error("Unable to load courses.");
      }

      const data = await response.json();

      const courseList = Array.isArray(data)
        ? data
        : data.content || [];

      setCourses(courseList);

      // Fetch average rating for each course
      const ratingData = {};

      await Promise.all(
        courseList.map(async (course) => {
          try {
            const ratingResponse = await fetch(
              "http://localhost:8082/api/reviews/course/" +
                course.id +
                "/average",
              {
                method: "GET",
                headers: {
                  Authorization: "Bearer " + token,
                },
              }
            );

            if (ratingResponse.ok) {
              const average = await ratingResponse.json();
              ratingData[course.id] = Number(average) || 0;
            } else {
              ratingData[course.id] = 0;
            }
          } catch (err) {
            console.error("Rating fetch failed:", err);
            ratingData[course.id] = 0;
          }
        })
      );

      setRatings(ratingData);

    } catch (err) {
      console.error("Course loading error:", err);
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  // Enroll in a course
  const enrollCourse = async (courseId) => {
    try {
      const token = localStorage.getItem("token");

      const response = await fetch(
        "http://localhost:8082/api/enrollments/courses/" +
          courseId,
        {
          method: "POST",
          headers: {
            Authorization: "Bearer " + token,
            "Content-Type": "application/json",
          },
        }
      );

      if (!response.ok) {
        const message = await response.text();
        throw new Error(message || "Enrollment failed.");
      }

      alert("Successfully enrolled in the course!");

    } catch (err) {
      alert(err.message);
    }
  };

  // Display five stars
  const displayStars = (rating) => {
    return [1, 2, 3, 4, 5].map((star) => (
      <span
        key={star}
        style={{
          color:
            star <= Math.round(rating)
              ? "#f5a623"
              : "#d3d3d3",
          fontSize: "22px",
        }}
      >
        ★
      </span>
    ));
  };

  if (loading) {
    return <h2>Loading courses...</h2>;
  }

  if (error) {
    return <p>{error}</p>;
  }

  return (
    <div style={{ padding: "30px" }}>

      <h1
        style={{
          color: "#4169e1",
          textAlign: "center",
        }}
      >
        Available Courses
      </h1>

      <div className="course-container">

        {courses.length === 0 ? (
          <p>No courses available yet.</p>
        ) : (
          courses.map((course) => {
            const rating = ratings[course.id] || 0;

            return (
              <div
                className="course-card"
                key={course.id}
              >

                <h2>{course.title}</h2>

                <p>{course.description}</p>

                <div style={{ margin: "12px 0" }}>
                  <strong>Course Rating: </strong>

                  {displayStars(rating)}

                  <span style={{ marginLeft: "8px" }}>
                    {rating > 0
                      ? rating.toFixed(1) + " / 5"
                      : "No ratings yet"}
                  </span>
                </div>

                <button
                  onClick={() => enrollCourse(course.id)}
                >
                  Enroll Now
                </button>

                <CourseReviews
                  courseId={course.id}
                />

              </div>
            );
          })
        )}

      </div>
    </div>
  );
}

export default Course;