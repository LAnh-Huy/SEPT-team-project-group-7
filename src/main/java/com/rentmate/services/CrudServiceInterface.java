package com.rentmate.services;

import java.util.List;

// Generic interface for standard Create, Read, Update, Delete operations.
// This is a template that other services implement to avoid repeating the same methods.
//
// Generic type parameters:
// - TRequest: The data format for creating/updating (like CreatePropertyRequest)
// - TResponse: The data format returned to the frontend (like PropertyDTO)
// - ID: The type of the entity's primary key (usually Long)
//
// How this is used:
// - RentService implements CrudServiceInterface<Rent, RentDto, Long>
// - This means save() takes a Rent object, returns a RentDto, and uses Long for IDs
//
// Standard CRUD methods:
// - save(): Create a new record
// - getAll(): Fetch all records
// - getById(): Fetch one record by ID
// - update(): Modify an existing record
// - delete(): Remove a record
//
// This pattern:
// - Reduces code duplication
// - Provides consistency across services
// - Makes it easy to add new entities with standard operations
//
// Services that use this:
// - RentService (implements CRUD for rent payments)
public interface CrudServiceInterface<TRequest, TResponse, ID> {

    // Create a new entity
    TResponse save(TRequest entity);

    // Get all entities
    List<TResponse> getAll();

    // Get a single entity by ID
    TResponse getById(ID id);

    // Update an existing entity
    TResponse update(ID id, TRequest entityDetails);

    // Delete an entity by ID
    TResponse delete(ID id);
}
