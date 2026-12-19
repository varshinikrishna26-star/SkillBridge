import { useEffect, useState } from "react";

const API = "http://localhost:8082/api";

function MentorCourses() {

const [courses, setCourses] = useState([]);
const [loading, setLoading] = useState(true);
const [error, setError] = useState("");
const [message, setMessage] = useState("");

const [activeForm, setActiveForm] = useState("");

const [selectedCourse, setSelectedCourse] = useState("");
const [selectedQuiz, setSelectedQuiz] = useState("");

const [lessons, setLessons] = useState([]);

const [courseForm, setCourseForm] = useState({
    title: "",
    description: "",
    category: "",
    level: "",
    duration: ""
});

const [lessonForm, setLessonForm] = useState({
    title: "",
    content: "",
    duration: "",
    lessonOrder: 1
});

const [quizForm, setQuizForm] = useState({
    title: "",
    description: "",
    totalMarks: 10,
    passingMarks: 5,
    timeLimit: 30
});

const [questionForm, setQuestionForm] = useState({
    questionText: "",
    optionA: "",
    optionB: "",
    optionC: "",
    optionD: "",
    correctOption: "A",
    marks: 1
});

// Common API request function

const apiRequest = async (url, options = {}) => {

    const token = localStorage.getItem("token");

    if (!token) {
        throw new Error("Login session expired. Please log in again.");
    }

    const response = await fetch(`${API}${url}`, {
        ...options,
        headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
            ...options.headers
        }
    });

    const text = await response.text();

    let data = null;

    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        data = text;
    }

    if (!response.ok) {

        const errorMessage =
            typeof data === "string"
                ? data
                : data?.message || data?.error || "Request failed.";

        throw new Error(errorMessage);
    }

    return data;

};

// Fetch mentor courses

const fetchMyCourses = async () => {

    try {

        setError("");

        const data = await apiRequest("/courses/my-courses");

        setCourses(Array.isArray(data) ? data : []);

    } catch (err) {

        setError(err.message);

    } finally {

        setLoading(false);

    }

};

useEffect(() => {
    fetchMyCourses();
}, []);

// Create course

const handleCreateCourse = async (e) => {

    e.preventDefault();

    try {

        setMessage("");

        await apiRequest("/courses", {
            method: "POST",
            body: JSON.stringify(courseForm)
        });

        setMessage("Course created successfully!");

        setCourseForm({
            title: "",
            description: "",
            category: "",
            level: "",
            duration: ""
        });

        setActiveForm("");

        await fetchMyCourses();

    } catch (err) {

        setMessage(err.message);

    }

};

// Fetch lessons

const fetchLessons = async (courseId) => {

    try {

        const data = await apiRequest(
            `/lessons/course/${courseId}`
        );

        setLessons(Array.isArray(data) ? data : []);

    } catch (err) {

        setMessage(err.message);

    }

};

// Create lesson

const handleCreateLesson = async (e) => {

    e.preventDefault();

    if (!selectedCourse) {
        setMessage("Please select a course.");
        return;
    }

    try {

        await apiRequest(
            `/lessons/course/${selectedCourse}`,
            {
                method: "POST",
                body: JSON.stringify(lessonForm)
            }
        );

        setMessage("Lesson created successfully!");

        setLessonForm({
            title: "",
            content: "",
            duration: "",
            lessonOrder: 1
        });

        await fetchLessons(selectedCourse);

    } catch (err) {

        setMessage(err.message);

    }

};

// Create quiz

const handleCreateQuiz = async (e) => {

    e.preventDefault();

    if (!selectedCourse) {
        setMessage("Please select a course.");
        return;
    }

    try {

        const data = await apiRequest(
            `/quizzes/course/${selectedCourse}`,
            {
                method: "POST",
                body: JSON.stringify({
                    ...quizForm,
                    totalMarks: Number(quizForm.totalMarks),
                    passingMarks: Number(quizForm.passingMarks),
                    timeLimit: Number(quizForm.timeLimit)
                })
            }
        );

        setSelectedQuiz(String(data.id));

        setMessage(
            `Quiz created successfully! Quiz ID: ${data.id}. Now add questions below.`
        );

        setQuizForm({
            title: "",
            description: "",
            totalMarks: 10,
            passingMarks: 5,
            timeLimit: 30
        });

    } catch (err) {

        setMessage(err.message);

    }

};

