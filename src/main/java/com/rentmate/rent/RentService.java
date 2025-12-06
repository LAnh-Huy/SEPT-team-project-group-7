package com.rentmate.rent;

import com.rentmate.user.User;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RentService {
    private final RentRepository rentRepository;
    public RentService(RentRepository rentRepository) {
        this.rentRepository = rentRepository;
    }

    public List<User> getAllUsers() {
        return rentRepository.findAll();
    }
}
