package com.dagai.todo_app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface TodoRepository extends JpaRepository<TodoEntity, Long>{
    @Transactional
    @Modifying
    @Query(value = """
        UPDATE TodoEntity r
        SET r.status = :status
        WHERE r.id = :id
        """)
    void setStatus(@Param("id") Long id,
                   @Param("status") TodoStatus todoStatus);
}
