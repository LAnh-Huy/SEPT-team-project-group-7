package com.rentmate.tenant;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;




@RestController
public class TenantController {

   
    @Autowired
    private TenantService tenantService;

    @Autowired
    private TenantServiceImpl tenantServiceImpl;

    TenantController(TenantServiceImpl tenantServiceImpl) {
        this.tenantServiceImpl = tenantServiceImpl;
    }

    @PostMapping
    public ResponseEntity<Tenant> createUser(@RequestBody @Valid Tenant tenant){
        return ResponseEntity.ok(tenantServiceImpl.save(tenant));
    }
    @GetMapping
    public ResponseEntity<List<Tenant>> getAllTenants(){
        return ResponseEntity.ok(tenantServiceImpl.getAllTenants());
    }
    /* 
    @PutMapping("/profile")
    public ResponseEntity<> putMethodName(@PathVariable String id, @RequestBody String entity) {
        //TODO: process PUT request
        
        return entity;
    }*/
}
