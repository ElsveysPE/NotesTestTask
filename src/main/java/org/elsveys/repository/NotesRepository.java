package org.elsveys.repository;

import org.elsveys.enums.Tag;
import org.elsveys.entity.Note;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface NotesRepository extends MongoRepository<Note, String> {
    Page<Note> findByTagsIn(Set<Tag> tags, Pageable pageable);
}
