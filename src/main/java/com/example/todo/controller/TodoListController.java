package com.example.todo.controller;

import com.example.todo.model.TaskPriority;
import com.example.todo.model.TodoList;
import com.example.todo.model.User;
import com.example.todo.repository.UserRepository;
import com.example.todo.service.TodoListService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/lists")
public class TodoListController {

    private final TodoListService todoListService;
    private final UserRepository userRepository;

    public TodoListController(TodoListService todoListService, UserRepository userRepository) {
        this.todoListService = todoListService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String main(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        List<TodoList> lists = todoListService.getAccessibleLists(user);
        model.addAttribute("user", user);
        model.addAttribute("lists", lists);
        return "main";
    }

    @GetMapping("/{id}")
    public String listDetail(@PathVariable Long id, HttpSession session, Model model) {
        User currentUser = getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }
        TodoList list = todoListService.getListById(id, currentUser);

        List<TodoList> sortedChildren = list.getChildren().stream()
                .sorted(Comparator
                        .comparing((TodoList t) -> t.getPriority() != null ? t.getPriority() : TaskPriority.LOW,
                                Comparator.comparingInt(p -> {
                                    if (p == TaskPriority.HIGH) return 0;
                                    if (p == TaskPriority.MEDIUM) return 1;
                                    return 2;
                                }))
                        .thenComparing(TodoList::getOrderIndex, Comparator.nullsLast(Comparator.naturalOrder()))
                )
                .collect(Collectors.toList());

        List<User> allUsers = userRepository.findAll();
        model.addAttribute("list", list);
        model.addAttribute("sortedChildren", sortedChildren);
        model.addAttribute("allUsers", allUsers);
        model.addAttribute("currentUser", currentUser);
        return "list-detail";
    }

    @GetMapping("/{listId}/create-task")
    public String showCreateTaskForm(@PathVariable Long listId, HttpSession session, Model model) {
        User currentUser = getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }
        TodoList list = todoListService.getListById(listId, currentUser);
        if (!list.getOwner().getId().equals(currentUser.getId())) {
            return "redirect:/lists/" + listId;
        }
        model.addAttribute("list", list);
        model.addAttribute("priorities", TaskPriority.values());
        return "create-task";
    }

    @PostMapping
    public String createList(@RequestParam String title, HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        todoListService.createList(title, user);
        return "redirect:/lists";
    }

    @PostMapping("/{listId}/create-task")
    public String createTask(@PathVariable Long listId,
                             @RequestParam String title,
                             @RequestParam(required = false) LocalDate deadline,
                             @RequestParam TaskPriority priority,
                             HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        TodoList list = todoListService.getListById(listId, user);
        if (!list.getOwner().getId().equals(user.getId())) {
            return "redirect:/lists/" + listId;
        }
        todoListService.createTaskWithDetails(listId, title, deadline, priority, user);
        return "redirect:/lists/" + listId;
    }

    @PostMapping("/{listId}/share")
    public String shareList(@PathVariable Long listId,
                            @RequestParam String username,
                            HttpSession session) {
        User sharer = getCurrentUser(session);
        if (sharer == null) {
            return "redirect:/login";
        }
        todoListService.shareList(listId, username, sharer);
        return "redirect:/lists/" + listId;
    }

    @PostMapping("/{id}/delete")
    public String deleteTask(@PathVariable Long id, HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        TodoList task = todoListService.getListById(id, user);
        if (!task.getOwner().getId().equals(user.getId())) {
            return "redirect:/lists/" + (task.getParent() != null ? task.getParent().getId() : "");
        }
        Long parentId = (task.getParent() != null) ? task.getParent().getId() : null;
        todoListService.deleteTask(id);
        if (parentId != null) {
            return "redirect:/lists/" + parentId;
        } else {
            return "redirect:/lists";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggleTask(@PathVariable Long id, HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        TodoList task = todoListService.getListById(id, user);
        if (!task.getOwner().getId().equals(user.getId())) {
            return "redirect:/lists/" + (task.getParent() != null ? task.getParent().getId() : "");
        }
        Long parentId = (task.getParent() != null) ? task.getParent().getId() : null;
        todoListService.toggleTask(id);
        if (parentId != null) {
            return "redirect:/lists/" + parentId;
        } else {
            return "redirect:/lists";
        }
    }

    private User getCurrentUser(HttpSession session) {
        return (User) session.getAttribute("user");
    }
}