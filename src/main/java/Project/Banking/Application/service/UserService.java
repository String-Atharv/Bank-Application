package Project.Banking.Application.service;

import Project.Banking.Application.model.User;
import Project.Banking.Application.dto.RegistrationRequest;

public interface UserService {
    User registerUser(RegistrationRequest registrationRequest); // This should accept RegistrationRequest
    User findByEmail(String email);
    boolean userExists(String email);
}