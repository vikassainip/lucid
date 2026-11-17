package com.lucid.api.controller;

import com.lucid.core.service.friend.FriendsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/friends")
@CrossOrigin(
        origins = "http://localhost:63342",
        allowedHeaders = "*"
)
public class FriendsController {

    private static final Logger logger = LoggerFactory.getLogger(FriendsController.class);

    private final FriendsService friendsService;

    public FriendsController(FriendsService friendsService) {
        this.friendsService = friendsService;
    }

    @PostMapping(
            value = "/add",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> addFriend(Principal principal,
                                            @RequestParam("friendName") String friendUsername) {
        try {
            logger.info("User {} is trying to add {} as a friend.", principal.getName(), friendUsername);
            friendsService.addFriend(principal.getName(), friendUsername);
            logger.info("User {} successfully sent a friend request to {}.", principal.getName(), friendUsername);
            return ResponseEntity.status(HttpStatus.CREATED).body("Friend request sent");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping(
            value = "/accept",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> acceptFriendRequest(Principal principal,
                                                      @RequestParam("friendName") String friendUsername) {
        try {
            logger.info("User {} is accepting the pending friend request from {}.", principal.getName(), friendUsername);
            friendsService.acceptFriendRequest(principal.getName(), friendUsername);
            logger.info("User {} successfully accepted the friend request from {}.", principal.getName(), friendUsername);
            return ResponseEntity.ok("Friend request accepted");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping(
            value = "/remove",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> removeFriend(Principal principal,
                                               @RequestParam("friendName") String friendUsername) {
        try {
            logger.info("User {} is trying to remove {} from friends.", principal.getName(), friendUsername);
            friendsService.removeFriend(principal.getName(), friendUsername);
            return ResponseEntity.ok("Friend removed");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping(
            value = "/list",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<String>> listFriends(Principal principal) {
        logger.info("User {} is requesting their friends list.", principal.getName());
        return ResponseEntity.ok(friendsService.listFriends(principal.getName()));
    }

    @GetMapping(
            value = "/list/pending",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<String>> listFriendsPending(Principal principal) {
        logger.info("User {} is requesting their friends list.", principal.getName());
        return ResponseEntity.ok(friendsService.listFriendsPending(principal.getName()));
    }
}
