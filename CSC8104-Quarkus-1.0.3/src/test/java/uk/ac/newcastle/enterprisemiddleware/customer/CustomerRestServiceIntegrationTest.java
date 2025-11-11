package uk.ac.newcastle.enterprisemiddleware.customer;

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
@TestHTTPEndpoint(CustomerRestService.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
class CustomerRestServiceIntegrationTest {

    private static Customer customer;

    @BeforeAll
    static void setup() {
        customer = new Customer();
        customer.setName("John Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhoneNumber("07123456789");
    }

    @Test
    @Order(1)
    public void testCanCreateCustomer() {
        given().
                contentType(ContentType.JSON).
                body(customer).
        when()
                .post().
        then().
                statusCode(201);
    }

    @Test
    @Order(2)
    public void testCanGetCustomers() {
        Response response = when().
                get().
        then().
                statusCode(200).
                extract().response();

        Customer[] result = response.body().as(Customer[].class);

        // At least one customer should exist (may be more from other tests)
        assertTrue(result.length >= 1, "At least one customer should exist");

        // Find our test customer
        boolean found = false;
        for (Customer c : result) {
            if (customer.getEmail().equals(c.getEmail())) {
                found = true;
                assertTrue(customer.getName().equals(c.getName()), "Name not equal");
                assertTrue(customer.getPhoneNumber().equals(c.getPhoneNumber()), "Phone number not equal");
                break;
            }
        }
        assertTrue(found, "Test customer not found in results");
    }

    @Test
    @Order(3)
    public void testDuplicateEmailCausesError() {
        given().
                contentType(ContentType.JSON).
                body(customer).
        when().
                post().
        then().
                statusCode(409).
                body("reasons.email", containsString("email is already used"));
    }

    @Test
    @Order(4)
    public void testInvalidPhoneNumber() {
        Customer invalidCustomer = new Customer();
        invalidCustomer.setName("Jane Smith");
        invalidCustomer.setEmail("jane@example.com");
        invalidCustomer.setPhoneNumber("12345");  // Invalid phone number

        given().
                contentType(ContentType.JSON).
                body(invalidCustomer).
        when().
                post().
        then().
                statusCode(400);
    }

    @Test
    @Order(5)
    public void testCanDeleteCustomer() {
        Response response = when().
                get().
                then().
                statusCode(200).
                extract().response();

        Customer[] result = response.body().as(Customer[].class);

        when().
                delete(result[0].getId().toString()).
        then().
                statusCode(204);
    }
}
