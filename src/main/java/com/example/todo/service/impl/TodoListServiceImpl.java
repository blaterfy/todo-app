// src/main/java/com/example/todo/service/impl/TodoListServiceImpl.java
package com.example.todo.service.impl;

import com.example.todo.model.TaskPriority;
import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import com.example.todo.repository.TodoListRepository;
import com.example.todo.repository.UserRepository;
import com.example.todo.service.TodoListService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class TodoListServiceImpl implements TodoListService {

    private final TodoListRepository todoListRepository;
    private final UserRepository userRepository;

    public TodoListServiceImpl(TodoListRepository todoListRepository, UserRepository userRepository) {
        this.todoListRepository = todoListRepository;
        this.userRepository = userRepository;
    }

    @Override
    public TodoList createList(String title, User owner) {
        TodoList list = new TodoList();
        list.setTitle(title);
        list.setOwner(owner);
        list.setOrderIndex(0);
        return todoListRepository.save(list);
    }

    @Override
    public TodoList createTask(Long listId, String title, User owner) {
        return createTaskWithDetails(listId, title, null, TaskPriority.MEDIUM, owner);
    }

    @Override
    public TodoList createTaskWithDetails(Long listId, String title, LocalDate deadline, TaskPriority priority, User owner) {
        TodoList parent = getListById(listId, owner);
        if (parent.getParent() != null) {
            throw new RuntimeException("Задачу можно создавать только в корневом списке");
        }
        List<TodoList> siblings = todoListRepository.findChildrenOrdered(parent);
        int nextOrder = siblings.isEmpty() ? 0 : siblings.get(siblings.size() - 1).getOrderIndex() + 1;

        TodoList task = new TodoList();
        task.setTitle(title);
        task.setOwner(owner);
        task.setParent(parent);
        task.setOrderIndex(nextOrder);
        task.setDeadline(deadline);
        task.setPriority(priority);
        return todoListRepository.save(task);
    }

    @Override
    public List<TodoList> getAccessibleLists(User user) {
        return todoListRepository.findAccessibleRootLists(user);
    }

    @Override
    public TodoList getListById(Long id, User currentUser) {
        return todoListRepository.findAccessibleById(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Список не найден или доступ запрещён"));
    }

    @Override
    public void deleteTask(Long id) {
        todoListRepository.deleteById(id);
    }

    @Override
    public void toggleTask(Long id) {
        TodoList task = todoListRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Задача не найдена"));
        task.setCompleted(!task.isCompleted());
        todoListRepository.save(task);
    }

    @Override
    public void shareList(Long listId, String usernameToShare, User sharer) {
        TodoList list = getListById(listId, sharer);
        if (!list.getOwner().getId().equals(sharer.getId())) {
            throw new RuntimeException("Только владелец может делиться списком");
        }
        User userToShare = userRepository.findByUsername(usernameToShare)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        if (list.getOwner().getId().equals(userToShare.getId())) {
            throw new RuntimeException("Нельзя делиться с самим собой");
        }
        list.getSharedWith().add(userToShare);
        todoListRepository.save(list);
    }
}