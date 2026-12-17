
package de.othr.vs.gymtracker;

import de.othr.vs.gymtracker.resource.StatusResource;
import de.othr.vs.gymtracker.resource.TrainingPlanResource;
import de.othr.vs.gymtracker.resource.WorkoutResource;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.net.URI;

public class GymServer {

    public static void main(String[] args) throws Exception {

        ResourceConfig config = new ResourceConfig();

        config.register(StatusResource.class);
        config.register(TrainingPlanResource.class);
        config.register(WorkoutResource.class);

        HttpServer server =
                GrizzlyHttpServerFactory.createHttpServer(
                        URI.create("http://localhost:8080/api/"),
                        config
                );

        System.out.println("GymTracker-Server gestartet");
        System.out.println("http://localhost:8080/api/");
        System.out.println("Enter zum Beenden");

        try {
            System.in.read();
        } finally {
            server.shutdownNow();
        }
    }
}
