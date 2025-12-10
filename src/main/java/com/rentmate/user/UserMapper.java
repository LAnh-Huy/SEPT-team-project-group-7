package com.rentmate.user;

import org.mapstruct.Mapper;

import com.rentmate.landlord.Landlord;
import com.rentmate.propertymanager.PropertyManager;
import com.rentmate.tenant.Tenant;
import com.rentmate.user.userdto.UserProfileResponseDto;

@Mapper(componentModel = "spring")
public interface UserMapper {
     UserProfileResponseDto tenantToUserProfileDto(Tenant tenant);

    UserProfileResponseDto landlordToUserProfileDto(Landlord landlord);

    UserProfileResponseDto propertyManagerToUserProfileDto(PropertyManager propertyManager);
}
