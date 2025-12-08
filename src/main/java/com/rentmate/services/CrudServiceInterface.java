package com.rentmate.services;

import java.util.List;

public interface CrudServiceInterface <TRequest, TResponse, ID> {
    TResponse save(TRequest entity);

    List<TResponse> getAll();

    TResponse getById(ID id);

    TResponse update(ID id, TRequest entityDetails);

    TResponse delete(ID id);
}
