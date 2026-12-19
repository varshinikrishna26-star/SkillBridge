import { useEffect, useState } from "react";

function Quiz() {
const [quizzes, setQuizzes] = useState([]);
const [questions, setQuestions] = useState([]);
const [selectedQuiz, setSelectedQuiz] = useState(null);
const [answers, setAnswers] = useState({});
const [result, setResult] = useState(null);
const [loading, setLoading] = useState(true);
const [submitting, setSubmitting] = useState(false);
const [error, setError] = useState("");

const token = localStorage.getItem("token");

const buttonStyle = {
padding: "10px 20px",
background: "#4169e1",
color: "white",
border: "none",
borderRadius: "7px",
cursor: "pointer",
margin: "5px",
};

useEffect(() => {
fetchQuizzes();
}, []);

// FETCH ALL QUIZZES
const fetchQuizzes = async () => {
try {
setLoading(true);
setError("");

  const response = await fetch(
    "http://localhost:8082/api/quizzes",
    {
      headers: {
        Authorization: "Bearer " + token,
        "Content-Type": "application/json",
      },
    }
  );

  if (!response.ok) {
    throw new Error("Unable to fetch quizzes.");
  }

  const data = await response.json();
  setQuizzes(data);
} catch (err) {
  setError(err.message);
} finally {
  setLoading(false);
}

};

// START QUIZ AND FETCH STUDENT QUESTIONS
const startQuiz = async (quiz) => {
try {
setError("");
setResult(null);
setAnswers({});
setQuestions([]);

  const response = await fetch(
    "http://localhost:8082/api/quiz-questions/student/quiz/" +
      quiz.id,
    {
      headers: {
        Authorization: "Bearer " + token,
        "Content-Type": "application/json",
      },
    }
  );

  if (!response.ok) {
    throw new Error("Unable to load quiz questions.");
  }

  const data = await response.json();

  if (!data || data.length === 0) {
    throw new Error("No questions available for this quiz.");
  }

  setQuestions(data);
  setSelectedQuiz(quiz);
} catch (err) {
  setError(err.message);
}

};

// SELECT ANSWER
const handleAnswerChange = (questionId, selectedOption) => {
setAnswers((previousAnswers) => ({
...previousAnswers,
[questionId]: selectedOption,
}));
};

// SUBMIT QUIZ
const submitQuiz = async () => {
if (Object.keys(answers).length !== questions.length) {
setError("Please answer all questions before submitting.");
return;
}

try {
  setSubmitting(true);
  setError("");

  const answerList = questions.map((question) => ({
    questionId: question.id,
    selectedOption: answers[question.id],
  }));

  const requestBody = {
    quizId: selectedQuiz.id,
    answers: answerList,
  };

  const response = await fetch(
    "http://localhost:8082/api/quiz-attempts/submit",
    {
      method: "POST",
      headers: {
        Authorization: "Bearer " + token,
        "Content-Type": "application/json",
      },
      body: JSON.stringify(requestBody),
    }
  );

  if (!response.ok) {
    const message = await response.text();
    throw new Error(message || "Quiz submission failed.");
  }

  const data = await response.json();
  setResult(data);
} catch (err) {
  setError(err.message);
} finally {
  setSubmitting(false);
}

};

// LOADING
if (loading) {
return <h3>Loading quizzes...</h3>;
}

// RESULT SCREEN
if (result) {
return (
<div style={styles.container}>
<div style={styles.card}>
<h2>Quiz Result 🎉</h2>

      <h3>{result.quizTitle}</h3>

      <h1 style={{ color: "#4169e1" }}>
        {result.score} / {result.totalMarks}
      </h1>

      <h2
        style={{
          color: result.passed ? "#16a085" : "#e74c3c",
        }}
      >
        {result.passed ? "PASSED ✅" : "FAILED ❌"}
      </h2>

      <p>Attempt ID: {result.attemptId}</p>

      <p>
        Attempted At:{" "}
        {result.attemptedAt
          ? new Date(result.attemptedAt).toLocaleString()
          : "-"}
      </p>

      <button
        style={buttonStyle}
        onClick={() => {
          setResult(null);
          setSelectedQuiz(null);
          setQuestions([]);
          setAnswers({});
          fetchQuizzes();
        }}
      >
        Back to Quiz List
      </button>
    </div>
  </div>
);

}

// QUESTION SCREEN
if (selectedQuiz) {
return (
<div style={styles.container}>
<h2>{selectedQuiz.title}</h2>

    <p>
      Total Questions: {questions.length}
    </p>

    <p>
      Total Marks: {selectedQuiz.totalMarks}
    </p>

    <p>
      Time Limit: {selectedQuiz.timeLimit} minutes
    </p>

    {error && <p style={styles.error}>{error}</p>}

    {questions.map((question, index) => (
      <div key={question.id} style={styles.card}>
        <h3>
          {index + 1}. {question.questionText}
        </h3>

        <p>Marks: {question.marks}</p>

        {["A", "B", "C", "D"].map((option) => {
          const optionText = question["option" + option];

          return (
            <label
              key={option}
              style={styles.option}
            >
              <input
                type="radio"
                name={"question-" + question.id}
                value={option}
                checked={answers[question.id] === option}
                onChange={() =>
                  handleAnswerChange(question.id, option)
                }
              />

              {" " + option + ". " + optionText}
            </label>
          );
        })}
      </div>
    ))}

    <button
      style={{
        ...buttonStyle,
        background: "#16a085",
      }}
      onClick={submitQuiz}
      disabled={submitting}
    >
      {submitting ? "Submitting..." : "Submit Quiz"}
    </button>

    <button
      style={{
        ...buttonStyle,
        background: "#e74c3c",
      }}
      onClick={() => {
        setSelectedQuiz(null);
        setQuestions([]);
        setAnswers({});
        setError("");
      }}
    >
      Cancel Quiz
    </button>
  </div>
);

}

// QUIZ LIST SCREEN
return (
<div style={styles.container}>
<h2>Quiz Management 📝</h2>

  {error && <p style={styles.error}>{error}</p>}

  {quizzes.length === 0 ? (
    <p>No quizzes available yet.</p>
  ) : (
    quizzes.map((quiz) => (
      <div key={quiz.id} style={styles.card}>
        <h3>{quiz.title}</h3>

        <p>{quiz.description}</p>

        <p>
          <strong>Course:</strong> {quiz.courseTitle}
        </p>

        <p>
          <strong>Total Marks:</strong> {quiz.totalMarks}
        </p>

        <p>
          <strong>Passing Marks:</strong> {quiz.passingMarks}
        </p>

        <p>
          <strong>Time Limit:</strong> {quiz.timeLimit} minutes
        </p>

        <button
          style={buttonStyle}
          onClick={() => startQuiz(quiz)}
        >
          Start Quiz
        </button>
      </div>
    ))
  )}
</div>

);
}

const styles = {
container: {
padding: "25px",
background: "#f4f6ff",
minHeight: "100vh",
},

card: {
background: "white",
padding: "22px",
margin: "18px 0",
borderRadius: "10px",
boxShadow: "0 2px 8px rgba(0,0,0,0.1)",
},

option: {
display: "block",
padding: "12px",
margin: "8px 0",
background: "#f1f3f9",
borderRadius: "6px",
cursor: "pointer",
},

error: {
color: "#e74c3c",
fontWeight: "bold",
},
};

export default Quiz;