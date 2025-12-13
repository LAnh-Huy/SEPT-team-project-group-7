package com.rentmate.tenant;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public interface TenantService {

    List<Tenant> getAllTenants();

    Tenant save(Tenant entity);

    Tenant update(Long id, Tenant entityDetials) throws Exception;
}
