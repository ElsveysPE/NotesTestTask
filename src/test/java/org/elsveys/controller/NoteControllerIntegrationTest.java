package org.elsveys.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.elsveys.dto.NoteCreateDTO;
import org.elsveys.entity.Note;
import org.elsveys.enums.Tag;
import org.elsveys.repository.NotesRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class NoteControllerIntegrationTest {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0");

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NotesRepository notesRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @AfterEach
    void cleanup() {
        notesRepository.deleteAll();
    }

    @Test
    void createNote_validData_shouldReturn200AndCreateNote() throws Exception {
        NoteCreateDTO dto = new NoteCreateDTO("Meeting Notes", "Discuss project timeline", Set.of(Tag.BUSINESS));

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Meeting Notes"))
                .andExpect(jsonPath("$.text").value("Discuss project timeline"))
                .andExpect(jsonPath("$.tags[0]").value("BUSINESS"))
                .andExpect(jsonPath("$.createdDate").exists());
    }

    @Test
    void createNote_missingTitle_shouldReturn400() throws Exception {
        NoteCreateDTO dto = new NoteCreateDTO(null, "Some text", Set.of());

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createNote_missingText_shouldReturn400() throws Exception {
        NoteCreateDTO dto = new NoteCreateDTO("Title", null, Set.of());

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createNote_emptyTitle_shouldReturn400() throws Exception {
        NoteCreateDTO dto = new NoteCreateDTO("", "Some text", Set.of());

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createNote_emptyText_shouldReturn400() throws Exception {
        NoteCreateDTO dto = new NoteCreateDTO("Title", "", Set.of());

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllNotes_emptyDatabase_shouldReturnEmptyPage() throws Exception {
        mockMvc.perform(get("/api/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void getAllNotes_withData_shouldReturnPagedNotes() throws Exception {
        notesRepository.save(new Note("Note 1", "Text 1", Set.of(Tag.PERSONAL)));
        notesRepository.save(new Note("Note 2", "Text 2", Set.of(Tag.BUSINESS)));

        mockMvc.perform(get("/api/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void getAllNotes_withPagination_shouldReturnCorrectPage() throws Exception {
        for (int i = 1; i <= 15; i++) {
            notesRepository.save(new Note("Note " + i, "Text " + i, Set.of()));
        }

        mockMvc.perform(get("/api/notes")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.totalElements").value(15))
                .andExpect(jsonPath("$.totalPages").value(3));

        mockMvc.perform(get("/api/notes")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)));
    }

    @Test
    void getAllNotes_filterByTags_shouldReturnOnlyMatchingNotes() throws Exception {
        notesRepository.save(new Note("Business Note", "Text", Set.of(Tag.BUSINESS)));
        notesRepository.save(new Note("Personal Note", "Text", Set.of(Tag.PERSONAL)));
        notesRepository.save(new Note("Important Note", "Text", Set.of(Tag.IMPORTANT)));

        mockMvc.perform(get("/api/notes")
                        .param("tags", "BUSINESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Business Note"));
    }

    @Test
    void getAllNotes_sortedNewestFirst_shouldReturnInCorrectOrder() throws Exception {
        Note older = notesRepository.save(new Note("Older Note", "Text", Set.of()));
        Thread.sleep(10);
        Note newer = notesRepository.save(new Note("Newer Note", "Text", Set.of()));

        mockMvc.perform(get("/api/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Newer Note"))
                .andExpect(jsonPath("$.content[1].title").value("Older Note"));
    }

    @Test
    void getNote_existingId_shouldReturnNote() throws Exception {
        Note saved = notesRepository.save(new Note("Test Note", "Test Text", Set.of(Tag.PERSONAL)));

        mockMvc.perform(get("/api/notes/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.title").value("Test Note"))
                .andExpect(jsonPath("$.text").value("Test Text"));
    }

    @Test
    void getNote_nonExistentId_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/notes/nonexistent123"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateNote_validData_shouldUpdateAndReturn200() throws Exception {
        Note saved = notesRepository.save(new Note("Original", "Original text", Set.of()));
        NoteCreateDTO updateDto = new NoteCreateDTO("Updated", "Updated text", Set.of(Tag.IMPORTANT));

        mockMvc.perform(put("/api/notes/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.text").value("Updated text"))
                .andExpect(jsonPath("$.tags[0]").value("IMPORTANT"));
    }

    @Test
    void updateNote_nonExistentId_shouldReturn404() throws Exception {
        NoteCreateDTO updateDto = new NoteCreateDTO("Updated", "Updated text", Set.of());

        mockMvc.perform(put("/api/notes/nonexistent123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteNote_existingId_shouldDeleteAndReturn200() throws Exception {
        Note saved = notesRepository.save(new Note("To Delete", "Text", Set.of()));

        mockMvc.perform(delete("/api/notes/" + saved.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/notes/" + saved.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteNote_nonExistentId_shouldReturn404() throws Exception {
        mockMvc.perform(delete("/api/notes/nonexistent123"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getWordStats_simpleText_shouldReturnCorrectStats() throws Exception {
        Note saved = notesRepository.save(new Note("Title", "note is just a note", Set.of()));

        mockMvc.perform(get("/api/notes/" + saved.getId() + "/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note").value(2))
                .andExpect(jsonPath("$.is").value(1))
                .andExpect(jsonPath("$.just").value(1))
                .andExpect(jsonPath("$.a").value(1));
    }

    @Test
    void getWordStats_textWithPunctuation_shouldIgnorePunctuation() throws Exception {
        Note saved = notesRepository.save(new Note("Title", "Hello, world! Hello world.", Set.of()));

        mockMvc.perform(get("/api/notes/" + saved.getId() + "/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hello").value(2))
                .andExpect(jsonPath("$.world").value(2));
    }

    @Test
    void getWordStats_textWithHyphens_shouldPreserveHyphens() throws Exception {
        Note saved = notesRepository.save(new Note("Title", "state-of-the-art technology is state-of-the-art", Set.of()));

        mockMvc.perform(get("/api/notes/" + saved.getId() + "/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.['state-of-the-art']").value(2))
                .andExpect(jsonPath("$.technology").value(1))
                .andExpect(jsonPath("$.is").value(1));
    }

    @Test
    void getWordStats_nonExistentId_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/notes/nonexistent123/stats"))
                .andExpect(status().isNotFound());
    }
}