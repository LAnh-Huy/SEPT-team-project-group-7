package com.rentmate.dto.user;

import org.mapstruct.Mapper;

import com.rentmate.models.Landlord;
import com.rentmate.models.PropertyManager;
import com.rentmate.models.Tenant;

// Mapper interface for converting User entities to profile DTOs.
// Uses MapStruct to automatically generate the conversion code at compile time.
//
// MapStruct is a code generation library that creates implementations of this interface.
// The @Mapper annotation tells it to generate the mapping code, and componentModel="spring"
// makes it a Spring bean that can be autowired.
//
// How this works:
// 1. User updates their profile
// 2. UserService needs to return the updated profile as a DTO
// 3. It calls userMapper.tenantToUserProfileDto(tenant) or the appropriate method
// 4. MapStruct's generated code copies fields from entity to DTO
// 5. DTO is returned to the frontend
//
// Why separate methods for each user type:
// - Tenant, Landlord, and PropertyManager all extend User but have different fields
// - MapStruct can handle the specific fields for each type
// - Provides type safety at compile time
//
// MapStruct automatically maps fields with matching names:
// - userId → userId
// - email → email
// - firstName → firstName
// - etc.
//
// Related files:
// - UserProfileResponseDto.java (the DTO returned)
// - UserService.java (uses this mapper)
// - Tenant/Landlord/PropertyManager.java (entity models)
@Mapper(componentModel = "spring")
public interface UserMapper {

    // Convert Tenant entity to profile DTO
    UserProfileResponseDto tenantToUserProfileDto(Tenant tenant);

    // Convert Landlord entity to profile DTO
    UserProfileResponseDto landlordToUserProfileDto(Landlord landlord);

    // Convert PropertyManager entity to profile DTO
    UserProfileResponseDto propertyManagerToUserProfileDto(PropertyManager propertyManager);
}
