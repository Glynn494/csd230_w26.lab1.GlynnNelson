package csd230.lab1.controllers;

public class GpuNotFoundException extends RuntimeException {
    public GpuNotFoundException(Long id) {
        super("Could not find GPU with ID: " + id);
    }
}