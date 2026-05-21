package com.example.demo.controller;

import com.example.demo.Faculty;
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
@DisplayName("Задание 1: Интеграционные тесты FacultyController с TestRestTemplate")
class FacultyControllerTestRestTemplateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl;
    private Faculty testFaculty;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/faculties";
        testFaculty = new Faculty("Гриффиндор", "красный");
    }

    @Test
    @DisplayName("POST /faculties - создание факультета")
    void createFaculty_ShouldReturnCreatedFaculty() {
        ResponseEntity<Faculty> response = restTemplate.postForEntity(baseUrl, testFaculty, Faculty.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
    }

    @Test
    @DisplayName("GET /faculties - получение всех факультетов")
    void getAllFaculties_ShouldReturnListOfFaculties() {
        restTemplate.postForEntity(baseUrl, testFaculty, Faculty.class);

        ResponseEntity<Faculty[]> response = restTemplate.getForEntity(baseUrl, Faculty[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    @DisplayName("GET /faculties/{id} - получение факультета по ID")
    void getFacultyById_WhenExists_ShouldReturnFaculty() {
        ResponseEntity<Faculty> created = restTemplate.postForEntity(baseUrl, testFaculty, Faculty.class);
        Long id = created.getBody().getId();

        ResponseEntity<Faculty> response = restTemplate.getForEntity(baseUrl + "/" + id, Faculty.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(id);
    }

    @Test
    @DisplayName("GET /faculties/{id} - несуществующий ID возвращает 404")
    void getFacultyById_WhenNotExists_ShouldReturnNotFound() {
        ResponseEntity<Faculty> response = restTemplate.getForEntity(baseUrl + "/999", Faculty.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("PUT /faculties/{id} - обновление факультета")
    void updateFaculty_WhenExists_ShouldReturnUpdatedFaculty() {
        ResponseEntity<Faculty> created = restTemplate.postForEntity(baseUrl, testFaculty, Faculty.class);
        Long id = created.getBody().getId();

        Faculty updatedFaculty = new Faculty("Слизерин", "зеленый");
        HttpEntity<Faculty> requestEntity = new HttpEntity<>(updatedFaculty);

        ResponseEntity<Faculty> response = restTemplate.exchange(
                baseUrl + "/" + id,
                HttpMethod.PUT,
                requestEntity,
                Faculty.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Слизерин");
    }

    @Test
    @DisplayName("DELETE /faculties/{id} - удаление факультета")
    void deleteFaculty_WhenExists_ShouldReturnNoContent() {
        ResponseEntity<Faculty> created = restTemplate.postForEntity(baseUrl, testFaculty, Faculty.class);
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
    @DisplayName("GET /faculties/search - поиск факультета по имени или цвету")
    void searchFaculties_ShouldReturnFilteredFaculties() {
        restTemplate.postForEntity(baseUrl, new Faculty("Гриффиндор", "красный"), Faculty.class);

        ResponseEntity<Faculty[]> response = restTemplate.getForEntity(
                baseUrl + "/search?query=гри",
                Faculty[].class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }
}