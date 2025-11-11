package uk.ac.newcastle.enterprisemiddleware.booking;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.h2.H2DatabaseTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import uk.ac.newcastle.enterprisemiddleware.customer.Customer;
import uk.ac.newcastle.enterprisemiddleware.customer.CustomerRestService;
import uk.ac.newcastle.enterprisemiddleware.taxi.Taxi;
import uk.ac.newcastle.enterprisemiddleware.taxi.TaxiRestService;

import java.util.Calendar;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@TestHTTPEndpoint(BookingRestService.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
class BookingRestServiceIntegrationTest {

    private static Customer customer;
    private static Taxi taxi;
    private static Booking booking;
    private static Long customerId;
    private static Long taxiId;
    private static boolean setupCompleted = false;

    private void setup() {
        if (setupCompleted) {
            return;
        }

        // Create customer using CustomerRestService endpoint
        customer = new Customer();
        customer.setName("Jane Smith");
        customer.setEmail("jane.smith@example.com");
        customer.setPhoneNumber("07987654321");

        Response customerResponse = given().
                contentType(ContentType.JSON).
                basePath("").  // Override basePath for this request
                body(customer).
        when().
                post("/customers").
        then().
                extract().response();

        if (customerResponse.getStatusCode() != 201) {
            System.out.println("FAILED: Status " + customerResponse.getStatusCode());
            System.out.println("Response: " + customerResponse.getBody().asString().substring(0, Math.min(500, customerResponse.getBody().asString().length())));
            throw new AssertionError("Expected 201 but got " + customerResponse.getStatusCode());
        }

        Customer createdCustomer = customerResponse.body().as(Customer.class);
        customerId = createdCustomer.getId();

        // Create taxi using TaxiRestService endpoint
        taxi = new Taxi();
        taxi.setRegistrationNumber("B5678");
        taxi.setSeatCount(5);

        Response taxiResponse = given().
                contentType(ContentType.JSON).
                basePath("").  // Override basePath for this request
                body(taxi).
        when().
                post("/taxis").
        then().
                statusCode(201).
                extract().response();

        Taxi createdTaxi = taxiResponse.body().as(Taxi.class);
        taxiId = createdTaxi.getId();

        // Create booking with future date
        booking = new Booking();
        booking.setCustomer(createdCustomer);
        booking.setTaxi(createdTaxi);

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 7); // 7 days from now
        booking.setBookingDate(calendar.getTime());

        setupCompleted = true;
    }

    @Test
    @Order(1)
    public void testCanCreateBooking() {
        setup();

        given().
                contentType(ContentType.JSON).
                body(booking).
        when()
                .post().
        then().
                statusCode(201);
    }

    @Test
    @Order(2)
    public void testCanGetBookings() {
        setup();

        Response response = when().
                get().
        then().
                statusCode(200).
                extract().response();

        Booking[] result = response.body().as(Booking[].class);

        assertEquals(1, result.length);
        assertEquals(customerId, result[0].getCustomer().getId());
        assertEquals(taxiId, result[0].getTaxi().getId());
    }

    @Test
    @Order(3)
    public void testDuplicateBookingCausesError() {
        setup();

        // Try to book the same taxi on the same date
        given().
                contentType(ContentType.JSON).
                body(booking).
        when().
                post().
        then().
                statusCode(409).
                body("reasons.bookingDate", containsString("already booked"));
    }

    @Test
    @Order(4)
    public void testPastDateCausesError() {
        setup();

        Booking pastBooking = new Booking();
        Customer cust = new Customer();
        cust.setId(customerId);
        pastBooking.setCustomer(cust);

        Taxi tax = new Taxi();
        tax.setId(taxiId);
        pastBooking.setTaxi(tax);

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -7); // 7 days ago
        pastBooking.setBookingDate(calendar.getTime());

        given().
                contentType(ContentType.JSON).
                body(pastBooking).
        when().
                post().
        then().
                statusCode(400);
    }

    @Test
    @Order(5)
    public void testCanDeleteBooking() {
        setup();

        Response response = when().
                get().
                then().
                statusCode(200).
                extract().response();

        Booking[] result = response.body().as(Booking[].class);

        when().
                delete(result[0].getId().toString()).
        then().
                statusCode(204);
    }

    @Test
    @Order(6)
    public void testCanGetBookingsByCustomer() {
        setup();

        // Create another booking first
        Booking newBooking = new Booking();
        Customer cust = new Customer();
        cust.setId(customerId);
        newBooking.setCustomer(cust);

        Taxi tax = new Taxi();
        tax.setId(taxiId);
        newBooking.setTaxi(tax);

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 10);
        newBooking.setBookingDate(calendar.getTime());

        given().
                contentType(ContentType.JSON).
                body(newBooking).
        when().
                post().
        then().
                statusCode(201);

        // Query by customer ID
        Response response = given().
                queryParam("customerId", customerId).
        when().
                get().
        then().
                statusCode(200).
                extract().response();

        Booking[] result = response.body().as(Booking[].class);
        assertTrue(result.length > 0);
        assertEquals(customerId, result[0].getCustomer().getId());
    }
}
