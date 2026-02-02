package com.dagai.todo_app;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);

    @EntityGraph(attributePaths = {"todos"})
    List<UserEntity> findAll();

    @EntityGraph(attributePaths = {"todos"})
    Optional<UserEntity> findById(Long id);

    Optional<UserEntity> findByUsername(String username);

    Boolean existsUsersByUsername(String username);
    Boolean existsUsersByEmail(String email);
}
