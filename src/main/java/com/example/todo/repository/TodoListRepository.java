// src/main/java/com/example/todo/repository/TodoListRepository.java
package com.example.todo.repository;

import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TodoListRepository extends JpaRepository<TodoList, Long> {

    @Query("SELECT t FROM TodoList t " +
            "WHERE t.parent IS NULL AND (t.owner = :user OR :user MEMBER OF t.sharedWith)")
    List<TodoList> findAccessibleRootLists(User user);

    @Query("SELECT t FROM TodoList t " +
            "WHERE t.parent = :parent " +
            "ORDER BY t.orderIndex ASC NULLS LAST")
    List<TodoList> findChildrenOrdered(TodoList parent);

    @Query("SELECT t FROM TodoList t " +
            "WHERE t.id = :id AND (t.owner = :user OR :user MEMBER OF t.sharedWith)")
    Optional<TodoList> findAccessibleById(Long id, User user);
}