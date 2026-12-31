package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

import java.util.Optional;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    // get profile by user id, return null if not found
    public Profile getByUserId(int userId) {
        // search for the profile
        Optional<Profile> profile = profileRepository.findById(userId);

        // check if profile was found
        if (profile.isEmpty()) {
            return null;
        }

        return profile.get();
    }

    // update profile and return it, return null if not found
    public Profile update(int userId, Profile profile) {
        // get the profile from the database
        Profile existingProfile = getByUserId(userId);

        // check if profile was found
        if (existingProfile == null) {
            return null;
        }

        // set the new name and contact information
        existingProfile.setFirstName(profile.getFirstName());
        existingProfile.setLastName(profile.getLastName());
        existingProfile.setPhone(profile.getPhone());
        existingProfile.setEmail(profile.getEmail());

        // set the new address
        existingProfile.setAddress(profile.getAddress());
        existingProfile.setCity(profile.getCity());
        existingProfile.setState(profile.getState());
        existingProfile.setZip(profile.getZip());

        // save to database
        return profileRepository.save(existingProfile);
    }
}
