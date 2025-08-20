package com.thomasscott.catalogue.security.service;

import com.thomasscott.catalogue.security.dtos.UserDTO;
import com.thomasscott.catalogue.security.dtos.request.LoginRequest;
import com.thomasscott.catalogue.security.dtos.request.SignUpRequest;
import com.thomasscott.catalogue.security.dtos.response.UserResponseDTO;
import java.util.List;

public interface UserService {
    UserDTO signup(SignUpRequest signUpRequest);

    UserDTO login(LoginRequest loginRequest);

    List<UserResponseDTO> getAllUsers();
}
