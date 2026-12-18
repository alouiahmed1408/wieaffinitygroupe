package com.ClubWie.Actualities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Actuality {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "bytea")
    private byte[] image;

    private LocalDateTime publishedAt;
    private String category;

    public Actuality() {}

    public Actuality(String title, String content, byte[] image, LocalDateTime publishedAt, String category) {
        this.title = title;
        this.content = content;
        this.image = image;
        this.publishedAt = publishedAt;
        this.category = category;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public byte[] getImage() { return image; }
    public void setImage(byte[] image) { this.image = image; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
