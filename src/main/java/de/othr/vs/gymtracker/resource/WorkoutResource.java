
package de.othr.vs.gymtracker.resource;

import de.othr.vs.gymtracker.model.Workout;
import de.othr.vs.gymtracker.service.WorkoutService;
import de.othr.vs.gymtracker.service.WorkoutService.WorkoutInput;
import de.othr.vs.gymtracker.service.WorkoutService.Progress;

import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

import java.util.List;
import java.util.Map;

@Singleton
@Path("/workouts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WorkoutResource {

    private final WorkoutService service =
            new WorkoutService();

    @POST
    public Response create(
            WorkoutInput input,
            @Context UriInfo uriInfo) {

        try {
            Workout workout = service.create(input);

            return Response.created(
                    uriInfo.getAbsolutePathBuilder()
                            .path(String.valueOf(workout.id()))
                            .build()
            ).entity(workout).build();

        } catch (IllegalArgumentException e) {
            return badRequest(e);
        }
    }

    @GET
    public List<Workout> getAll(
            @QueryParam("exercise") String exercise) {

        return service.getAll(exercise);
    }

    @GET
    @Path("/{id}")
    public Response getById(
            @PathParam("id") int id) {

        Workout workout = service.getById(id);

        return workout == null
                ? Response.status(404).build()
                : Response.ok(workout).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(
            @PathParam("id") int id) {

        return service.delete(id)
                ? Response.noContent().build()
                : Response.status(404).build();
    }

    @GET
    @Path("/progress")
    public Response getProgress(
            @QueryParam("exercise") String exercise) {

        try {
            Progress progress =
                    service.getProgress(exercise);

            if (progress == null) {
                return Response.status(404)
                        .entity(Map.of("error",
                                "Keine Trainingsdaten vorhanden"))
                        .build();
            }

            return Response.ok(progress).build();

        } catch (IllegalArgumentException e) {
            return badRequest(e);
        }
    }

    private Response badRequest(IllegalArgumentException e) {

        return Response.status(400)
                .entity(Map.of("error", e.getMessage()))
                .build();
    }
}
