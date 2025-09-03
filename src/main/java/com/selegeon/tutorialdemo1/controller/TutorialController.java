package com.selegeon.tutorialdemo1.controller;

import com.selegeon.tutorialdemo1.exception.ResourceNotFoundException;
import com.selegeon.tutorialdemo1.model.Tutorial;
import com.selegeon.tutorialdemo1.repository.TutorialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/v1/api")
public class TutorialController {

    @Autowired
    TutorialRepository tutorialRepository;

    @GetMapping("/tutorials")
    public ResponseEntity<List<Tutorial>> findAll(@RequestParam(required = false) String title,
                                                  @RequestParam(required = false) String published) {
        try {
            List<Tutorial> tutorials = new ArrayList<>();

            if (title != null) {
                tutorials.addAll(tutorialRepository.findByTitleContaining(title));
            } else if (Objects.equals(published, "true")) {
                tutorials.addAll(tutorialRepository.findByIsPublished(true));
            } else if (Objects.equals(published, "false")) {
                tutorials.addAll(tutorialRepository.findByIsPublished(false));
            }
            else {
                tutorials.addAll(tutorialRepository.findAll(Sort.by(Sort.Direction.ASC, "id")));
            }

            if(tutorials.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(tutorials, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("tutorials/{id}")
    public ResponseEntity<Tutorial> findById(@PathVariable("id") Long id) {
        Tutorial tutorial = tutorialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Not found Tutorial with id = " + id));
        return new ResponseEntity<>(tutorial, HttpStatus.OK);
    }

    @PostMapping("/tutorials")
    public ResponseEntity<Tutorial> createTutorial(@RequestBody Tutorial tutorial) {
        try{
            Tutorial newTutorial = tutorialRepository.
                    save(new Tutorial(tutorial.getTitle(), tutorial.getDescription(), false));
            return new ResponseEntity<>(newTutorial, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/tutorials/{id}")
    public ResponseEntity<Tutorial> updateTutorial(@RequestBody Tutorial tutorial, @PathVariable("id") Long id) {
        Optional<Tutorial> tutorialOptional = tutorialRepository.findById(id);
        if (tutorialOptional.isPresent()) {
            Tutorial newTutorial = tutorialOptional.get();
            newTutorial.setTitle(tutorial.getTitle());
            newTutorial.setDescription(tutorial.getDescription());
            newTutorial.setPublished(tutorial.isPublished());
            return new ResponseEntity<>(tutorialRepository.save(newTutorial), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/tutorials/{id}/publication")
    public ResponseEntity<Tutorial> updateTutorialStatus(@PathVariable("id") Long id) {
        Optional<Tutorial> tutorialOptional = tutorialRepository.findById(id);
        if (tutorialOptional.isPresent()) {
            Tutorial tutorial = tutorialOptional.get();
            tutorial.setPublished(!tutorial.isPublished());
            return new ResponseEntity<>(tutorialRepository.save(tutorial), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/tutorials/{id}")
    public ResponseEntity<Tutorial> deleteTutorial(@PathVariable("id") Long id) {
        try{
            tutorialRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
