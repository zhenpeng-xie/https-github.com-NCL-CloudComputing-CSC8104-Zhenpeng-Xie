package uk.ac.newcastle.enterprisemiddleware.taxi;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.h2.H2DatabaseTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@TestHTTPEndpoint(TaxiRestService.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
class TaxiRestServiceIntegrationTest {

    private static Taxi taxi;

    @BeforeAll
    static void setup() {
        taxi = new Taxi();
        taxi.setRegistrationNumber("A1234");
        taxi.setSeatCount(4);
    }

    @Test
    @Order(1)
    public void testCanCreateTaxi() {
        given().
                contentType(ContentType.JSON).
                body(taxi).
        when()
                .post().
        then().
                statusCode(201);
    }

    @Test
    @Order(2)
    public void testCanGetTaxis() {
        Response response = when().
                get().
        then().
                statusCode(200).
                extract().response();

        Taxi[] result = response.body().as(Taxi[].class);

        // At least one taxi should exist (may be more from other tests)
        assertTrue(result.length >= 1, "At least one taxi should exist");

        // Find our test taxi
        boolean found = false;
        for (Taxi t : result) {
            if (taxi.getRegistrationNumber().equals(t.getRegistrationNumber())) {
                found = true;
                assertEquals(taxi.getSeatCount(), t.getSeatCount(), "Seat count not equal");
                break;
            }
        }
        assertTrue(found, "Test taxi not found in results");
    }

    @Test
    @Order(3)
    public void testDuplicateRegistrationCausesError() {
        given().
                contentType(ContentType.JSON).
                body(taxi).
        when().
                post().
        then().
                statusCode(409).
                body("reasons.registrationNumber", containsString("registration number is already used"));
    }

    @Test
    @Order(4)
    public void testInvalidRegistrationNumber() {
        Taxi invalidTaxi = new Taxi();
        invalidTaxi.setRegistrationNumber("12345");  // Invalid: must start with letter
        invalidTaxi.setSeatCount(4);

        given().
                contentType(ContentType.JSON).
                body(invalidTaxi).
        when().
                post().
        then().
                statusCode(400);
    }

    @Test
    @Order(5)
    public void testInvalidSeatCount() {
        Taxi invalidTaxi = new Taxi();
        invalidTaxi.setRegistrationNumber("B5678");
        invalidTaxi.setSeatCount(1);  // Invalid: must be at least 2

        given().
                contentType(ContentType.JSON).
                body(invalidTaxi).
        when().
                post().
        then().
                statusCode(400);
    }

    @Test
    @Order(6)
    public void testCanDeleteTaxi() {
        Response response = when().
                get().
                then().
                statusCode(200).
                extract().response();

        Taxi[] result = response.body().as(Taxi[].class);

        when().
                delete(result[0].getId().toString()).
        then().
                statusCode(204);
    }
}
