package app.todo.repository;

import app.todo.model.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findByUserEmail(String email);
    Optional<Todo> findByIdAndUserEmail(Long id, String email);
}
