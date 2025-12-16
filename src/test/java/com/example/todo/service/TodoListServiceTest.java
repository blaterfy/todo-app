package com.example.todo.service;

import com.example.todo.model.TaskPriority;
import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import com.example.todo.repository.TodoListRepository;
import com.example.todo.repository.UserRepository;
import com.example.todo.service.impl.TodoListServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TodoListServiceTest {

    @Mock
    private TodoListRepository todoListRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TodoListServiceImpl todoListService;

    private User owner;
    private User guest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        owner = new User("owner", "pass");
        owner.setId(1L);
        guest = new User("guest", "pass");
        guest.setId(2L);
    }

    @Test
    void createList_CreatesRootList() {
        TodoList list = new TodoList();
        list.setTitle("Test List");
        when(todoListRepository.save(any(TodoList.class))).thenReturn(list);

        TodoList result = todoListService.createList("Test List", owner);

        assertThat(result.getTitle()).isEqualTo("Test List");
        verify(todoListRepository).save(any(TodoList.class));
    }

    @Test
    void createTaskWithDetails_CreatesTaskWithOrderIndexZero() {
        TodoList parent = new TodoList();
        parent.setId(1L);
        parent.setOwner(owner);
        when(todoListRepository.findAccessibleById(1L, owner)).thenReturn(Optional.of(parent));
        when(todoListRepository.findChildrenOrdered(parent)).thenReturn(java.util.List.of());
        when(todoListRepository.save(any(TodoList.class))).thenAnswer(inv -> inv.getArgument(0));

        TodoList task = todoListService.createTaskWithDetails(1L, "New Task", null, TaskPriority.HIGH, owner);

        assertThat(task.getTitle()).isEqualTo("New Task");
        assertThat(task.getOrderIndex()).isEqualTo(0);
        assertThat(task.getPriority()).isEqualTo(TaskPriority.HIGH);
    }

    @Test
    void shareList_ValidOwner_SharedWithUser() {
        TodoList list = new TodoList();
        list.setId(1L);
        list.setOwner(owner);
        when(todoListRepository.findAccessibleById(1L, owner)).thenReturn(Optional.of(list));

        User sharedUser = new User("shared", "pass");
        when(userRepository.findByUsername("shared")).thenReturn(Optional.of(sharedUser));

        todoListService.shareList(1L, "shared", owner);

        verify(todoListRepository).save(list);
        assertThat(list.getSharedWith()).contains(sharedUser);
    }

    @Test
    void shareList_NonOwner_ThrowsException() {
        TodoList list = new TodoList();
        list.setId(1L);
        list.setOwner(owner);
        when(todoListRepository.findAccessibleById(1L, guest)).thenReturn(Optional.of(list));

        assertThatThrownBy(() -> todoListService.shareList(1L, "other", guest))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Только владелец может делиться списком");
    }
}