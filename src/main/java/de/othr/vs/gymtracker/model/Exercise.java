package de.othr.vs.gymtracker.model;

public record Exercise(
        int id,
        String name,
        int sets,
        int reps,
        double weight
) {}
