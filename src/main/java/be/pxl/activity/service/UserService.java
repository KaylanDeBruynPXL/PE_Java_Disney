package be.pxl.activity.service;
import be.pxl.activity.api.dto.UserDTO;
import be.pxl.activity.api.dto.UserRequest;
import be.pxl.activity.api.dto.UserStatsDTO;
import be.pxl.activity.api.dto.UserUpdateRequest;
public interface UserService {
    UserDTO registerUser(UserRequest request);
    UserDTO updateUser(Long id, UserUpdateRequest request, String authenticatedEmail);
    UserStatsDTO getUserStatistics(String authenticatedEmail);
}