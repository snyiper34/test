package com.example.demo.controller;

import com.example.demo.Student;
import com.example.demo.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
@DisplayName("Тесты StudentController с WebMvcTest")
class StudentControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean  // ← вместо @MockBean
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /students - создание студента")
    void createStudent_ShouldReturnCreatedStudent() throws Exception {
        Student student = new Student("Гарри Поттер", 11);
        Student savedStudent = new Student("Гарри Поттер", 11);
        savedStudent.setId(1L);

        when(studentService.createStudent(any(Student.class))).thenReturn(savedStudent);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Гарри Поттер"));
    }

    @Test
    @DisplayName("GET /students - получение всех студентов")
    void getAllStudents_ShouldReturnListOfStudents() throws Exception {
        Student student1 = new Student("Гарри Поттер", 11);
        student1.setId(1L);
        Student student2 = new Student("Гермиона", 11);
        student2.setId(2L);

        when(studentService.getAllStudents()).thenReturn(Arrays.asList(student1, student2));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("GET /students/{id} - получение студента по ID")
    void getStudentById_WhenExists_ShouldReturnStudent() throws Exception {
        Student student = new Student("Гарри Поттер", 11);
        student.setId(1L);

        when(studentService.getStudent(1L)).thenReturn(Optional.of(student));

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Гарри Поттер"));
    }

    @Test
    @DisplayName("GET /students/{id} - несуществующий ID возвращает 404")
    void getStudentById_WhenNotExists_ShouldReturnNotFound() throws Exception {
        when(studentService.getStudent(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/students/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /students/{id} - обновление студента")
    void updateStudent_WhenExists_ShouldReturnUpdatedStudent() throws Exception {
        Student updatedStudent = new Student("Гарри Поттер (обновлен)", 12);
        updatedStudent.setId(1L);

        when(studentService.updateStudent(eq(1L), any(Student.class))).thenReturn(updatedStudent);

        mockMvc.perform(put("/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedStudent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Гарри Поттер (обновлен)"));
    }

    @Test
    @DisplayName("DELETE /students/{id} - удаление студента")
    void deleteStudent_ShouldReturnNoContent() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/students/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /students/age-between - фильтрация студентов по возрасту")
    void getStudentsByAgeBetween_ShouldReturnFilteredStudents() throws Exception {
        Student student = new Student("Гарри Поттер", 11);
        student.setId(1L);

        when(studentService.findStudentsByAgeBetween(10, 15)).thenReturn(Arrays.asList(student));

        mockMvc.perform(get("/students/age-between")
                        .param("min", "10")
                        .param("max", "15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}