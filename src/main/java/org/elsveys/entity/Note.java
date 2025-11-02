package org.elsveys.entity;

import jakarta.validation.constraints.NotBlank;
import org.elsveys.enums.Tag;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Document(collection = "Notes")
public class Note {
    @Id
    private String id;
    @NotBlank
    private String title;
    private LocalDateTime createdDate;
    @NotBlank
    private String text;
    private Set<Tag> tags = new HashSet<Tag>();
    public Note() {}
    public Note(String title,String text, Set<Tag> tags) {
        this.title = title;
        this.createdDate = LocalDateTime.now();
        this.text = text;
        this.tags = tags != null ? tags : new HashSet<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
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
