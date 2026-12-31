package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

// handle requests to http://localhost:8080/profile
// only logged in users can see or update their profile
@RestController
@RequestMapping("profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController {
    private ProfileService profileService;
    private UserService userService;

    // initialize both services
    @Autowired
    public ProfileController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }

    // get the user's profile, return 404 if not found
    @GetMapping
    public ResponseEntity<Profile> getProfile(Principal principal) {
        // get the logged in user
        User user = userService.getByUserName(principal.getName());

        // get the user's profile
        Profile profile = profileService.getByUserId(user.getId());

        // check if profile was found
        if (profile == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(profile);
    }

    // update the user's profile and return it, return 404 if not found
    @PutMapping
    public ResponseEntity<Profile> updateProfile(@RequestBody Profile profile, Principal principal) {
        // get the logged in user
        User user = userService.getByUserName(principal.getName());

        // update the user's profile
        Profile updatedProfile = profileService.update(user.getId(), profile);

        // check if profile was found
        if (updatedProfile == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedProfile);
    }
}
