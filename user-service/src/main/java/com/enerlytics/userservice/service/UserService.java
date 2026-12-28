package com.enerlytics.userservice.service;


import com.enerlytics.userservice.dto.UserDto;
import com.enerlytics.userservice.entity.User;
import com.enerlytics.userservice.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserService {

    private UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }


    public UserDto createUser(UserDto input){

        final User createdUser = User.builder()
                .name(input.getName())
                .address(input.getAddress())
                .email(input.getEmail())
                .surname(input.getSurname())
                .alerting(input.isAlerting())
                .energyAlertingThreshold(input.getEnergyAlertingThreshold())
                .build();

        final User saved = userRepository.save(createdUser);
        return toDto(saved);
    }

    public UserDto getUserById(Long id){
        return userRepository.findById(id).map(this::toDto).orElse(null);
    }

    public void updateUser(Long id, UserDto userDto){
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setName(userDto.getName());
        user.setSurname(userDto.getSurname());
        user.setAlerting(userDto.isAlerting());
        user.setEnergyAlertingThreshold(userDto.getEnergyAlertingThreshold());
        user.setAddress(userDto.getAddress());
        user.setEmail(userDto.getEmail());

        userRepository.save(user);

    }

    public void deleteUser(Long id){
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User Not Found"));
        userRepository.delete(user);
    }

    private UserDto toDto(User user){
        return UserDto.builder()
                .id(user.getId())
                .address(user.getAddress())
                .email(user.getEmail())
                .alerting(user.isAlerting())
                .energyAlertingThreshold(user.getEnergyAlertingThreshold())
                .name(user.getName())
                .surname(user.getSurname())
                .build();
    }

}
