package uk.ac.newcastle.enterprisemiddleware.guestbooking;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import uk.ac.newcastle.enterprisemiddleware.booking.Booking;
import uk.ac.newcastle.enterprisemiddleware.booking.BookingService;
import uk.ac.newcastle.enterprisemiddleware.customer.Customer;
import uk.ac.newcastle.enterprisemiddleware.customer.CustomerService;
import uk.ac.newcastle.enterprisemiddleware.util.RestServiceException;

import javax.inject.Inject;
import javax.inject.Named;
import javax.transaction.*;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * <p>This class produces a RESTful service for creating a Customer and Booking in a single transaction.</p>
 *
 * <p>This demonstrates the use of JTA (Java Transaction API) for manual transaction management.</p>
 *
 * <p>The full path for accessing endpoints defined herein is: api/guestbookings/*</p>
 */
@Path("/guestbookings")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class GuestBookingRestService {

    @Inject
    @Named("logger")
    Logger log;

    @Inject
    CustomerService customerService;

    @Inject
    BookingService bookingService;

    @Inject
    UserTransaction userTransaction;

    /**
     * <p>Creates a new customer and booking in a single transaction using JTA.</p>
     *
     * <p>This method demonstrates manual transaction management. If either the customer creation or booking creation
     * fails, the entire transaction is rolled back.</p>
     *
     * @param guestBooking The GuestBooking object containing customer and booking data
     * @return A Response indicating the outcome of the operation
     */
    @POST
    @Operation(description = "Create a new Customer and Booking in a single transaction")
    @APIResponses(value = {
            @APIResponse(responseCode = "201", description = "Customer and Booking created successfully."),
            @APIResponse(responseCode = "400", description = "Invalid data supplied in request body"),
            @APIResponse(responseCode = "409", description = "Data supplied in request body conflicts with existing data"),
            @APIResponse(responseCode = "500", description = "An unexpected error occurred whilst processing the request")
    })
    public Response createGuestBooking(
            @Parameter(description = "JSON representation of GuestBooking object", required = true)
            GuestBooking guestBooking) {

        if (guestBooking == null || guestBooking.getCustomer() == null || guestBooking.getBooking() == null) {
            throw new RestServiceException("Bad Request: GuestBooking must contain both customer and booking data",
                    Response.Status.BAD_REQUEST);
        }

        Response.ResponseBuilder builder;
        Customer customer = guestBooking.getCustomer();
        Booking booking = guestBooking.getBooking();

        try {
            // Begin the transaction manually
            log.info("Beginning transaction for GuestBooking");
            userTransaction.begin();

            try {
                // Clear IDs if accidentally set
                customer.setId(null);
                booking.setId(null);

                // Create the customer first
                log.info("Creating customer: " + customer.getName());
                Customer createdCustomer = customerService.create(customer);

                // Set the created customer to the booking
                booking.setCustomer(createdCustomer);

                // Create the booking
                log.info("Creating booking for customer: " + createdCustomer.getId());
                Booking createdBooking = bookingService.create(booking);

                // Commit the transaction if both operations succeeded
                userTransaction.commit();
                log.info("Transaction committed successfully");

                // Prepare the response
                GuestBooking result = new GuestBooking();
                result.setCustomer(createdCustomer);
                result.setBooking(createdBooking);

                builder = Response.status(Response.Status.CREATED).entity(result);

            } catch (Exception e) {
                // Rollback the transaction if any error occurs
                log.severe("Error occurred, rolling back transaction: " + e.getMessage());
                try {
                    userTransaction.rollback();
                    log.info("Transaction rolled back successfully");
                } catch (SystemException se) {
                    log.severe("Failed to rollback transaction: " + se.getMessage());
                    throw new RestServiceException("Transaction rollback failed", se);
                }
                // Re-throw the exception to be handled below
                throw e;
            }

        } catch (ConstraintViolationException ce) {
            // Handle bean validation issues
            Map<String, String> responseObj = new HashMap<>();
            for (ConstraintViolation<?> violation : ce.getConstraintViolations()) {
                responseObj.put(violation.getPropertyPath().toString(), violation.getMessage());
            }
            throw new RestServiceException("Bad Request", responseObj, Response.Status.BAD_REQUEST, ce);

        } catch (IllegalArgumentException e) {
            // Handle invalid data (e.g., invalid customer/taxi ID)
            Map<String, String> responseObj = new HashMap<>();
            responseObj.put("error", e.getMessage());
            throw new RestServiceException("Bad Request", responseObj, Response.Status.BAD_REQUEST, e);

        } catch (javax.transaction.NotSupportedException | SystemException e) {
            // Handle transaction-related exceptions
            log.severe("Transaction error: " + e.getMessage());
            throw new RestServiceException("Transaction error occurred", e);

        } catch (Exception e) {
            // Handle other exceptions (uniqueness constraints, etc.)
            if (e.getMessage() != null) {
                if (e.getMessage().contains("email") || e.getMessage().contains("Unique Email")) {
                    Map<String, String> responseObj = new HashMap<>();
                    responseObj.put("email", "That email is already used, please use a unique email");
                    throw new RestServiceException("Conflict", responseObj, Response.Status.CONFLICT, e);
                } else if (e.getMessage().contains("already booked")) {
                    Map<String, String> responseObj = new HashMap<>();
                    responseObj.put("bookingDate", e.getMessage());
                    throw new RestServiceException("Conflict", responseObj, Response.Status.CONFLICT, e);
                }
            }
            throw new RestServiceException(e);
        }

        log.info("createGuestBooking completed successfully");
        return builder.build();
    }
}
