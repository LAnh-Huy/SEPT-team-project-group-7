package com.rentmate.tenant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TenantServiceImpl implements TenantService{
    
    @Autowired
    private TenantRepository tenantRepository;
}
