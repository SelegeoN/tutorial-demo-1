package com.selegeon.tutorialdemo1.controller;

import com.selegeon.tutorialdemo1.exception.ResourceNotFoundException;
import com.selegeon.tutorialdemo1.model.Tag;
import com.selegeon.tutorialdemo1.model.Tutorial;
import com.selegeon.tutorialdemo1.repository.TagRepository;
import com.selegeon.tutorialdemo1.repository.TutorialRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/v1/api")
public class TagController {

    private final TutorialRepository tutorialRepository;
    private final TagRepository tagRepository;

    public TagController(TutorialRepository repository, TagRepository tagRepository) {
        this.tutorialRepository = repository;
        this.tagRepository = tagRepository;
    }

    @GetMapping("/tags")
    public ResponseEntity<List<Tag>> findAll() {
        List<Tag> tags = new ArrayList<>(tagRepository.findAll());
        return tags.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(tags);
    }

    @GetMapping("/tutorials/{tutorialId}/tags")
    public ResponseEntity<List<Tag>> findAllByTutorialId(@PathVariable Long tutorialId) {
        if(!tutorialRepository.existsById(tutorialId)) {
            throw new ResourceNotFoundException("Tutorial id " + tutorialId + " not found");
        }
        List<Tag> tags = tagRepository.findTagsByTutorialsId(tutorialId);
        return ResponseEntity.ok(tags);
    }

    @GetMapping("tags/{tagId}/tutorials")
    public ResponseEntity<List<Tutorial>> findAllByTagId(@PathVariable Long tagId) {
        if (!tagRepository.existsById(tagId)) {
           throw new ResourceNotFoundException("Tag " + tagId + " not found");
        }
        List<Tutorial> tutorials = tutorialRepository.findTutorialsByTagsId(tagId);
        return ResponseEntity.ok(tutorials);
    }

    @PostMapping("/tutorials/{tutorialId}/tags")
    public ResponseEntity<Tag> addTag(@PathVariable(value = "tutorialId") Long tutorialId, @RequestBody Tag tagRequest) {
        Tag tag = tutorialRepository.findById(tutorialId)
                .map(tutorial -> {
                    long tagId = tagRequest.getId();

                    if(tagId != 0L){
                        Tag existingTag = tagRepository.findById(tagId)
                                .orElseThrow(() -> new ResourceNotFoundException("Tag " + tagId + " not found"));
                        tutorial.addTag(existingTag);
                        tutorialRepository.save(tutorial);
                        return existingTag;
                    }

                    tutorial.addTag(tagRequest);
                    return tagRepository.save(tagRequest);
                })
                .orElseThrow(()-> new ResourceNotFoundException("Tutorial " + tutorialId + "not found."));

        return new ResponseEntity<>(tag, HttpStatus.CREATED);
    }

    @PutMapping("/tags/{id}")
    public ResponseEntity<Tag> updateTag(@PathVariable(value = "id") Long tagId, @RequestBody Tag tagRequest) {
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new ResourceNotFoundException("Tag " + tagId + " not found"));
        tag.setName(tagRequest.getName());
        return ResponseEntity.ok(tagRepository.save(tag));
    }

    @DeleteMapping("/tutorials/{tutorialId}/tags/{tagId}")
    public ResponseEntity<HttpStatus> deleteTagFromTutorial(@PathVariable(value = "tutorialId") Long tutorialId, @PathVariable Long tagId) {
        Tutorial tutorial = tutorialRepository.findById(tutorialId)
                .orElseThrow(() -> new ResourceNotFoundException("Tutorial " + tutorialId + "not found."));
        tutorial.removeTag(tagId);
        tutorialRepository.save(tutorial);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/tags/{id}")
    public ResponseEntity<HttpStatus> deleteTag(@PathVariable(value = "id") Long tagId) {
        tagRepository.deleteById(tagId);
        return ResponseEntity.ok().build();
    }

}
