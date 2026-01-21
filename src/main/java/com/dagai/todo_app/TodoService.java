package com.dagai.todo_app;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

@Service
public class TodoService {
    private final TodoRepository repository;

    TodoService(TodoRepository repository){
        this.repository = repository;
    }

    public List<Todo> getAllTodo(){
        List<TodoEntity> allEntities = repository.findAll();

        return allEntities.stream()
                .map(this::toDomainTodo).toList();
    }

    public Todo createTodo(
        @RequestBody Todo todoToCreate
    ){
        if(todoToCreate.status() != null){
            throw new IllegalArgumentException("Status should be empty");
        }

        var entityToSave = new TodoEntity(
            null,
            todoToCreate.titleName(),
            todoToCreate.description(),
            TodoStatus.Todo,
            LocalDateTime.now()
        );

        var saveEntity = repository.save(entityToSave);

        return toDomainTodo(saveEntity);
    }

    private Todo toDomainTodo(
        TodoEntity todoEntity
    ){
        return new Todo(
            todoEntity.getId(),
            todoEntity.getTitleName(),
            todoEntity.getDescription(),
            todoEntity.getStatus(),
            todoEntity.getCreatedAt()
        );
    }
}