// Add quiz question

const handleAddQuestion = async (e) => {

    e.preventDefault();

    if (!selectedQuiz) {
        setMessage("Please create a quiz first.");
        return;
    }

    try {

        await apiRequest(
            `/quiz-questions/quiz/${selectedQuiz}`,
            {
                method: "POST",
                body: JSON.stringify({
                    ...questionForm,
                    marks: Number(questionForm.marks)
                })
            }
        );

        setMessage("Quiz question added successfully!");

        setQuestionForm({
            questionText: "",
            optionA: "",
            optionB: "",
            optionC: "",
            optionD: "",
            correctOption: "A",
            marks: 1
        });

    } catch (err) {

        setMessage(err.message);

    }

};

const inputStyle = {
    width: "100%",
    padding: "11px",
    margin: "8px 0 15px",
    border: "1px solid #ccc",
    borderRadius: "7px",
    boxSizing: "border-box"
};

const buttonStyle = {
    padding: "11px 18px",
    backgroundColor: "#4169e1",
    color: "white",
    border: "none",
    borderRadius: "7px",
    cursor: "pointer",
    margin: "5px"
};

const formStyle = {
    backgroundColor: "#f8fafc",
    padding: "22px",
    borderRadius: "12px",
    marginTop: "20px",
    marginBottom: "25px",
    border: "1px solid #e2e8f0"
};

if (loading) {
    return <h3>Loading your courses...</h3>;
}

