// src/main/java/com/example/todo/model/TodoList.java
package com.example.todo.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "todo_lists")
public class TodoList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private TodoList parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.Set<TodoList> children = new java.util.HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToMany
    @JoinTable(
            name = "list_shared_with",
            joinColumns = @JoinColumn(name = "list_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private java.util.Set<User> sharedWith = new java.util.HashSet<>();

    private boolean completed = false;

    @Column(name = "order_index")
    private Integer orderIndex;

    // Новые поля для задачи
    @Column(name = "deadline")
    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority")
    private TaskPriority priority = TaskPriority.MEDIUM;

    public TodoList() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public TodoList getParent() { return parent; }
    public void setParent(TodoList parent) { this.parent = parent; }
    public java.util.Set<TodoList> getChildren() { return children; }
    public void setChildren(java.util.Set<TodoList> children) { this.children = children; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
    public java.util.Set<User> getSharedWith() { return sharedWith; }
    public void setSharedWith(java.util.Set<User> sharedWith) { this.sharedWith = sharedWith; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public TaskPriority getPriority() { return priority; }
    public void setPriority(TaskPriority priority) { this.priority = priority; }
}