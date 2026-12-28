package com.enerlytics.userservice.controller;


import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.enerlytics.userservice.dto.UserDto;
import com.enerlytics.userservice.entity.User;
import com.enerlytics.userservice.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@OpenAPIDefinition(info = @Info(title = "Enerlytics User API", version = "v1",
        description = "Manage profiles and energy alert preferences."))
@Tag(name = "User")
@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    private UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    @Operation(summary = "Register a user")
    @ApiResponse(responseCode = "201", description = "Created profile with its assigned ID", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto userDto){

        UserDto created = userService.createUser(userDto);

        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @Operation(summary = "Get a user profile")
    @ApiResponse(responseCode = "200", description = "Profile and alert settings", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@Parameter(description = "User ID", example = "1") @PathVariable Long id){
        UserDto userDto = userService.getUserById(id);
        if(userDto == null){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(userDto);
    }

    @Operation(summary = "Replace profile and alert settings")
    @ApiResponse(responseCode = "200", description = "User Updated Successfully", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(@Parameter(description = "User ID", example = "1") @PathVariable Long id, @RequestBody UserDto userDto){
        try {

            userService.updateUser(id, userDto);
            return ResponseEntity.ok("User Updated Successfully");

        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @Operation(summary = "Delete a user")
    @ApiResponse(responseCode = "204", description = "Profile deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "Malformed request or invalid parameter format", content = @Content)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@Parameter(description = "User ID", example = "1") @PathVariable Long id){
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

}