return (

    <div style={{ padding: "20px" }}>

        <h1 style={{ color: "#4169e1" }}>
            Mentor Course Management
        </h1>

        <p>Manage your courses, lessons and quizzes.</p>

        {message && (
            <div style={{
                backgroundColor: "#e0f2fe",
                padding: "12px",
                borderRadius: "8px",
                margin: "15px 0"
            }}>
                {message}
            </div>
        )}

        {error && (
            <p style={{ color: "red" }}>{error}</p>
        )}

        {/* ACTION BUTTONS */}

        <div style={{ marginBottom: "20px" }}>

            <button
                style={buttonStyle}
                onClick={() => {
                    setActiveForm(
                        activeForm === "course" ? "" : "course"
                    );
                }}
            >
                ➕ Create New Course
            </button>

            <button
                style={buttonStyle}
                onClick={() => {
                    setActiveForm(
                        activeForm === "lesson" ? "" : "lesson"
                    );
                }}
            >
                📖 Add Lesson
            </button>

            <button
                style={buttonStyle}
                onClick={() => {
                    setActiveForm(
                        activeForm === "quiz" ? "" : "quiz"
                    );
                }}
            >
                📝 Create Quiz
            </button>

        </div>

        {/* CREATE COURSE FORM */}

        {activeForm === "course" && (

            <form
                style={formStyle}
                onSubmit={handleCreateCourse}
            >

                <h2>Create New Course</h2>

                <label>Course Title</label>

                <input
                    style={inputStyle}
                    required
                    value={courseForm.title}
                    onChange={(e) =>
                        setCourseForm({
                            ...courseForm,
                            title: e.target.value
                        })
                    }
                    placeholder="Enter course title"
                />

                <label>Description</label>

                <textarea
                    style={inputStyle}
                    required
                    value={courseForm.description}
                    onChange={(e) =>
                        setCourseForm({
                            ...courseForm,
                            description: e.target.value
                        })
                    }
                    placeholder="Enter course description"
                />

                <label>Category</label>

                <input
                    style={inputStyle}
                    required
                    value={courseForm.category}
                    onChange={(e) =>
                        setCourseForm({
                            ...courseForm,
                            category: e.target.value
                        })
                    }
                    placeholder="Example: Java"
                />

                <label>Level</label>

                <select
                    style={inputStyle}
                    required
                    value={courseForm.level}
                    onChange={(e) =>
                        setCourseForm({
                            ...courseForm,
                            level: e.target.value
                        })
                    }
                >
                    <option value="">Select Level</option>
                    <option value="Beginner">Beginner</option>
                    <option value="Intermediate">Intermediate</option>
                    <option value="Advanced">Advanced</option>
                </select>

                <label>Duration</label>

                <input
                    style={inputStyle}
                    required
                    value={courseForm.duration}
                    onChange={(e) =>
                        setCourseForm({
                            ...courseForm,
                            duration: e.target.value
                        })
                    }
                    placeholder="Example: 30 Hours"
                />

                <button style={buttonStyle} type="submit">
                    Save Course
                </button>

            </form>

        )}

        {/* ADD LESSON FORM */}

        {activeForm === "lesson" && (

            <form
                style={formStyle}
                onSubmit={handleCreateLesson}
            >

                <h2>Add Lesson</h2>

                <label>Select Course</label>

                <select
                    style={inputStyle}
                    required
                    value={selectedCourse}
                    onChange={(e) => {
                        setSelectedCourse(e.target.value);
                        setLessons([]);
                        if (e.target.value) {
                            fetchLessons(e.target.value);
                        }
                    }}
                >

                    <option value="">Select Course</option>

                    {courses.map((course) => (
                        <option
                            key={course.id}
                            value={course.id}
                        >
                            {course.title}
                        </option>
                    ))}

                </select>

                <label>Lesson Title</label>

                <input
                    style={inputStyle}
                    required
                    value={lessonForm.title}
                    onChange={(e) =>
                        setLessonForm({
                            ...lessonForm,
                            title: e.target.value
                        })
                    }
                    placeholder="Enter lesson title"
                />

                <label>Lesson Content</label>

                <textarea
                    style={inputStyle}
                    required
                    minLength={10}
                    rows="5"
                    value={lessonForm.content}
                    onChange={(e) =>
                        setLessonForm({
                            ...lessonForm,
                            content: e.target.value
                        })
                    }
                    placeholder="Enter lesson content (minimum 10 characters)"
                />

                <label>Duration</label>

                <input
                    style={inputStyle}
                    value={lessonForm.duration}
                    onChange={(e) =>
                        setLessonForm({
                            ...lessonForm,
                            duration: e.target.value
                        })
                    }
                    placeholder="Example: 45 Minutes"
                />

                <label>Lesson Order</label>

                <input
                    style={inputStyle}
                    type="number"
                    min="1"
                    required
                    value={lessonForm.lessonOrder}
                    onChange={(e) =>
                        setLessonForm({
                            ...lessonForm,
                            lessonOrder: Number(e.target.value)
                        })
                    }
                />

                <button style={buttonStyle} type="submit">
                    Save Lesson
                </button>

                {lessons.length > 0 && (
                    <div>
                        <h3>Existing Lessons</h3>

                        {lessons.map((lesson) => (
                            <p key={lesson.id}>
                                {lesson.title}
                            </p>
                        ))}
                    </div>
                )}

            </form>

        )}

        {/* CREATE QUIZ FORM */}

        {activeForm === "quiz" && (

            <div style={formStyle}>

                <form onSubmit={handleCreateQuiz}>

                    <h2>Create Quiz</h2>

                    <label>Select Course</label>

                    <select
                        style={inputStyle}
                        required
                        value={selectedCourse}
                        onChange={(e) => {
                            setSelectedCourse(e.target.value);
                            setSelectedQuiz("");
                        }}
                    >

                        <option value="">Select Course</option>

                        {courses.map((course) => (
                            <option
                                key={course.id}
                                value={course.id}
                            >
                                {course.title}
                            </option>
                        ))}

                    </select>

                    <label>Quiz Title</label>

                    <input
                        style={inputStyle}
                        required
                        value={quizForm.title}
                        onChange={(e) =>
                            setQuizForm({
                                ...quizForm,
                                title: e.target.value
                            })
                        }
                        placeholder="Enter quiz title"
                    />

                    <label>Description</label>

                    <textarea
                        style={inputStyle}
                        required
                        value={quizForm.description}
                        onChange={(e) =>
                            setQuizForm({
                                ...quizForm,
                                description: e.target.value
                            })
                        }
                        placeholder="Enter quiz description"
                    />

                    <label>Total Marks</label>

                    <input
                        style={inputStyle}
                        type="number"
                        min="1"
                        required
                        value={quizForm.totalMarks}
                        onChange={(e) =>
                            setQuizForm({
                                ...quizForm,
                                totalMarks: e.target.value
                            })
                        }
                    />

                    <label>Passing Marks</label>

                    <input
                        style={inputStyle}
                        type="number"
                        min="0"
                        required
                        value={quizForm.passingMarks}
                        onChange={(e) =>
                            setQuizForm({
                                ...quizForm,
                                passingMarks: e.target.value
                            })
                        }
                    />

                    <label>Time Limit (Minutes)</label>

                    <input
                        style={inputStyle}
                        type="number"
                        min="1"
                        required
                        value={quizForm.timeLimit}
                        onChange={(e) =>
                            setQuizForm({
                                ...quizForm,
                                timeLimit: e.target.value
                            })
                        }
                    />

                    <button style={buttonStyle} type="submit">
                        Create Quiz
                    </button>

                </form>

                {/* ADD QUESTIONS */}

                {selectedQuiz && (

                    <form
                        onSubmit={handleAddQuestion}
                        style={{
                            marginTop: "25px",
                            borderTop: "1px solid #ccc",
                            paddingTop: "20px"
                        }}
                    >

                        <h2>Add Quiz Questions</h2>

                        <p>
                            Quiz ID: {selectedQuiz}
                        </p>

                        <label>Question</label>

                        <textarea
                            style={inputStyle}
                            required
                            value={questionForm.questionText}
                            onChange={(e) =>
                                setQuestionForm({
                                    ...questionForm,
                                    questionText: e.target.value
                                })
                            }
                            placeholder="Enter your question"
                        />

                        {["A", "B", "C", "D"].map((option) => (

                            <div key={option}>

                                <label>Option {option}</label>

                                <input
                                    style={inputStyle}
                                    required
                                    value={questionForm[`option${option}`]}
                                    onChange={(e) =>
                                        setQuestionForm({
                                            ...questionForm,
                                            [`option${option}`]: e.target.value
                                        })
                                    }
                                    placeholder={`Enter option ${option}`}
                                />

                            </div>

                        ))}

                        <label>Correct Option</label>

                        <select
                            style={inputStyle}
                            value={questionForm.correctOption}
                            onChange={(e) =>
                                setQuestionForm({
                                    ...questionForm,
                                    correctOption: e.target.value
                                })
                            }
                        >
                            <option value="A">Option A</option>
                            <option value="B">Option B</option>
                            <option value="C">Option C</option>
                            <option value="D">Option D</option>
                        </select>

                        <label>Marks</label>

                        <input
                            style={inputStyle}
                            type="number"
                            min="1"
                            required
                            value={questionForm.marks}
                            onChange={(e) =>
                                setQuestionForm({
                                    ...questionForm,
                                    marks: e.target.value
                                })
                            }
                        />

                        <button style={buttonStyle} type="submit">
                            Add Question
                        </button>

                    </form>

                )}

            </div>

        )}

        {/* MY COURSES */}

        <h2 style={{ color: "#4169e1", marginTop: "35px" }}>
            My Courses
        </h2>

        {courses.length === 0 ? (

            <p>You haven't created any courses yet.</p>

        ) : (

            <div className="course-container">

                {courses.map((course) => (

                    <div
                        className="course-card"
                        key={course.id}
                        style={{
                            padding: "20px",
                            margin: "15px 0",
                            borderRadius: "12px",
                            border: "1px solid #ddd"
                        }}
                    >

                        <h2>{course.title}</h2>

                        <p>{course.description}</p>

                        <p>
                            <strong>Category:</strong> {course.category}
                        </p>

                        <p>
                            <strong>Level:</strong> {course.level}
                        </p>

                        <p>
                            <strong>Duration:</strong> {course.duration}
                        </p>

                        <p>
                            <strong>Course ID:</strong> {course.id}
                        </p>

                    </div>

                ))}

            </div>

        )}

    </div>

);

}

export default MentorCourses;