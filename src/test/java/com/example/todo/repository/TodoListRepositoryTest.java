package com.example.todo.repository;

import com.example.todo.model.TaskPriority;
import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class TodoListRepositoryTest {

    @Autowired
    private TodoListRepository todoListRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findAccessibleRootLists_ReturnsOwnAndSharedLists() {
        User owner = new User("owner", "pass");
        User guest = new User("guest", "pass");
        userRepository.save(owner);
        userRepository.save(guest);

        TodoList myList = new TodoList();
        myList.setTitle("My List");
        myList.setOwner(owner);
        todoListRepository.save(myList);

        TodoList sharedList = new TodoList();
        sharedList.setTitle("Shared List");
        sharedList.setOwner(owner);
        sharedList.getSharedWith().add(guest);
        todoListRepository.save(sharedList);

        List<TodoList> lists = todoListRepository.findAccessibleRootLists(guest);

        assertThat(lists).hasSize(1);
        assertThat(lists.get(0).getTitle()).isEqualTo("Shared List");
    }

    @Test
    void findChildrenOrdered_SortsByOrderIndex() {
        User user = new User("user", "pass");
        userRepository.save(user);

        TodoList parent = new TodoList();
        parent.setTitle("Parent");
        parent.setOwner(user);
        parent = todoListRepository.save(parent);

        TodoList task2 = new TodoList();
        task2.setTitle("Task 2");
        task2.setParent(parent);
        task2.setOwner(user);
        task2.setOrderIndex(2);
        task2.setPriority(TaskPriority.MEDIUM);

        TodoList task1 = new TodoList();
        task1.setTitle("Task 1");
        task1.setParent(parent);
        task1.setOwner(user);
        task1.setOrderIndex(1);
        task1.setPriority(TaskPriority.HIGH);

        todoListRepository.save(task1);
        todoListRepository.save(task2);

        List<TodoList> children = todoListRepository.findChildrenOrdered(parent);

        assertThat(children).hasSize(2);
        assertThat(children.get(0).getOrderIndex()).isEqualTo(1);
        assertThat(children.get(1).getOrderIndex()).isEqualTo(2);
    }
}