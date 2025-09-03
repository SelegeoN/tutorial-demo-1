package com.selegeon.tutorialdemo1.controller;

import com.selegeon.tutorialdemo1.exception.ResourceNotFoundException;
import com.selegeon.tutorialdemo1.model.Comment;
import com.selegeon.tutorialdemo1.model.Tutorial;
import com.selegeon.tutorialdemo1.repository.CommentRepository;
import com.selegeon.tutorialdemo1.repository.TutorialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("/v1/api")
public class CommentController {

    private final TutorialRepository tutorialRepository;
    private final CommentRepository commentRepository;

    public CommentController(TutorialRepository tutorialRepository, CommentRepository commentRepository) {
        this.tutorialRepository = tutorialRepository;
        this.commentRepository = commentRepository;
    }

    @GetMapping("/tutorials/{tutorialId}/comments")
    public ResponseEntity<List<Comment>> getCommentsByTutorialId(@PathVariable Long tutorialId) {
        if(!tutorialRepository.existsById(tutorialId)) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        List<Comment> comments = commentRepository.findByTutorialId(tutorialId, Sort.by(Sort.Direction.ASC, "id"));
        return new ResponseEntity<>(comments, HttpStatus.OK);
    }

    @GetMapping("/comments/{id}")
    public ResponseEntity<Comment> getCommentById(@PathVariable Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Comment not found: " + id));

        return new ResponseEntity<>(comment, HttpStatus.OK);
    }

    @PostMapping("/tutorials/{tutorialId}/comments")
    public ResponseEntity<Comment> addComment(@PathVariable Long tutorialId,
                                              @RequestBody Comment comment) {
        Comment newComment = tutorialRepository.findById(tutorialId)
                .map(tutorial -> {
                    comment.setTutorial(tutorial);
                    return commentRepository.save(comment);
                }).orElseThrow(()->new ResourceNotFoundException("Tutorial not found: " + tutorialId));

        return new ResponseEntity<>(newComment, HttpStatus.OK);
    }

    @PutMapping("/comments/{id}")
    public ResponseEntity<Comment> updateComment(@PathVariable Long id, @RequestBody Comment comment) {
        Comment updatedComment = commentRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Comment not found: " + id));

        updatedComment.setContent(comment.getContent());
        return new ResponseEntity<>(commentRepository.save(updatedComment), HttpStatus.OK);
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Comment> deleteComment(@PathVariable Long id) {
        try{
            commentRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception ex) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/tutorials/{tutorialId}/comments")
    public ResponseEntity<List<Comment>> deleteCommentsByTutorialId(@PathVariable Long tutorialId) {
        if(!tutorialRepository.existsById(tutorialId)) {
            throw new ResourceNotFoundException("Tutorial not found: " + tutorialId);
        }
        try{
            commentRepository.deleteByTutorialId(tutorialId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception ex) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

  }
