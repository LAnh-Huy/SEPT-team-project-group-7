package com.rentmate.propertymanager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PropertyManagerServiceImpl implements PropertyManagerService {
    @Autowired
    private PropertyManagerRepository propertyManagerRepository;
}
