
package com.vidura.student_management;

import com.vidura.student_management.entity.Student;
import com.vidura.student_management.repository.StudentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanDatabase() {
        studentRepository.deleteAll();
    }

    // Test 1: Retrieve all students
    @Test
    void getAllStudentsReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // Test 2: Create a student
    @Test
    void createStudentSuccessfully() throws Exception {
        String studentJson = """
                {
                    "name": "Nimal Perera",
                    "email": "nimal.test@example.com",
                    "course": "Software Engineering"
                }
                """;

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(studentJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Nimal Perera"))
                .andExpect(jsonPath("$.email").value("nimal.test@example.com"))
                .andExpect(jsonPath("$.course").value("Software Engineering"));
    }

    // Test 3: Retrieve a student by ID
    @Test
    void getStudentByIdSuccessfully() throws Exception {
        Student savedStudent = saveStudent();

        mockMvc.perform(get("/api/students/{id}", savedStudent.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nimal Perera"))
                .andExpect(jsonPath("$.email").value("nimal.test@example.com"));
    }

    // Test 4: Update a student
    @Test
    void updateStudentSuccessfully() throws Exception {
        Student savedStudent = saveStudent();

        String updatedJson = """
                {
                    "name": "Nimal Perera",
                    "email": "nimal.test@example.com",
                    "course": "Computer Science"
                }
                """;

        mockMvc.perform(put("/api/students/{id}", savedStudent.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatedJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course").value("Computer Science"));
    }

    // Test 5: Delete a student
    @Test
    void deleteStudentSuccessfully() throws Exception {
        Student savedStudent = saveStudent();

        mockMvc.perform(delete("/api/students/{id}", savedStudent.getId()))
                .andExpect(status().isNoContent());

        assertFalse(studentRepository.existsById(savedStudent.getId()));
    }

    // Test 6: Reject invalid student data
    @Test
    void rejectStudentWithInvalidName() throws Exception {
        String invalidJson = """
                {
                    "name": "",
                    "email": "invalid.test@example.com",
                    "course": "Software Engineering"
                }
                """;

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    // Test 7: Reject duplicate email
    @Test
    void rejectDuplicateEmail() throws Exception {
        saveStudent();

        String duplicateJson = """
                {
                    "name": "Another Student",
                    "email": "nimal.test@example.com",
                    "course": "Computer Science"
                }
                """;

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(duplicateJson))
                .andExpect(status().isConflict());
    }

    // Helper method for creating test data
    private Student saveStudent() {
        Student student = new Student();
        student.setName("Nimal Perera");
        student.setEmail("nimal.test@example.com");
        student.setCourse("Software Engineering");

        return studentRepository.save(student);
    }
}
