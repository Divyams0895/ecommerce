package com.app.ecommerce.controller;

import com.app.ecommerce.dto.UserRequest;
import com.app.ecommerce.dto.UserResponse;
import com.app.ecommerce.model.User;
import com.app.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/")
public class UserController {

    private final UserService userService;

    // @RequestMapping(value="/api/users", method=RequestMethod.GET)
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(){
        //return ResponseEntity.ok(userService.fetchAllUsers()); OR use below method
        return new ResponseEntity<>(userService.fetchAllUsers(),HttpStatus.OK);
    }


    // @RequestMapping(value="/api/users/{id}", method=RequestMethod.GET)
    @GetMapping("{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id){
//        User user=userService.fetchUser(id);
//        if(user==null)
//            return ResponseEntity.notFound().build();
//        return ResponseEntity.ok(user);
        return userService.fetchUser(id)
                .map(ResponseEntity::ok)
                .orElseGet(()->ResponseEntity.notFound().build());
    }


    //@RequestMapping(value="/api/users", method=RequestMethod.POST)
    @PostMapping
    public ResponseEntity<String> createUser(@RequestBody UserRequest userRequest){
        userService.addUser(userRequest);
        return ResponseEntity.ok("User added successfully");
    }

   // @RequestMapping(value="/api/users/{id}", method=RequestMethod.PUT)
    @PutMapping("{id}")
    public ResponseEntity<String> updateUser(@PathVariable Long id,@RequestBody UserRequest updateUserRequest){
        boolean updated=userService.updateUser(id,updateUserRequest);
        if(updated)
            return ResponseEntity.ok("User updated successfully");
        return ResponseEntity.notFound().build();
    }
}
