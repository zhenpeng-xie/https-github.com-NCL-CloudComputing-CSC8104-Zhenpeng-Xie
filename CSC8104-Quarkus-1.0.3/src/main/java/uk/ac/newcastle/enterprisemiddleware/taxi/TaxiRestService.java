package uk.ac.newcastle.enterprisemiddleware.taxi;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.jboss.resteasy.reactive.Cache;
import uk.ac.newcastle.enterprisemiddleware.util.RestServiceException;

import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.transaction.Transactional;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * <p>This class produces a RESTful service exposing the functionality of {@link TaxiService}.</p>
 *
 * <p>The full path for accessing endpoints defined herein is: api/taxis/*</p>
 */
@Path("/taxis")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TaxiRestService {

    @Inject
    @Named("logger")
    Logger log;

    @Inject
    TaxiService service;

    /**
     * <p>Return all the Taxis. They are sorted alphabetically by registration number.</p>
     *
     * @return A Response containing a list of Taxis
     */
    @GET
    @Operation(summary = "Fetch all Taxis", description = "Returns a JSON array of all stored Taxi objects.")
    public Response retrieveAllTaxis() {
        List<Taxi> taxis = service.findAllOrderedByRegistration();
        return Response.ok(taxis).build();
    }

    /**
     * <p>Search for and return a Taxi identified by registration number.</p>
     *
     * @param registration The string parameter value provided as a Taxi's registration number
     * @return A Response containing a single Taxi
     */
    @GET
    @Cache
    @Path("/registration/{registration:[A-Z][0-9]{4}}")
    @Operation(
            summary = "Fetch a Taxi by Registration Number",
            description = "Returns a JSON representation of the Taxi object with the provided registration number."
    )
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Taxi found"),
            @APIResponse(responseCode = "404", description = "Taxi with registration number not found")
    })
    public Response retrieveTaxiByRegistration(
            @Parameter(description = "Registration number of Taxi to be fetched", required = true)
            @PathParam("registration")
            String registration) {

        Taxi taxi;
        try {
            taxi = service.findByRegistration(registration);
        } catch (NoResultException e) {
            throw new RestServiceException("No Taxi with the registration " + registration + " was found!",
                    Response.Status.NOT_FOUND);
        }
        return Response.ok(taxi).build();
    }

    /**
     * <p>Search for and return a Taxi identified by id.</p>
     *
     * @param id The long parameter value provided as a Taxi's id
     * @return A Response containing a single Taxi
     */
    @GET
    @Cache
    @Path("/{id:[0-9]+}")
    @Operation(
            summary = "Fetch a Taxi by id",
            description = "Returns a JSON representation of the Taxi object with the provided id."
    )
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Taxi found"),
            @APIResponse(responseCode = "404", description = "Taxi with id not found")
    })
    public Response retrieveTaxiById(
            @Parameter(description = "Id of Taxi to be fetched")
            @Schema(minimum = "0", required = true)
            @PathParam("id")
            long id) {

        Taxi taxi = service.findById(id);
        if (taxi == null) {
            throw new RestServiceException("No Taxi with the id " + id + " was found!", Response.Status.NOT_FOUND);
        }
        log.info("findById " + id + ": found Taxi = " + taxi);

        return Response.ok(taxi).build();
    }

    /**
     * <p>Creates a new taxi from the values provided.</p>
     *
     * @param taxi The Taxi object, constructed automatically from JSON input
     * @return A Response indicating the outcome of the create operation
     */
    @POST
    @Operation(description = "Add a new Taxi to the database")
    @APIResponses(value = {
            @APIResponse(responseCode = "201", description = "Taxi created successfully."),
            @APIResponse(responseCode = "400", description = "Invalid Taxi supplied in request body"),
            @APIResponse(responseCode = "409", description = "Taxi supplied in request body conflicts with an existing Taxi"),
            @APIResponse(responseCode = "500", description = "An unexpected error occurred whilst processing the request")
    })
    @Transactional
    public Response createTaxi(
            @Parameter(description = "JSON representation of Taxi object to be added to the database", required = true)
            Taxi taxi) {

        if (taxi == null) {
            throw new RestServiceException("Bad Request", Response.Status.BAD_REQUEST);
        }

        Response.ResponseBuilder builder;

        try {
            // Clear the ID if accidentally set
            taxi.setId(null);

            // Go add the new Taxi.
            service.create(taxi);

            // Create a "Resource Created" 201 Response and pass the taxi back in case it is needed.
            builder = Response.status(Response.Status.CREATED).entity(taxi);

        } catch (ConstraintViolationException ce) {
            //Handle bean validation issues
            Map<String, String> responseObj = new HashMap<>();

            for (ConstraintViolation<?> violation : ce.getConstraintViolations()) {
                responseObj.put(violation.getPropertyPath().toString(), violation.getMessage());
            }
            throw new RestServiceException("Bad Request", responseObj, Response.Status.BAD_REQUEST, ce);

        } catch (UniqueRegistrationException e) {
            // Handle the unique constraint violation
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("registrationNumber", "That registration number is already used, please use a unique registration number");
            throw new RestServiceException("Bad Request", responseObj, Response.Status.CONFLICT, e);
        } catch (Exception e) {
            // Handle generic exceptions
            throw new RestServiceException(e);
        }

        log.info("createTaxi completed. Taxi = " + taxi);
        return builder.build();
    }

    /**
     * <p>Updates the taxi with the ID provided in the database.</p>
     *
     * @param taxi The Taxi object, constructed automatically from JSON input
     * @param id   The long parameter value provided as the id of the Taxi to be updated
     * @return A Response indicating the outcome of the update operation
     */
    @PUT
    @Path("/{id:[0-9]+}")
    @Operation(description = "Update a Taxi in the database")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Taxi updated successfully"),
            @APIResponse(responseCode = "400", description = "Invalid Taxi supplied in request body"),
            @APIResponse(responseCode = "404", description = "Taxi with id not found"),
            @APIResponse(responseCode = "409", description = "Taxi details supplied in request body conflict with another existing Taxi"),
            @APIResponse(responseCode = "500", description = "An unexpected error occurred whilst processing the request")
    })
    @Transactional
    public Response updateTaxi(
            @Parameter(description = "Id of Taxi to be updated", required = true)
            @Schema(minimum = "0")
            @PathParam("id")
            long id,
            @Parameter(description = "JSON representation of Taxi object to be updated in the database", required = true)
            Taxi taxi) {

        if (taxi == null || taxi.getId() == null) {
            throw new RestServiceException("Invalid Taxi supplied in request body", Response.Status.BAD_REQUEST);
        }

        if (taxi.getId() != null && taxi.getId() != id) {
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("id", "The Taxi ID in the request body must match that of the Taxi being updated");
            throw new RestServiceException("Taxi details supplied in request body conflict with another Taxi",
                    responseObj, Response.Status.CONFLICT);
        }

        if (service.findById(taxi.getId()) == null) {
            throw new RestServiceException("No Taxi with the id " + id + " was found!", Response.Status.NOT_FOUND);
        }

        Response.ResponseBuilder builder;

        try {
            // Apply the changes to the Taxi.
            service.update(taxi);

            // Create an OK Response and pass the taxi back in case it is needed.
            builder = Response.ok(taxi);

        } catch (ConstraintViolationException ce) {
            //Handle bean validation issues
            Map<String, String> responseObj = new HashMap<>();

            for (ConstraintViolation<?> violation : ce.getConstraintViolations()) {
                responseObj.put(violation.getPropertyPath().toString(), violation.getMessage());
            }
            throw new RestServiceException("Bad Request", responseObj, Response.Status.BAD_REQUEST, ce);
        } catch (UniqueRegistrationException e) {
            // Handle the unique constraint violation
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("registrationNumber", "That registration number is already used, please use a unique registration number");
            throw new RestServiceException("Taxi details supplied in request body conflict with another Taxi",
                    responseObj, Response.Status.CONFLICT, e);
        } catch (Exception e) {
            // Handle generic exceptions
            throw new RestServiceException(e);
        }

        log.info("updateTaxi completed. Taxi = " + taxi);
        return builder.build();
    }

    /**
     * <p>Deletes a taxi using the ID provided.</p>
     *
     * @param id The Long parameter value provided as the id of the Taxi to be deleted
     * @return A Response indicating the outcome of the delete operation
     */
    @DELETE
    @Path("/{id:[0-9]+}")
    @Operation(description = "Delete a Taxi from the database")
    @APIResponses(value = {
            @APIResponse(responseCode = "204", description = "The taxi has been successfully deleted"),
            @APIResponse(responseCode = "400", description = "Invalid Taxi id supplied"),
            @APIResponse(responseCode = "404", description = "Taxi with id not found"),
            @APIResponse(responseCode = "500", description = "An unexpected error occurred whilst processing the request")
    })
    @Transactional
    public Response deleteTaxi(
            @Parameter(description = "Id of Taxi to be deleted", required = true)
            @Schema(minimum = "0")
            @PathParam("id")
            long id) {

        Response.ResponseBuilder builder;

        Taxi taxi = service.findById(id);
        if (taxi == null) {
            throw new RestServiceException("No Taxi with the id " + id + " was found!", Response.Status.NOT_FOUND);
        }

        try {
            service.delete(taxi);

            builder = Response.noContent();

        } catch (Exception e) {
            // Handle generic exceptions
            throw new RestServiceException(e);
        }
        log.info("deleteTaxi completed. Taxi = " + taxi);
        return builder.build();
    }
}
