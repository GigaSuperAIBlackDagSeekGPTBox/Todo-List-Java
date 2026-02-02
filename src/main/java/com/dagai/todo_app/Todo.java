package com.dagai.todo_app;

import java.time.LocalDateTime;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;

public record Todo(    
    @Null
    Long id,

    @NotNull
    String titleName,

    @NotNull
    String description,

    TodoStatus status,

    @FutureOrPresent
    @Null
    LocalDateTime createdAt,

    @FutureOrPresent
    @Null
    LocalDateTime modifiedAt
) {

}
