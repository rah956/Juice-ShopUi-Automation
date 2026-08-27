package tests;

import base.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class PaymentAPITest {

    private final String baseUrl = "http://localhost:3000";

    @Test
    public void addUniqueCard() throws Exception {

        // Load user from new-user.json
        ObjectMapper objectMapper = new ObjectMapper();

        User user;

        try (InputStream inputStream =
                     getClass()
                             .getClassLoader()
                             .getResourceAsStream("new-user.json")) {

            if (inputStream == null) {
                throw new RuntimeException(
                        "Could not find new-user.json"
                );
            }

            user = objectMapper.readValue(inputStream, User.class);
        }

        // -----------------------------
        // 1. Login through API
        // -----------------------------

        Response loginResponse =
                given()
                        .baseUri(baseUrl)
                        .contentType("application/json")
                        .body("""
                                {
                                    "email": "%s",
                                    "password": "%s"
                                }
                                """.formatted(
                                user.getEmail(),
                                user.getPassword()
                        ))
                        .when()
                        .post("/rest/user/login")
                        .then()
                        .log().all()
                        .extract()
                        .response();

        assertEquals(200, loginResponse.statusCode());

        String token = loginResponse
                .jsonPath()
                .getString("authentication.token");

        assertNotNull(token);

        System.out.println("Login successful");
        System.out.println("Token received");

        // -----------------------------
        // 2. Generate unique card data
        // -----------------------------

        String uniqueName =
                "API Tester " + UUID.randomUUID();

        String cardNumber = "4111111111111111";
        int expiryMonth = 12;
        int expiryYear = 2090;

        System.out.println("Card owner: " + uniqueName);
        System.out.println("Card number: " + cardNumber);

        // -----------------------------
        // 3. Add card through API
        // -----------------------------

        Response cardResponse =
                given()
                        .baseUri(baseUrl)
                        .header(
                                "Authorization",
                                "Bearer " + token
                        )
                        .contentType("application/json")
                        .body("""
                                {
                                    "fullName": "%s",
                                    "cardNum": %s,
                                    "expMonth": %d,
                                    "expYear": %d
                                }
                                """.formatted(
                                uniqueName,
                                cardNumber,
                                expiryMonth,
                                expiryYear
                        ))
                        .when()
                        .post("/api/Cards")
                        .then()
                        .log().all()
                        .extract()
                        .response();

        // -----------------------------
        // 4. Validate response
        // -----------------------------

        assertEquals(201, cardResponse.statusCode());
    }
}