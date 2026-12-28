package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService {
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    // used by authentication controller when a new user registers
    public Profile create(Profile profile) {
        return profileRepository.save(profile);
    }

    // find the profile belonging to the given userId (or null if missing)
    public Profile getByUserId(int userId) {
        return profileRepository.findById(userId).orElse(null);
    }

    // updates only the editable profile fields for the logged in userid
    public Profile update(int userId, Profile profile) {
        Profile existing = profileRepository.findById(userId).orElse(null);
        if (existing == null)
            return null;

        // keep existing.userId unchanged so a user cannot overwrite someone else's profile
        existing.setFirstName(profile.getFirstName());
        existing.setLastName(profile.getLastName());
        existing.setPhone(profile.getPhone());
        existing.setEmail(profile.getEmail());
        existing.setAddress(profile.getAddress());
        existing.setCity(profile.getCity());
        existing.setState(profile.getState());
        existing.setZip(profile.getZip());

        return profileRepository.save(existing);
    }
}


