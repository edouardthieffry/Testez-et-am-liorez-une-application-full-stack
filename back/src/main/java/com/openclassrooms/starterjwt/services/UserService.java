package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.exception.UnauthorizedException;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean register(String email, String lastName, String firstName, String password) {
        if (this.userRepository.existsByEmail(email)) {
            return false;
        }

        User user = new User(email, lastName, firstName, this.passwordEncoder.encode(password), false);
        this.userRepository.save(user);
        return true;
    }

    public boolean isAdmin(String email) {
        return this.userRepository.findByEmail(email)
                .map(User::isAdmin)
                .orElse(false);
    }

    public void deleteUser(Long id, String authenticatedEmail) {
        User user = getById(id);
        if (!user.getEmail().equals(authenticatedEmail)) {
            throw new UnauthorizedException();
        }

        this.userRepository.delete(user);
    }

    /** Nullable lookup retained for mapper use when resolving optional session user references. */
    public User findById(Long id) {
        return this.userRepository.findById(id).orElse(null);
    }

    public User getById(Long id) {
        return this.userRepository.findById(id).orElseThrow(NotFoundException::new);
    }
}
