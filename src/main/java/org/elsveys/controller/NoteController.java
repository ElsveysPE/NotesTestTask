package org.elsveys.controller;

import jakarta.validation.Valid;
import org.elsveys.dto.NoteCreateDTO;
import org.elsveys.dto.NoteListDTO;
import org.elsveys.entity.Note;
import org.elsveys.enums.Tag;
import org.elsveys.service.NoteService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public Page<NoteListDTO> getAllNotes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Set<Tag> tags) {
        return noteService.findAllNotes(page, size, tags);
    }

    @GetMapping("/{id}")
    public Note getNote(@PathVariable String id) {
        return noteService.getNote(id);
    }

    @PostMapping
    public Note createNote(@Valid @RequestBody NoteCreateDTO noteCreateDTO) {
        return noteService.createNote(noteCreateDTO);
    }

    @PutMapping("/{id}")
    public Note updateNote(@PathVariable String id,
                           @Valid @RequestBody NoteCreateDTO noteCreateDTO) {
        return noteService.updateNote(id, noteCreateDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteNote(@PathVariable String id) {
        noteService.deleteNote(id);
    }

    @GetMapping("/{id}/stats")
    public Map<String, Long> getWordStats(@PathVariable String id) {
        return noteService.getWordStats(id);
    }
}