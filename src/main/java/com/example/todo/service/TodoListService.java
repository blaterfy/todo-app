// src/main/java/com/example/todo/service/TodoListService.java
package com.example.todo.service;

import com.example.todo.model.TaskPriority;
import com.example.todo.model.TodoList;
import com.example.todo.model.User;

import java.time.LocalDate;
import java.util.List;

public interface TodoListService {
    TodoList createList(String title, User owner);
    TodoList createTask(Long listId, String title, User owner);
    TodoList createTaskWithDetails(Long listId, String title, LocalDate deadline, TaskPriority priority, User owner);
    List<TodoList> getAccessibleLists(User user);
    TodoList getListById(Long id, User currentUser);
    void deleteTask(Long id);
    void toggleTask(Long id);
    void shareList(Long listId, String usernameToShare, User sharer);
}