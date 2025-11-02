package org.elsveys.dto;

import jakarta.validation.constraints.NotBlank;
import org.elsveys.enums.Tag;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class NoteCreateDTO {
    @NotBlank
    private String title;
    @NotBlank
    private String text;
    private Set<Tag> tags = new HashSet<Tag>();

    public NoteCreateDTO(String title, String text, Set<Tag> tags) {
        this.title = title;
        this.text = text;
        this.tags = tags;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }


    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    public void setTags(Set<Tag> tags) {
        this.tags = tags;
    }

    public void addTag(Tag tag) {
        this.tags.add(tag);
    }

    public void removeTag(Tag tag) {
        this.tags.remove(tag);
    }
}
