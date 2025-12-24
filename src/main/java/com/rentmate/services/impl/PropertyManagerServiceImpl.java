package com.rentmate.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rentmate.repositories.PropertyManagerRepository;
import com.rentmate.services.PropertyManagerService;

@Service
public class PropertyManagerServiceImpl implements PropertyManagerService {

    @Autowired
    private PropertyManagerRepository propertyManagerRepository;
}
