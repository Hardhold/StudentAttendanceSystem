package com.example.storage;

import com.example.model.Student;
import com.example.model.Course;
import com.example.model.AttendanceRecord;

import java.util.ArrayList;
import java.util.List;

public class DataStore {
    private static DataStore instance = null;
    
    private List<Student> students = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();
    private List<AttendanceRecord> attendanceRecords = new ArrayList<>();

    private int studentIdCounter = 1;
    private int courseIdCounter = 1;
    private int attendanceIdCounter = 1;

    private DataStore() {}

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    //Student CRUD
    public Student addStudent(Student student) {
        student.setId(studentIdCounter++);
        students.add(student);
        return student;
    }

    public Student getStudentById(int id) {
        for (Student s : students) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    public List<Student> getAllStudents() {
        return students;
    }

    public boolean updateStudent(Student updatedStudent) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == updatedStudent.getId()) {
                students.set(i, updatedStudent);
                return true;
            }
        }
        return false;
    }

    //Course CRUD
    public Course addCourse(Course course) {
        course.setId(courseIdCounter++);
        courses.add(course);
        return course;
    }

    public Course getCourseById(int id) {
        for (Course c : courses) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    public List<Course> getAllCourses() {
        return courses;
    }

    public boolean updateCourse(Course updatedCourse) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId() == updatedCourse.getId()) {
                courses.set(i, updatedCourse);
                return true;
            }
        }
        return false;
    }

    public boolean deleteCourse(int id) {
        return courses.removeIf(c -> c.getId() == id);
    }

    //AttendanceRecord CRUD
    public AttendanceRecord addAttendanceRecord(AttendanceRecord record) {
        record.setId(attendanceIdCounter++);
        attendanceRecords.add(record);
        return record;
    }

    public AttendanceRecord getAttendanceRecordById(int id) {
        for (AttendanceRecord ar : attendanceRecords) {
            if (ar.getId() == id) {
                return ar;
            }
        }
        return null;
    }

    public List<AttendanceRecord> getAllAttendanceRecords() {
        return attendanceRecords;
    }

    public boolean updateAttendanceRecord(AttendanceRecord updatedRecord) {
        for (int i = 0; i < attendanceRecords.size(); i++) {
            if (attendanceRecords.get(i).getId() == updatedRecord.getId()) {
                attendanceRecords.set(i, updatedRecord);
                return true;
            }
        }
        return false;
    }

    public boolean deleteAttendanceRecord(int id) {
        return attendanceRecords.removeIf(ar -> ar.getId() == id);
    }
}
