package com.automation.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;

public class ApiBaseTest {
    protected static final String BASE_URL = "https://restful-booker.herokuapp.com";

    @BeforeEach
    public void setUpApi() {
        RestAssured.baseURI = BASE_URL;
    }

    protected Response createBooking(String bookingData) {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(bookingData)
                .post("/booking");
    }

    protected Response getBooking(int bookingId) {
        return RestAssured.given()
                .get("/booking/" + bookingId);
    }

    protected Response getAllBookingIds() {
        return RestAssured.given()
                .get("/booking");
    }

    protected Response getBookingsByFirstName(String firstName) {
        return RestAssured.given()
                .queryParam("firstname", firstName)
                .get("/booking");
    }
}