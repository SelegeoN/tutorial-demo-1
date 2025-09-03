package com.selegeon.tutorialdemo1.repository;

import com.selegeon.tutorialdemo1.model.Comment;
import com.selegeon.tutorialdemo1.model.Tutorial;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByTutorialId(Long tutorialId, Sort sort);

    @Transactional
    void deleteByTutorialId(Long tutorialId);
}
