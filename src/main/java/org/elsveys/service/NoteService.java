package org.elsveys.service;

import org.elsveys.dto.NoteCreateDTO;
import org.elsveys.dto.NoteListDTO;
import org.elsveys.entity.Note;
import org.elsveys.enums.Tag;
import org.elsveys.exception.NoteNotFoundException;
import org.elsveys.mapper.NoteMapper;
import org.elsveys.repository.NotesRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class NoteService {
    private final NotesRepository notesRepository;
    private final NoteMapper noteMapper;

    public NoteService(NotesRepository notesRepository, NoteMapper noteMapper) {
        this.notesRepository = notesRepository;
        this.noteMapper = noteMapper;
    }

    public Note getNote(String id) {
        return notesRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException(id));
    }

    public Page<NoteListDTO> findAllNotes(int page, int size, Set<Tag> tags) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdDate"));

        Page<Note> notes = (tags != null && !tags.isEmpty())
                ? notesRepository.findByTagsIn(tags, pageable)
                : notesRepository.findAll(pageable);

        return notes.map(noteMapper::mapToListDTO);
    }

    public Note createNote(NoteCreateDTO noteCreateDTO) {
        return notesRepository.save(noteMapper.mapCreateToNote(noteCreateDTO));
    }

    public Note updateNote(String id, NoteCreateDTO noteCreateDTO) {
        Note note = notesRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException(id));
        note.setTitle(noteCreateDTO.getTitle());
        note.setText(noteCreateDTO.getText());
        note.setTags(noteCreateDTO.getTags());
        return notesRepository.save(note);
    }

    public void deleteNote(String id) {
        notesRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException(id));
        notesRepository.deleteById(id);
    }

    public Map<String, Long> getWordStats(String id) {
        Note note = notesRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException(id));

        return Arrays.stream(note.getText().toLowerCase()
                        .replaceAll("[^a-zA-Z\\s-]", "")
                        .split("\\s+"))
                .filter(word -> !word.isEmpty())
                .collect(Collectors.groupingBy(
                        word -> word,
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }
}
