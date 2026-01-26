package com.dagai.todo_app;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;





@RestController
@RequestMapping("/todo")
@CrossOrigin(origins = "*")
public class TodoController {

    private final TodoRepository todoRepository;
    private static final Logger log = LoggerFactory.getLogger(TodoController.class);

    private final TodoService todoService;

    public TodoController(TodoService todoService, TodoRepository todoRepository){
        this.todoService = todoService;
        this.todoRepository = todoRepository;
    }

    @GetMapping
    public ResponseEntity<List<Todo>> getAllTodo() {
        log.info("getAllTodo Started");
        return ResponseEntity.status(HttpStatus.OK)
            .body(todoService.getAllTodo());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Todo> getTodoById(@PathVariable("id") Long id) {
        log.info("Search by id: {}", id);
        return ResponseEntity.status(HttpStatus.OK)
            .body(todoService.getTodoById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Todo>> getTodoByTitle(@RequestParam("title") String title) {
        log.info("Search by title: {}", title);
        return ResponseEntity.ok(todoService.getTodoByTitle(title));
    }
    
    @PostMapping
    public ResponseEntity<Todo> createTodo(@RequestBody @Valid Todo todoToCreate) {
        log.info("Пришел объект: {}", todoToCreate);
        return ResponseEntity.status(HttpStatus.OK)
            .body(todoService.createTodo(todoToCreate));
    }

    @PatchMapping("/{id}/status/cancel")
    public ResponseEntity<Void> cancelTodo(
        @PathVariable Long id
    ){
        log.info("Cancel todo with id: {}", id);
        todoService.cancelTodo(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/status/done")
    public ResponseEntity<Void> doneTodo(@PathVariable Long id){
        todoService.doneTodo(id);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(
        @PathVariable Long id
    ){
        log.info("Delete todo with id: {}", id);
        todoService.deleteTodo(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Todo> updateTodo(@PathVariable Long id, @RequestBody Todo todoToUpdate) {
        log.info("log called updateReservations with id={}, reservationToUpdate={}",
                id, todoToUpdate);

        var update = todoService.updateTodo(id, todoToUpdate);
        
        return ResponseEntity.ok(update);
    }
    

}
