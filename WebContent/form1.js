document.addEventListener("DOMContentLoaded", () => {
    // Dynamically get app context path
    const basePath = "/" + window.location.pathname.split("/")[1];

    // Add Student
    document.getElementById("studentForm").onsubmit = async (e) => {
        e.preventDefault();
        const name = document.getElementById("studentName").value;
        const email = document.getElementById("studentEmail").value;

        await postData(`${basePath}/students`, {
            fullName: name,
            email: email,
            registeredCourseIds: [],
        });

        fetchStudents();
    };

    // Add Course
    document.getElementById("courseForm").onsubmit = async (e) => {
        e.preventDefault();
        const name = document.getElementById("courseName").value;
        const instructor = document.getElementById("courseInstructor").value;

        await postData(`${basePath}/courses`, { name, instructor });
        fetchCourses();
    };

    // Record Attendance
    document.getElementById("attendanceForm").onsubmit = async (e) => {
        e.preventDefault();
        const studentId = parseInt(
            document.getElementById("attendanceStudent").value
        );
        const courseId = parseInt(
            document.getElementById("attendanceCourse").value
        );
        const date = document.getElementById("attendanceDate").value;
        const present =
            document.getElementById("attendancePresent").value === "true";

        await postData(`${basePath}/attendance`, {
            studentId,
            courseId,
            date,
            present,
        });
        fetchAttendance();
    };

    // Initial fetches
    fetchStudents();
    fetchCourses();
    fetchAttendance();
});

// Generic POST using text()
async function postData(url = "", data = {}) {
    try {
        const response = await fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(data),
        });
        const result = await response.text(); // use text() since servlets return toString()
        console.log(result);
        return result;
    } catch (err) {
        console.error("Error:", err);
    }
}

// Generic GET using text()
async function fetchData(url = "") {
    const response = await fetch(url);
    return await response.text(); // use text() instead of json()
}

// Populate a <ul> list with comma-separated toString() results
function populateList(listId, data) {
    const list = document.getElementById(listId);
    list.innerHTML = "";
    if (!data) return;
    // split by comma for List.toString() format
    const items = data.split(", ");
    items.forEach((item) => {
        const li = document.createElement("li");
        li.textContent = item;
        list.appendChild(li);
    });
}

// Fetch all students
async function fetchStudents() {
    const students = await fetchData("StudentAttendanceSystem/students");
    populateList("studentList", students);
}

// Fetch all courses
async function fetchCourses() {
    const courses = await fetchData(`${basePath}/courses`);
    populateList("courseList", courses);
}

// Fetch all attendance
async function fetchAttendance() {
    const attendance = await fetchData(`${basePath}/attendance`);
    populateList("attendanceList", attendance);
}
