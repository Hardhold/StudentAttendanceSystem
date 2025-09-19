package com.example.servlet;

import com.example.model.AttendanceRecord;
import com.example.storage.DataStore;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/attendance/*")
public class AttendanceServlet extends HttpServlet {

    private DataStore dataStore = DataStore.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        String studentIdParam = req.getParameter("studentId");
        String courseIdParam = req.getParameter("courseId");

        try {
            List<AttendanceRecord> records = dataStore.getAllAttendanceRecords();
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;

            for (AttendanceRecord ar : records) {
                if (studentIdParam != null && courseIdParam != null) {
                    int studentId = Integer.parseInt(studentIdParam);
                    int courseId = Integer.parseInt(courseIdParam);
                    if (ar.getStudentId() != studentId || ar.getCourseId() != courseId) continue;
                }

                if (!first) sb.append(",");
                sb.append("{")
                .append("\"id\":").append(ar.getId()).append(",")
                .append("\"studentId\":").append(ar.getStudentId()).append(",")
                .append("\"courseId\":").append(ar.getCourseId()).append(",")
                .append("\"date\":\"").append(new java.text.SimpleDateFormat("yyyy-MM-dd").format(ar.getDate())).append("\",")
                .append("\"present\":").append(ar.isPresent())
                .append("}");
                first = false;
            }
            sb.append("]");
            out.print(sb.toString());

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Invalid studentId or courseId\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            // Read request body
            BufferedReader reader = req.getReader();
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }

            // Simple manual parsing
            String body = json.toString();
            String[] parts = body.replace("{","").replace("}","").replace("\"","").split(",");
            int studentId = 0, courseId = 0;
            String dateStr = "";
            boolean present = false;

            for (String part : parts) {
                String[] kv = part.split(":");
                switch (kv[0].trim()) {
                    case "studentId": studentId = Integer.parseInt(kv[1].trim()); break;
                    case "courseId": courseId = Integer.parseInt(kv[1].trim()); break;
                    case "date": dateStr = kv[1].trim(); break;
                    case "present": present = Boolean.parseBoolean(kv[1].trim()); break;
                }
            }

            // Create AttendanceRecord
            java.util.Date parsedDate = java.sql.Date.valueOf(dateStr); // convert string to java.util.Date
            AttendanceRecord record = new AttendanceRecord(0, studentId, courseId, parsedDate, present);
            AttendanceRecord added = dataStore.addAttendanceRecord(record);

            // Build JSON response manually
            out.print("{"
                    + "\"id\":" + added.getId() + ","
                    + "\"studentId\":" + added.getStudentId() + ","
                    + "\"courseId\":" + added.getCourseId() + ","
                    + "\"date\":\"" + new java.text.SimpleDateFormat("yyyy-MM-dd").format(added.getDate()) + "\","
                    + "\"present\":" + added.isPresent()
                    + "}");
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Invalid attendance data\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        String pathInfo = req.getPathInfo(); // expects /{id}
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Attendance ID missing\"}");
            return;
        }

        try {
            int id = Integer.parseInt(pathInfo.substring(1));

            // Read request body
            BufferedReader reader = req.getReader();
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) json.append(line);
            String body = json.toString();

            // Parse JSON manually
            String[] parts = body.replace("{","").replace("}","").replace("\"","").split(",");
            int studentId = 0, courseId = 0;
            String dateStr = "";
            boolean present = false;

            for (String part : parts) {
                String[] kv = part.split(":");
                switch (kv[0].trim()) {
                    case "studentId": studentId = Integer.parseInt(kv[1].trim()); break;
                    case "courseId": courseId = Integer.parseInt(kv[1].trim()); break;
                    case "date": dateStr = kv[1].trim(); break;
                    case "present": present = Boolean.parseBoolean(kv[1].trim()); break;
                }
            }

            // Retrieve existing record and update fields
            AttendanceRecord existing = dataStore.getAttendanceRecordById(id);
            if (existing == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"error\":\"Attendance record not found\"}");
                return;
            }

            existing.setStudentId(studentId);
            existing.setCourseId(courseId);
            existing.setDate(java.sql.Date.valueOf(dateStr));
            existing.setPresent(present);

            dataStore.updateAttendanceRecord(existing);

            // Return updated JSON
            out.print("{"
                    + "\"id\":" + existing.getId() + ","
                    + "\"studentId\":" + existing.getStudentId() + ","
                    + "\"courseId\":" + existing.getCourseId() + ","
                    + "\"date\":\"" + new java.text.SimpleDateFormat("yyyy-MM-dd").format(existing.getDate()) + "\","
                    + "\"present\":" + existing.isPresent()
                    + "}");

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Invalid attendance ID\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        PrintWriter out = resp.getWriter();

        String pathInfo = req.getPathInfo(); // expects /{id}
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Attendance ID missing\"}");
            return;
        }

        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            boolean success = dataStore.deleteAttendanceRecord(id);
            if (success) {
                out.print("{\"success\":true}");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"error\":\"Attendance record not found\"}");
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Invalid attendance ID\"}");
        }
    }
}