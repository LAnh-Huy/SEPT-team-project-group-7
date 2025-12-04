package com.rentmate.propertymanager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PropertyManagerController {
    @Autowired
    private PropertyManagerService propertyManagerService;
}
