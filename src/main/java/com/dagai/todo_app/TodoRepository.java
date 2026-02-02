package com.dagai.todo_app;

import java.util.List;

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

    @Transactional
    @Query(value = """
        SELECT * FROM todo_entity 
        WHERE title_name = :title_name 
        """, nativeQuery = true)
    List<TodoEntity> findByTitle(@Param("title_name") String title);

    List<TodoEntity> findByStatus(TodoStatus status);

    @Query(value = """
    SELECT * FROM todo_entity 
    WHERE status != 'Cancelled' 
    ORDER BY status ASC, id DESC
    """, nativeQuery = true)
    List<TodoEntity> findAllActiveSorted();

    List<TodoEntity> findAllByUserId(Long userId);
}
