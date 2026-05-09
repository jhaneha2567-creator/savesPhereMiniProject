package com.neha.savesphere.repository;

import com.neha.savesphere.model.Tag;
import com.neha.savesphere.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    List<Tag> findByUserOrderByNameAsc(User user);
    Optional<Tag> findByUserAndName(User user, String name);
}
