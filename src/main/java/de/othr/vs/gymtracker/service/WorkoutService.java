
package de.othr.vs.gymtracker.service;

import de.othr.vs.gymtracker.model.Workout;

import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class WorkoutService {

    private final Map<Integer, Workout> workouts =
            new LinkedHashMap<>();

    private int nextId = 1;

    public record WorkoutInput(
            String exercise,
            String date,
            int sets,
            int reps,
            double weight
    ) {}

    public record Progress(
            String exercise,
            double bestWeight,
            double firstWeight,
            double lastWeight,
            double improvement,
            int workoutCount,
            List<Workout> history
    ) {}

    // TRAININGSPROTOKOLL

    public synchronized Workout create(WorkoutInput input) {

        validateInput(input);

        Workout workout = new Workout(
                nextId++,
                input.exercise().trim(),
                input.date(),
                input.sets(),
                input.reps(),
                input.weight()
        );

        workouts.put(workout.id(), workout);

        return workout;
    }

    public synchronized List<Workout> getAll(String exercise) {

        return workouts.values().stream()
                .filter(w -> exercise == null
                        || w.exercise().equalsIgnoreCase(exercise))
                .toList();
    }

    public synchronized Workout getById(int id) {

        return workouts.get(id);
    }

    public synchronized boolean delete(int id) {

        return workouts.remove(id) != null;
    }

    // FORTSCHRITTSBERECHNUNG

    public synchronized Progress getProgress(String exercise) {

        if (exercise == null || exercise.isBlank()) {
            throw new IllegalArgumentException("Übung fehlt");
        }

        List<Workout> history = workouts.values().stream()
                .filter(w -> w.exercise().equalsIgnoreCase(exercise))
                .sorted(Comparator.comparing(
                        w -> LocalDate.parse(w.date())))
                .toList();

        if (history.isEmpty()) {
            return null;
        }

        double bestWeight = history.stream()
                .mapToDouble(Workout::weight)
                .max()
                .orElse(0);

        double firstWeight = history.get(0).weight();

        double lastWeight =
                history.get(history.size() - 1).weight();

        return new Progress(
                exercise,
                bestWeight,
                firstWeight,
                lastWeight,
                lastWeight - firstWeight,
                history.size(),
                history
        );
    }

    // VALIDIERUNG

    private void validateInput(WorkoutInput input) {

        if (input == null
                || input.exercise() == null
                || input.exercise().isBlank()
                || input.date() == null
                || input.sets() <= 0
                || input.reps() <= 0
                || !Double.isFinite(input.weight())
                || input.weight() < 0) {

            throw new IllegalArgumentException(
                    "Ungültige Trainingsdaten");
        }

        try {
            LocalDate.parse(input.date());

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Ungültiges Datum");
        }
    }
}
