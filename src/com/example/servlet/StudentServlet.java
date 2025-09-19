package com.example.servlet;

import com.example.model.Student;
import com.example.storage.DataStore;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
// import java.io.PrintWriter;
import java.util.List;

@WebServlet("/students/*")
public class StudentServlet extends HttpServlet {

    private DataStore dataStore = DataStore.getInstance();

    //doGet for getting student(s)
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String pathInfo = req.getPathInfo();
            // GET /students/{id}
            if (pathInfo == null || pathInfo.equals("/")) {
                List<Student> students = dataStore.getAllStudents();
                StringBuilder sb = new StringBuilder();
                sb.append("[");
                if (students != null) {
                    for (int i = 0; i < students.size(); i++) {
                        Student s = students.get(i);
                        sb.append("{")
                        .append("\"id\":").append(s.getId()).append(",")
                        .append("\"fullName\":\"").append(escapeJson(s.getFullName())).append("\",")
                        .append("\"email\":\"").append(escapeJson(s.getEmail())).append("\"")
                        .append("}");
                        if (i < students.size() - 1) sb.append(",");
                    }
                }
                sb.append("]");
                resp.getWriter().print(sb.toString());
                return;
            }

            // GET /students/{id}
            try {
                int id = Integer.parseInt(pathInfo.substring(1));
                Student student = dataStore.getStudentById(id);
                if (student == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().print("{\"error\":\"Student not found\"}");
                    return;
                }
                String json = String.format("{\"id\":%d,\"fullName\":\"%s\",\"email\":\"%s\"}",
                        student.getId(),
                        escapeJson(student.getFullName()),
                        escapeJson(student.getEmail()));
                resp.getWriter().print(json);
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().print("{\"error\":\"Invalid student ID\"}");
            }
        } catch (Throwable t) {
            t.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().print("{\"error\":\"Internal server error\"}");
        }
    }

    //doPost for creating student
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // read form fields (matches your HTML form)
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");

        if (fullName == null || fullName.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.setContentType("text/plain");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().println("fullName and email are required");
            return;
        }

        Student student = new Student();
        student.setFullName(fullName.trim());
        student.setEmail(email.trim());
        student.setRegisteredCourseIds(new java.util.ArrayList<>());

        Student added = dataStore.addStudent(student);

        // debug log
        System.out.println("StudentServlet: added id=" + added.getId());

        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().printf("{\"id\":%d,\"fullName\":\"%s\",\"email\":\"%s\"}",
                added.getId(), escapeJson(added.getFullName()), escapeJson(added.getEmail()));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo(); // e.g., "/2"
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().println("{\"error\":\"Student ID is required in URL\"}");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().println("{\"error\":\"Invalid student ID\"}");
            return;
        }

        Student existing = dataStore.getStudentById(id);
        if (existing == null) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().println("{\"error\":\"Student not found\"}");
            return;
        }

        // Read JSON body
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = req.getReader().readLine()) != null) {
            sb.append(line);
        }
        String body = sb.toString();

        // Very basic JSON parsing
        String fullName = body.replaceAll(".*\"fullName\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String email = body.replaceAll(".*\"email\"\\s*:\\s*\"([^\"]+)\".*", "$1");

        if ((fullName == null || fullName.isEmpty()) && (email == null || email.isEmpty())) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().println("{\"error\":\"At least one of fullName or email is required\"}");
            return;
        }

        if (fullName != null && !fullName.isEmpty()) existing.setFullName(fullName);
        if (email != null && !email.isEmpty()) existing.setEmail(email);

        dataStore.updateStudent(existing);

        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().printf("{\"id\":%d,\"fullName\":\"%s\",\"email\":\"%s\"}",
                existing.getId(),
                escapeJson(existing.getFullName()),
                escapeJson(existing.getEmail()));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().println("{\"error\":\"Student ID required\"}");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().println("{\"error\":\"Invalid student ID\"}");
            return;
        }

        boolean removed = dataStore.getAllStudents().removeIf(s -> s.getId() == id);

        if (!removed) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().println("{\"error\":\"Student not found\"}");
            return;
        }

        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println("{\"message\":\"Student deleted successfully\"}");
    }


    // helper (add if not already present)
    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}