package de.othr.vs.gymtracker.model;

public record Workout(
        int id,
        String exercise,
        String date,
        int sets,
        int reps,
        double weight
) {}
