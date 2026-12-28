package app.todo.controller;

import app.todo.dto.TodoDtos.TodoRequest;
import app.todo.dto.TodoDtos.TodoResponse;
import app.todo.model.Todo;
import app.todo.model.User;
import app.todo.repository.TodoRepository;
import app.todo.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = "*")
public class TodoController {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    public TodoController(TodoRepository todoRepository, UserRepository userRepository) {
        this.todoRepository = todoRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<TodoResponse> getAllTodos(Authentication auth) {
        return todoRepository.findByUserEmail(auth.getName())
                .stream()
                .map(TodoResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getTodoById(@PathVariable Long id, Authentication auth) {
        return todoRepository.findByIdAndUserEmail(id, auth.getName())
                .map(TodoResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TodoResponse createTodo(@RequestBody TodoRequest req, Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        Todo todo = new Todo();
        todo.setTitle(req.title());
        todo.setCompleted(req.completed());
        todo.setUser(user);
        return TodoResponse.from(todoRepository.save(todo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> updateTodo(@PathVariable Long id,
                                                   @RequestBody TodoRequest req,
                                                   Authentication auth) {
        return todoRepository.findByIdAndUserEmail(id, auth.getName())
                .map(existing -> {
                    existing.setTitle(req.title());
                    existing.setCompleted(req.completed());
                    return ResponseEntity.ok(TodoResponse.from(todoRepository.save(existing)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id, Authentication auth) {
        return todoRepository.findByIdAndUserEmail(id, auth.getName())
                .map(todo -> {
                    todoRepository.delete(todo);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
