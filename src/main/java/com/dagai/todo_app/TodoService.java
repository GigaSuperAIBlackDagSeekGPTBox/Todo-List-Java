package com.dagai.todo_app;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.persistence.EntityNotFoundException;

@Service
public class TodoService {
    private static final Logger log = LoggerFactory.getLogger(TodoController.class);

    private final TodoRepository repository;

    private final UserRepository userRepository;

    TodoService(TodoRepository repository, UserRepository userRepository){
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public List<Todo> getAllTodo(){
        List<TodoEntity> allEntities = repository.findAllByUserId(getCurrentUser().getId());

        return allEntities.stream()
                .map(this::toDomainTodo).toList();
    }

    public Todo getTodoById(Long id){
        TodoEntity todoEntity = repository.findById(id).
            orElseThrow(() -> new EntityNotFoundException("Not found todo with id: " + id));

        return toDomainTodo(todoEntity);
    }

    public List<Todo> getTodoByTitle(String title) {
        List<TodoEntity> allEntities = repository.findByTitle(title);
        
        if (allEntities.isEmpty()) {
            throw new EntityNotFoundException("Not found todo with title: " + title);
        }

        return allEntities.stream()
                .map(this::toDomainTodo)
                .toList();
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
            LocalDateTime.now(),
            LocalDateTime.now(),
            getCurrentUser()
        );

        var saveEntity = repository.save(entityToSave);

        return toDomainTodo(saveEntity);
    }

    public void cancelTodo(Long id){
        var todo = repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Not found todo with id: " + id));

        CheckOwnership(todo);

        if(todo.getStatus() == TodoStatus.Cancelled){
            throw new IllegalArgumentException("Task is already cancelled!");
        }

        repository.setStatus(id, TodoStatus.Cancelled);
    }

    
    public void doneTodo(Long id){
        var todo = repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Not found todo with id: " + id));

        CheckOwnership(todo);
        
        if(todo.getStatus() == TodoStatus.Done){
            throw new IllegalArgumentException("Task is already done!");
        }

        repository.setStatus(id, TodoStatus.Done);
    }

    public void deleteTodo(Long id){
        var todo = repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Not found todo with id: " + id));

        CheckOwnership(todo);

        repository.deleteById(id);
    }

    public Todo updateTodo(
        Long id,
        Todo todoToUpdate
    ){

        var repositoryEntity = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Not found reservation with id: " + id));

        CheckOwnership(repositoryEntity);

        if(repositoryEntity.getStatus() != TodoStatus.Todo){
            log.info("Incoming status: {}", todoToUpdate.status());
            throw new IllegalStateException("Status should be Todo");
        }

        repositoryEntity.setTitleName(todoToUpdate.titleName());
        repositoryEntity.setDescription(todoToUpdate.description());
        
        var savedEntity = repository.save(repositoryEntity);
        return toDomainTodo(savedEntity);
    }

    private Todo toDomainTodo(
        TodoEntity todoEntity
    ){
        return new Todo(
            todoEntity.getId(),
            todoEntity.getTitleName(),
            todoEntity.getDescription(),
            todoEntity.getStatus(),
            todoEntity.getCreatedAt(),
            todoEntity.getModifiedAt()
        );
    }

    private UserEntity getCurrentUser() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        return userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new EntityNotFoundException("Текущий пользователь не найден в базе"));
    }

    private void CheckOwnership(TodoEntity todo){
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext()
            .getAuthentication().getPrincipal();

        if(!todo.getUser().getId().equals(userDetails.getId())){
            throw new AccessDeniedException("Вы не имеете прав на эту задачу!");
        }
    }
}
