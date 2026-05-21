package com.example.demo.controller;

import com.example.demo.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("Задание 1: Интеграционные тесты StudentController с TestRestTemplate")
class StudentControllerTestRestTemplateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl;
    private Student testStudent;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/students";
        testStudent = new Student("Гарри Поттер", 11);
    }

    @Test
    @DisplayName("POST /students - создание студента")
    void createStudent_ShouldReturnCreatedStudent() {
        ResponseEntity<Student> response = restTemplate.postForEntity(baseUrl, testStudent, Student.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
    }

    @Test
    @DisplayName("GET /students - получение всех студентов")
    void getAllStudents_ShouldReturnListOfStudents() {
        restTemplate.postForEntity(baseUrl, testStudent, Student.class);

        ResponseEntity<Student[]> response = restTemplate.getForEntity(baseUrl, Student[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    @DisplayName("GET /students/{id} - получение студента по ID")
    void getStudentById_WhenExists_ShouldReturnStudent() {
        ResponseEntity<Student> created = restTemplate.postForEntity(baseUrl, testStudent, Student.class);
        Long id = created.getBody().getId();

        ResponseEntity<Student> response = restTemplate.getForEntity(baseUrl + "/" + id, Student.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(id);
    }

    @Test
    @DisplayName("GET /students/{id} - несуществующий ID возвращает 404")
    void getStudentById_WhenNotExists_ShouldReturnNotFound() {
        ResponseEntity<Student> response = restTemplate.getForEntity(baseUrl + "/999", Student.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("PUT /students/{id} - обновление студента")
    void updateStudent_WhenExists_ShouldReturnUpdatedStudent() {
        ResponseEntity<Student> created = restTemplate.postForEntity(baseUrl, testStudent, Student.class);
        Long id = created.getBody().getId();

        Student updatedStudent = new Student("Гарри Поттер (обновлен)", 12);
        HttpEntity<Student> requestEntity = new HttpEntity<>(updatedStudent);

        ResponseEntity<Student> response = restTemplate.exchange(
                baseUrl + "/" + id,
                HttpMethod.PUT,
                requestEntity,
                Student.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Гарри Поттер (обновлен)");
    }

    @Test
    @DisplayName("DELETE /students/{id} - удаление студента")
    void deleteStudent_WhenExists_ShouldReturnNoContent() {
        ResponseEntity<Student> created = restTemplate.postForEntity(baseUrl, testStudent, Student.class);
        Long id = created.getBody().getId();

        ResponseEntity<Void> response = restTemplate.exchange(
                baseUrl + "/" + id,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    @DisplayName("GET /students/age-between - фильтрация студентов по возрасту")
    void getStudentsByAgeBetween_ShouldReturnFilteredStudents() {
        restTemplate.postForEntity(baseUrl, new Student("Студент 10 лет", 10), Student.class);
        restTemplate.postForEntity(baseUrl, new Student("Студент 15 лет", 15), Student.class);

        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                baseUrl + "/age-between?min=10&max=15",
                Student[].class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }
}