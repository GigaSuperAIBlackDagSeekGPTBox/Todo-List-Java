package com.dagai.todo_app;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class TodoEntity {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "titleName", nullable = false)
    private String titleName;

    @Column(name = "description", nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TodoStatus status;

    @Column(name = "createdAt", nullable = false)
    private LocalDateTime createdAt;

    TodoEntity(Long id, String titleName, String description, TodoStatus status, LocalDateTime createdAt){
        this.id = id;
        this.titleName = titleName;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
    }

    public TodoEntity() {}

    public Long getId() { return id; }
    public String getTitleName() { return titleName; }
    public String getDescription() { return description; }
    public TodoStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setTitleName(String titleName) { this.titleName = titleName;}
    public void setDescription(String description) { this.description = description; }
    public void setStatus(TodoStatus status) { this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
