package com.rentmate.dto.property;

// Mapper class for converting between Property entities and DTOs.
// Currently empty - conversion is done manually in PropertyDTO.fromEntity() method.
//
// This could be implemented using MapStruct (a code generation library) which would
// automatically generate mapping code between entities and DTOs. For example:
//
// @Mapper(componentModel = "spring")
// public interface PropertyMapper {
//     PropertyDTO toDto(Property property);
//     Property toEntity(CreatePropertyRequest request);
// }
//
// For now, the manual fromEntity() approach in PropertyDTO works fine since we need
// custom logic for things like building the fullAddress string and loading images.
//
// Related files:
// - PropertyDTO.java (has the manual mapping logic)
// - Property.java (entity)
public class PropertyMapper {

}
