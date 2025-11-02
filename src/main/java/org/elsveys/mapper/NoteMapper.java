package org.elsveys.mapper;

import org.elsveys.dto.NoteCreateDTO;
import org.elsveys.dto.NoteListDTO;
import org.elsveys.entity.Note;
import org.springframework.stereotype.Component;

@Component
public class NoteMapper {
    public NoteListDTO mapToListDTO(Note note) {
        return new NoteListDTO(note.getId(),
                note.getTitle(), note.getCreatedDate());
    }

    public Note mapCreateToNote(NoteCreateDTO noteCreateDTO) {
      return new Note(noteCreateDTO.getTitle(), noteCreateDTO.getText(), noteCreateDTO.getTags());
    }
}
