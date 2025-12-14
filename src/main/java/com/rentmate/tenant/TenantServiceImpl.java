package com.rentmate.tenant;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rentmate.user.User.UserType;

@Service
public class TenantServiceImpl implements TenantService{
    
    @Autowired
    private TenantRepository tenantRepository;

   
    public List<Tenant> getAllTenants(){
        return tenantRepository.findAll();
    }

    public Tenant save(Tenant entity){
        entity.setUserType(UserType.TENANT);
        return tenantRepository.save(entity);
    }

    public Tenant update(Long id, Tenant entityDetials) throws Exception {
        Tenant tenant = tenantRepository.findById(id)
                        .orElseThrow(() -> new Exception("Tenant with id not found:"));
        tenant.setEmail(entityDetials.getEmail());
        tenant.setFirstName(entityDetials.getFirstName());
        tenant.setLastName(entityDetials.getLastName());
        tenant.setPhoneNumber(entityDetials.getPhoneNumber());
        tenant.setProfileImageUrl(entityDetials.getProfileImageUrl());

        return tenantRepository.save(tenant);        
    }
}
