package app.todo.dto;

import app.todo.model.Todo;

public class TodoDtos {

    public record TodoRequest(String title, boolean completed) {}

    public record TodoResponse(Long id, String title, boolean completed) {
        public static TodoResponse from(Todo todo) {
            return new TodoResponse(todo.getId(), todo.getTitle(), todo.isCompleted());
        }
    }
}
