package de.othr.vs.gymtracker.model;

public record ExerciseInput(
        String name,
        int sets,
        int reps,
        double weight
) {}
