import { useEffect, useState } from "react";

function CourseReviews({ courseId }) {
const [reviews, setReviews] = useState([]);
const [rating, setRating] = useState(5);
const [comment, setComment] = useState("");
const [loading, setLoading] = useState(true);
const [message, setMessage] = useState("");

const token = localStorage.getItem("token");

const fetchReviews = async () => {
try {
const response = await fetch(
"http://localhost:8082/api/reviews/course/${courseId}",
{
headers: {
Authorization: "Bearer ${token}",
},
}
);

  if (!response.ok) {
    throw new Error("Unable to load reviews.");
  }

  const data = await response.json();
  setReviews(Array.isArray(data) ? data : []);
} catch (error) {
  setMessage(error.message);
} finally {
  setLoading(false);
}

};

useEffect(() => {
if (courseId) {
fetchReviews();
}
}, [courseId]);

const submitReview = async (event) => {
event.preventDefault();
setMessage("");

try {
  const response = await fetch(
    `http://localhost:8082/api/reviews/course/${courseId}`,
    {
      method: "POST",
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        rating: Number(rating),
        comment: comment,
      }),
    }
  );

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || "Unable to submit review.");
  }

  setMessage("Review submitted successfully!");
  setComment("");
  setRating(5);
  await fetchReviews();
} catch (error) {
  setMessage(error.message);
}

};

return (
<div style={{ marginTop: "25px", padding: "20px", border: "1px solid #ddd", borderRadius: "10px" }}>
<h2>Course Reviews</h2>

  <form onSubmit={submitReview}>
    <label>Give Your Rating:</label>

    <select
      value={rating}
      onChange={(event) => setRating(event.target.value)}
      style={{ display: "block", margin: "10px 0", padding: "8px" }}
    >
      {[5, 4, 3, 2, 1].map((number) => (
        <option key={number} value={number}>
          {number} Star{number > 1 ? "s" : ""}
        </option>
      ))}
    </select>

    <textarea
      placeholder="Write your review..."
      value={comment}
      onChange={(event) => setComment(event.target.value)}
      required
      rows="4"
      style={{ width: "100%", padding: "10px", marginBottom: "10px" }}
    />

    <button type="submit">Submit Review</button>
  </form>

  {message && <p>{message}</p>}

  <hr />

  <h3>Student Feedback</h3>

  {loading ? (
    <p>Loading reviews...</p>
  ) : reviews.length === 0 ? (
    <p>No reviews yet. Be the first to review!</p>
  ) : (
    reviews.map((review) => (
      <div
        key={review.id}
        style={{
          padding: "12px",
          margin: "10px 0",
          backgroundColor: "#f5f7ff",
          borderRadius: "8px",
        }}
      >
        <strong>{review.studentName || "Student"}</strong>
        <p style={{ color: "#f0a500" }}>
          {"★".repeat(review.rating)}
          {"☆".repeat(5 - review.rating)}
        </p>
        <p>{review.comment}</p>
      </div>
    ))
  )}
</div>

);
}

export default CourseReviews;