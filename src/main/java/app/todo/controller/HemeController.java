package app.todo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HemeController {
    public record MessageResponse(String message) {}

    @GetMapping("")
    public MessageResponse home(){
        return new MessageResponse("Hello from Spring Boot");
    }
}
