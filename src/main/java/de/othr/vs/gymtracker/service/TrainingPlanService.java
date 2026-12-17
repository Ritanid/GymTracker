
package de.othr.vs.gymtracker.service;

import de.othr.vs.gymtracker.model.TrainingPlan;
import de.othr.vs.gymtracker.model.Exercise;

import java.util.*;

public class TrainingPlanService {

    private final Map<Integer, TrainingPlan> plans =
            new LinkedHashMap<>();

    private final Map<Integer, List<Exercise>> exercises =
            new LinkedHashMap<>();

    private int nextId = 1;
    private int nextExerciseId = 1;

    public record PlanInput(
            String name,
            String description
    ) {}

    public record ExerciseInput(
            String name,
            int sets,
            int reps,
            double weight
    ) {}

    // TRAININGSPLÄNE

    public synchronized List<TrainingPlan> getAll() {
        return List.copyOf(plans.values());
    }

    public synchronized TrainingPlan getById(int id) {
        return plans.get(id);
    }

    public synchronized TrainingPlan create(PlanInput input) {

        validatePlan(input);

        int id = nextId++;

        TrainingPlan plan = new TrainingPlan(
                id,
                input.name(),
                input.description()
        );

        plans.put(id, plan);

        return plan;
    }

    public synchronized TrainingPlan update(
            int id, PlanInput input) {

        if (!plans.containsKey(id)) {
            return null;
        }

        validatePlan(input);

        TrainingPlan plan = new TrainingPlan(
                id,
                input.name(),
                input.description()
        );

        plans.put(id, plan);

        return plan;
    }

    public synchronized boolean delete(int id) {

        if (plans.remove(id) == null) {
            return false;
        }

        exercises.remove(id);

        return true;
    }

    // ÜBUNGEN

    public synchronized Exercise addExercise(
            int planId, ExerciseInput input) {

        if (!plans.containsKey(planId)) {
            return null;
        }

        validateExercise(input);

        Exercise exercise = new Exercise(
                nextExerciseId++,
                input.name(),
                input.sets(),
                input.reps(),
                input.weight()
        );

        exercises.computeIfAbsent(
                planId, id -> new ArrayList<>()
        ).add(exercise);

        return exercise;
    }

    public synchronized List<Exercise> getExercises(
            int planId, double minWeight) {

        if (!plans.containsKey(planId)) {
            return null;
        }

        if (!Double.isFinite(minWeight) || minWeight < 0) {
            throw new IllegalArgumentException(
                    "Ungültiges Mindestgewicht");
        }

        return exercises
                .getOrDefault(planId, List.of())
                .stream()
                .filter(e -> e.weight() >= minWeight)
                .toList();
    }

    public synchronized Exercise getExercise(
            int planId, int exerciseId) {

        for (Exercise exercise :
                exercises.getOrDefault(planId, List.of())) {

            if (exercise.id() == exerciseId) {
                return exercise;
            }
        }

        return null;
    }

    public synchronized Exercise updateExercise(
            int planId,
            int exerciseId,
            ExerciseInput input) {

        List<Exercise> list = exercises.get(planId);

        if (list == null) {
            return null;
        }

        for (int i = 0; i < list.size(); i++) {

            if (list.get(i).id() == exerciseId) {

                validateExercise(input);

                Exercise updated = new Exercise(
                        exerciseId,
                        input.name(),
                        input.sets(),
                        input.reps(),
                        input.weight()
                );

                list.set(i, updated);

                return updated;
            }
        }

        return null;
    }

    public synchronized boolean deleteExercise(
            int planId, int exerciseId) {

        List<Exercise> list = exercises.get(planId);

        if (list == null) {
            return false;
        }

        return list.removeIf(
                e -> e.id() == exerciseId
        );
    }

    // VALIDIERUNG

    private void validatePlan(PlanInput input) {

        if (input == null
                || input.name() == null
                || input.name().isBlank()) {

            throw new IllegalArgumentException(
                    "Name fehlt");
        }
    }

    private void validateExercise(ExerciseInput input) {

        if (input == null
                || input.name() == null
                || input.name().isBlank()
                || input.sets() <= 0
                || input.reps() <= 0
                || !Double.isFinite(input.weight())
                || input.weight() < 0) {

            throw new IllegalArgumentException(
                    "Ungültige Übung");
        }
    }
}
