package com.reference.apistandards.common.error;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resourceName, int id) {
        super(resourceName + " not found with id: " + id);
    }

}
