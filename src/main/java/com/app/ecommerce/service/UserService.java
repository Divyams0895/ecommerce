package com.app.ecommerce.service;

import com.app.ecommerce.model.User;
import com.app.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public List<User> fetchAllUsers() {
        return userRepository.findAll();
    }

    public void addUser(User user) {
        userRepository.save(user);
    }

    public Optional<User> fetchUser(Long id) {
        return userRepository.findById(id);
    }

    public boolean updateUser(Long id,User currentUser) {
       return userRepository.findById(id)
               .map(existingUser-> {
                   existingUser.setFirstName(currentUser.getFirstName());
                   existingUser.setLastName(currentUser.getLastName());
                   userRepository.save(existingUser);
                   return true;
               }).orElse(false);
    }
}
