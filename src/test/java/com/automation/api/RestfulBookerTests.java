package com.automation.api;

import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class RestfulBookerTests extends ApiBaseTest {

    @Test
    @DisplayName("API Escenario 1: GET - Obtener todos los IDs de booking")
    public void testGetAllBookingIds() {
        Response response = getAllBookingIds();

        // Verificar status code
        assertEquals(200, response.getStatusCode(), "El status code debería ser 200");

        // Verificar que la respuesta es un array con contenido
        assertTrue(response.jsonPath().getList("$").size() > 0,
                "Debería retornar una lista con al menos un booking");

        // Verificar que cada elemento tiene bookingid
        response.then()
                .body("[0]", hasKey("bookingid"))
                .body("[0].bookingid", isA(Integer.class));

        System.out.println("Total de bookings: " + response.jsonPath().getList("$").size());
    }

    @Test
    @DisplayName("API Escenario 2: GET - Obtener booking específico")
    public void testGetSpecificBooking() {
        // Obtener un ID válido primero
        Response allBookings = getAllBookingIds();
        int firstBookingId = allBookings.jsonPath().getInt("[0].bookingid");

        // Obtener el booking específico
        Response response = getBooking(firstBookingId);

        // Verificaciones
        assertEquals(200, response.getStatusCode(), "El status code debería ser 200");

        // Verificar estructura del booking
        response.then()
                .body("firstname", notNullValue())
                .body("lastname", notNullValue())
                .body("totalprice", isA(Integer.class))
                .body("depositpaid", isA(Boolean.class))
                .body("bookingdates", hasKey("checkin"))
                .body("bookingdates", hasKey("checkout"));

        System.out.println("Booking ID: " + firstBookingId);
        System.out.println("Firstname: " + response.jsonPath().getString("firstname"));
    }

    @Test
    @DisplayName("API Escenario 3: POST - Crear nuevo booking")
    public void testCreateNewBooking() {
        String bookingData = """
            {
                "firstname": "Juan",
                "lastname": "Perez",
                "totalprice": 150,
                "depositpaid": true,
                "bookingdates": {
                    "checkin": "2025-01-15",
                    "checkout": "2025-01-20"
                },
                "additionalneeds": "Breakfast"
            }
            """;

        Response response = createBooking(bookingData);

        // Verificar status code
        assertEquals(200, response.getStatusCode(), "El status code debería ser 200");

        // Verificar estructura de respuesta
        response.then()
                .body("bookingid", isA(Integer.class))
                .body("booking.firstname", equalTo("Juan"))
                .body("booking.lastname", equalTo("Perez"))
                .body("booking.totalprice", equalTo(150))
                .body("booking.depositpaid", equalTo(true));

        int bookingId = response.jsonPath().getInt("bookingid");
        System.out.println("Nuevo booking creado con ID: " + bookingId);
    }

    @Test
    @DisplayName("API Escenario 4: GET con filtros - Buscar por nombre")
    public void testGetBookingsByFirstName() {
        // Crear un booking con nombre específico
        String bookingData = """
            {
                "firstname": "TestUser",
                "lastname": "AutoTest",
                "totalprice": 200,
                "depositpaid": false,
                "bookingdates": {
                    "checkin": "2025-02-01",
                    "checkout": "2025-02-05"
                }
            }
            """;

        Response createResponse = createBooking(bookingData);
        assertEquals(200, createResponse.getStatusCode());

        // Buscar bookings por firstname
        Response response = getBookingsByFirstName("TestUser");

        // Verificaciones
        assertEquals(200, response.getStatusCode(), "El status code debería ser 200");

        // Verificar que se encontró al menos un booking
        assertTrue(response.jsonPath().getList("$").size() >= 1,
                "Debería encontrar al menos un booking con firstname 'TestUser'");

        System.out.println("Bookings encontrados: " + response.jsonPath().getList("$").size());
    }

    @Test
    @DisplayName("API Escenario 5: POST - Crear booking con datos mínimos")
    public void testCreateBookingMinimalData() {
        String minimalBookingData = """
            {
                "firstname": "Ana",
                "lastname": "Lopez",
                "totalprice": 100,
                "depositpaid": true,
                "bookingdates": {
                    "checkin": "2025-03-10",
                    "checkout": "2025-03-12"
                }
            }
            """;

        Response response = createBooking(minimalBookingData);

        // Verificar que se puede crear con datos mínimos
        assertEquals(200, response.getStatusCode(), "El status code debería ser 200");

        // Verificar estructura
        response.then()
                .body("bookingid", isA(Integer.class))
                .body("booking.firstname", equalTo("Ana"))
                .body("booking.lastname", equalTo("Lopez"));

        int bookingId = response.jsonPath().getInt("bookingid");
        System.out.println("Booking con datos mínimos creado con ID: " + bookingId);

        // Verificar que se puede obtener después
        Response getResponse = getBooking(bookingId);
        assertEquals(200, getResponse.getStatusCode(), "Debería poder obtener el booking");
    }
}