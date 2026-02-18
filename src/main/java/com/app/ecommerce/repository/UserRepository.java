package com.app.ecommerce.repository;

import com.app.ecommerce.model.CartItem;
import com.app.ecommerce.model.User;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {


}
