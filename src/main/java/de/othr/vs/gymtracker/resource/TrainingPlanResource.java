
package de.othr.vs.gymtracker.resource;

import de.othr.vs.gymtracker.model.TrainingPlan;
import de.othr.vs.gymtracker.model.Exercise;
import de.othr.vs.gymtracker.service.TrainingPlanService;
import de.othr.vs.gymtracker.service.TrainingPlanService.PlanInput;
import de.othr.vs.gymtracker.service.TrainingPlanService.ExerciseInput;

import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

import java.util.List;
import java.util.Map;

@Singleton
@Path("/plans")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TrainingPlanResource {

    private final TrainingPlanService service = new TrainingPlanService();

    // TRAININGSPLÄNE

    @GET
    public List<TrainingPlan> getAll() {
        return service.getAll();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") int id) {

        TrainingPlan plan = service.getById(id);

        return plan == null
                ? Response.status(404).build()
                : Response.ok(plan).build();
    }

    @POST
    public Response create(PlanInput input, @Context UriInfo uriInfo) {

        try {
            TrainingPlan plan = service.create(input);

            return Response.created(
                    uriInfo.getAbsolutePathBuilder()
                            .path(String.valueOf(plan.id()))
                            .build()
            ).entity(plan).build();

        } catch (IllegalArgumentException e) {
            return badRequest(e);
        }
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") int id, PlanInput input) {

        try {
            TrainingPlan plan = service.update(id, input);

            return plan == null
                    ? Response.status(404).build()
                    : Response.ok(plan).build();

        } catch (IllegalArgumentException e) {
            return badRequest(e);
        }
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") int id) {

        return service.delete(id)
                ? Response.noContent().build()
                : Response.status(404).build();
    }

    // ÜBUNGEN

    @POST
    @Path("/{planId}/exercises")
    public Response addExercise(@PathParam("planId") int planId, ExerciseInput input, @Context UriInfo uriInfo) {

        try {
            Exercise exercise =
                    service.addExercise(planId, input);

            if (exercise == null) {
                return Response.status(404).build();
            }

            return Response.created(
                    uriInfo.getAbsolutePathBuilder()
                            .path(String.valueOf(exercise.id()))
                            .build()
            ).entity(exercise).build();

        } catch (IllegalArgumentException e) {
            return badRequest(e);
        }
    }

    @GET
    @Path("/{planId}/exercises")
    public Response getExercises(
            @PathParam("planId") int planId,
            @QueryParam("minWeight")
            @DefaultValue("0") double minWeight) {

        try {
            List<Exercise> exercises =
                    service.getExercises(planId, minWeight);

            return exercises == null
                    ? Response.status(404).build()
                    : Response.ok(exercises).build();

        } catch (IllegalArgumentException e) {
            return badRequest(e);
        }
    }

    @GET
    @Path("/{planId}/exercises/{exerciseId}")
    public Response getExercise(
            @PathParam("planId") int planId,
            @PathParam("exerciseId") int exerciseId) {

        Exercise exercise =
                service.getExercise(planId, exerciseId);

        return exercise == null
                ? Response.status(404).build()
                : Response.ok(exercise).build();
    }

    @PUT
    @Path("/{planId}/exercises/{exerciseId}")
    public Response updateExercise(
            @PathParam("planId") int planId,
            @PathParam("exerciseId") int exerciseId,
            ExerciseInput input) {

        try {
            Exercise exercise = service.updateExercise(
                    planId, exerciseId, input);

            return exercise == null
                    ? Response.status(404).build()
                    : Response.ok(exercise).build();

        } catch (IllegalArgumentException e) {
            return badRequest(e);
        }
    }

    @DELETE
    @Path("/{planId}/exercises/{exerciseId}")
    public Response deleteExercise(
            @PathParam("planId") int planId,
            @PathParam("exerciseId") int exerciseId) {

        return service.deleteExercise(planId, exerciseId)
                ? Response.noContent().build()
                : Response.status(404).build();
    }

    private Response badRequest(IllegalArgumentException e) {

        return Response.status(400)
                .entity(Map.of("error", e.getMessage()))
                .build();
    }
}
