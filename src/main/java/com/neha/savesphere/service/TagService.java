package com.neha.savesphere.service;

import com.neha.savesphere.model.Tag;
import com.neha.savesphere.model.User;
import com.neha.savesphere.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;

    public List<Tag> getTags(User user) {
        return tagRepository.findByUserOrderByNameAsc(user);
    }

    @Transactional
    public Tag getOrCreate(User user, String name, String color) {
        return tagRepository.findByUserAndName(user, name.trim())
                .orElseGet(() -> tagRepository.save(
                        Tag.builder().user(user).name(name.trim())
                                .color(color != null ? color : "#6366f1").build()));
    }

    @Transactional
    public void delete(Long id, User user) {
        Tag tag = tagRepository.findById(id)
                .filter(t -> t.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Tag not found"));
        tagRepository.delete(tag);
    }
}
