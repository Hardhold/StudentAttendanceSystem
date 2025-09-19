package com.example.servlet;

import com.example.model.Course;
import com.example.storage.DataStore;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/courses/*")
public class CourseServlet extends HttpServlet {

    private DataStore dataStore = DataStore.getInstance();

    //doGet to list all courses or get a specific course by id
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();
        PrintWriter out = resp.getWriter();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // GET /courses - list all courses
                List<Course> courses = dataStore.getAllCourses();
                StringBuilder sb = new StringBuilder();
                sb.append("[");
                for (int i = 0; i < courses.size(); i++) {
                    Course c = courses.get(i);
                    sb.append("{")
                    .append("\"id\":").append(c.getId()).append(",")
                    .append("\"name\":\"").append(escapeJson(c.getName())).append("\",")
                    .append("\"instructor\":\"").append(escapeJson(c.getInstructor())).append("\"")
                    .append("}");
                    if (i < courses.size() - 1) sb.append(",");
                }
                sb.append("]");
                out.print(sb.toString());
                return;
            }

            // GET /courses/{id}
            try {
                int id = Integer.parseInt(pathInfo.substring(1));
                Course course = dataStore.getCourseById(id);
                if (course == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"error\":\"Course not found\"}");
                    return;
                }
                String json = String.format(
                    "{\"id\":%d,\"name\":\"%s\",\"instructor\":\"%s\"}",
                    course.getId(),
                    escapeJson(course.getName()),
                    escapeJson(course.getInstructor())
                );
                out.print(json);
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\":\"Invalid course ID\"}");
            }
        } catch (Throwable t) {
            t.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Internal server error\"}");
        }
    }

    //doPost to add a new course
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String name = req.getParameter("name");
        String instructor = req.getParameter("instructor");

        String ct = req.getContentType() == null ? "" : req.getContentType().toLowerCase();
        if ((name == null || name.trim().isEmpty()) && ct.contains("application/json")) {
            StringBuilder sb = new StringBuilder();
            try (java.io.BufferedReader r = req.getReader()) {
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
            }
            String body = sb.toString();
            name = extractJsonValue(body, "name");
            instructor = extractJsonValue(body, "instructor");
        }

        if (name == null || name.trim().isEmpty() || instructor == null || instructor.trim().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.setContentType("text/plain");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().println("name and instructor are required");
            return;
        }

        Course course = new Course();
        course.setName(name.trim());
        course.setInstructor(instructor.trim());

        Course added = dataStore.addCourse(course);

        System.out.println("CourseServlet: added id=" + (added == null ? "null" : added.getId()));

        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().printf("{\"id\":%d,\"name\":\"%s\",\"instructor\":\"%s\"}",
                added.getId(),
                escapeJson(added.getName()),
                escapeJson(added.getInstructor()));
    }

    // simple helpers
    private String extractJsonValue(String json, String key) {
        if (json == null || key == null) return "";
        String pattern = "\"" + key + "\":";
        int idx = json.indexOf(pattern);
        if (idx == -1) return "";
        int start = idx + pattern.length();
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) start++;
        if (start < json.length() && json.charAt(start) == '"') {
            start++;
            int end = json.indexOf('"', start);
            if (end == -1) return "";
            return json.substring(start, end);
        } else {
            int end = start;
            while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}') end++;
            return json.substring(start, end).trim();
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}