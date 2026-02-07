package com.userService.service;


import com.userService.dto.UserChangedPassword;
import com.userService.dto.UserRequest;
import com.userService.dto.UserResponse;
import com.userService.entity.UserEntity;
import com.userService.exceptionHandler.ResourceNotFoundException;
import com.userService.exceptionHandler.ValidationException;
import com.userService.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(){
        log.info("Fetching all users from the database");
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(String id){
        log.info("Fetching user by id: {}", id);
        UserEntity user = userRepository.findById(Long.parseLong(id))
                .orElseThrow(()-> new ResourceNotFoundException("User not found with id: " + id));
        return mapToResponse(user);
    }


    @Transactional
    public UserResponse  createUser(UserRequest request){
        log.info("Creating user whit email: {}", request.getEmail());

        if(userRepository.existsByEmail(request.getEmail())){
            throw  new ValidationException("Email already in use"+ request.getEmail());
        }

        UserEntity user = UserEntity.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        UserEntity savedUser = userRepository.save(user);
        log.info("User created whit id: {}", savedUser.getId());

        return  mapToResponse(savedUser);
    }

    @Transactional
    public UserResponse updateUser(String id, UserRequest request){
        log.info("Updating user with email: {}", request.getEmail());

        UserEntity user = userRepository.findById(Long.parseLong(id))
                .orElseThrow(()-> new ResourceNotFoundException("User not found with id: " + id));

        if(!user.getEmail().equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())){
            throw  new ValidationException("Email already in use"+ request.getEmail());
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());

        UserEntity updatedUser = userRepository.save(user);
        log.info("User updated with id: {}", updatedUser.getId());

        return mapToResponse(updatedUser);
    }

    @Transactional
    public UserResponse changePassword(String id, UserChangedPassword request){
        log.info("Updating user with id: {}", id);

        UserEntity user = userRepository.findById(Long.parseLong(id))
                .orElseThrow(()-> new ResourceNotFoundException("User not found with id: " + id));

        user.setPassword(passwordEncoder.encode(request.getPassword()));

        UserEntity updatedUser = userRepository.save(user);
        log.info("User updated with id: {}", updatedUser.getId());

        return mapToResponse(updatedUser);
    }

    @Transactional
    public void deleteUser(String id){
        log.info("Deleting user with id: {}", id);

        UserEntity user = userRepository.findById(Long.parseLong(id))
                .orElseThrow(()-> new ResourceNotFoundException("User not found with id: " + id));

        userRepository.delete(user);
        log.info("User deleted with id: {}", id);
    }

    private UserResponse mapToResponse(UserEntity userEntity) {
        return UserResponse.builder()
                .id(userEntity.getId().toString())
                .name(userEntity.getName())
                .email(userEntity.getEmail())
                .role(userEntity.getRole())
                .active(userEntity.isActive())
                .createdAt(userEntity.getCreatedAt())
                .updatedAt(userEntity.getUpdatedAt())
                .build();
    }
}
