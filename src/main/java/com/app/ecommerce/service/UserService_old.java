package com.app.ecommerce.service;

import com.app.ecommerce.model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService_old {
    private final List<User> userList=new ArrayList<>();
    private Long nextId=1L;

    public List<User> fetchAllUsers() {
        return userList;
    }

    public void addUser(User user) {
        user.setId(nextId++);
        userList.add(user);
    }

    public Optional<User> fetchUser(Long id) {
//        for(User user:userList){
//            if(user.getId().equals(id)){
//                return user;
//            }
//        }
//        return null;
        return userList.stream()
                .filter(user-> user.getId().equals(id))
                .findFirst();
    }

//    public void updateUser(Long id,User user) {
//        for(User users:userList){
//            if(users.getId().equals(id)){
//                users.setFirstName(user.getFirstName());
//                users.setLastName(user.getLastName());
//                userList.add(user);
//            }
//        }
//    }

    public boolean updateUser(Long id,User currentUser) {
       return userList.stream()
               .filter(user-> user.getId().equals(id))
               .findFirst()
               .map(existingUser-> {
                   existingUser.setFirstName(currentUser.getFirstName());
                   existingUser.setLastName(currentUser.getLastName());
                   return true;
               }).orElse(false);
    }
}
