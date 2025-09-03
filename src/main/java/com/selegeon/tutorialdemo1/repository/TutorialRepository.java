package com.selegeon.tutorialdemo1.repository;

import com.selegeon.tutorialdemo1.model.Tutorial;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TutorialRepository extends JpaRepository<Tutorial, Long> {
    List<Tutorial> findAll(Sort sort);
    List<Tutorial> findByIsPublished(boolean isPublished);
    List<Tutorial> findByTitleContaining(String title);
    List<Tutorial> findTutorialsByTagsId(Long tagId);
}
