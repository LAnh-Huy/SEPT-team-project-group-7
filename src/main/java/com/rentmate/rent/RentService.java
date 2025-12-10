package com.rentmate.rent;

import com.rentmate.services.CrudServiceInterface;
import com.rentmate.user.User;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public interface RentService extends CrudServiceInterface<Rent,RentDto,Long> {
    List<User> getAllUsers();
}
