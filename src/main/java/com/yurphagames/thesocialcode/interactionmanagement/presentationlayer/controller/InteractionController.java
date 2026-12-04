
package com.yurphagames.thesocialcode.interactionmanagement.presentationlayer.controller;

import com.yurphagames.thesocialcode.interactionmanagement.datamappinglayer.InteractionMapper;
import com.yurphagames.thesocialcode.interactionmanagement.presentationlayer.models.CommentInteractionResponseModel;
import com.yurphagames.thesocialcode.interactionmanagement.buisinesslogiclayer.service.InteractionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/interactions")
public class InteractionController {

    private final InteractionService interactionService;
    private final InteractionMapper mapper;

    public InteractionController(InteractionService service, InteractionMapper mapper) {
        this.interactionService = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<List<CommentInteractionResponseModel>> getAll() {
        return ResponseEntity.ok(
                mapper.entityToResponseModelList(interactionService.getAll())
        );
    }

    @GetMapping("/filter/comments")
    public ResponseEntity<List<CommentInteractionResponseModel>> getAllBySearchTitle(
            @RequestParam String searchTitle
    ) {
        return ResponseEntity.ok(
                mapper.entityToResponseModelList(interactionService.getAllBySearchTitle(searchTitle))
        );
    }

    @PostMapping("/follow")
    public ResponseEntity<String> follow(
            @RequestParam String iuh,
            @RequestParam String puh
    ) {
        interactionService.Follow(iuh, puh);
        return ResponseEntity.ok("User follow task success");
    }

    @GetMapping("/isFollowing")
    public ResponseEntity<Boolean> isFollowing(
            @RequestParam String iuh,
            @RequestParam String puh
    ) {
        return ResponseEntity.ok(interactionService.isFollowing(iuh, puh));
    }

    @PostMapping("/like")
    public ResponseEntity<String> like(
            @RequestParam String iuh,
            @RequestParam String puh,
            @RequestParam String searchTitle
    ) {
        interactionService.Like(iuh, puh, searchTitle);
        return ResponseEntity.ok("Post like task success");
    }

    @GetMapping("/isLike")
    public ResponseEntity<Boolean> isLike(
            @RequestParam String iuh,
            @RequestParam String puh,
            @RequestParam String searchTitle
    ) {
        return ResponseEntity.ok(interactionService.isLike(iuh, puh, searchTitle));
    }

    @PostMapping("/comment")
    public ResponseEntity<String> comment(
            @RequestParam String iuh,
            @RequestParam String puh,
            @RequestParam String searchTitle,
            @RequestParam String comment
    ) {
        interactionService.Comment(iuh, puh, searchTitle, comment);
        return ResponseEntity.ok("Comment task success");
    }

    @GetMapping("/isComment")
    public ResponseEntity<Boolean> isComment(
            @RequestParam String iuh,
            @RequestParam String puh
    ) {
        return ResponseEntity.ok(interactionService.isComment(iuh, puh));
    }

    @DeleteMapping("/comment/del")
    public ResponseEntity<String> delComment(@RequestParam Integer cmid) {
        System.out.println("DELETE REQUEST RECEIVED - cmid: " + cmid);

        interactionService.deleteComment(cmid);

        System.out.println("DELETE COMPLETED - cmid: " + cmid);

        return ResponseEntity.ok("Deleted comment with ID: " + cmid);
    }

    @PostMapping("/view")
    public ResponseEntity<String> view(@RequestParam String searchTitle) {
        return ResponseEntity.ok(interactionService.view(searchTitle));
    }
}
