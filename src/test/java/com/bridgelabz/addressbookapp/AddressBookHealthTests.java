/*
 * Exercises address book health behavior and checks the expected results for
 * the cases in this use case.
 */
package com.bridgelabz.addressbookapp;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.bridgelabz.addressbookapp.controller.AddressBookHealthController;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AddressBookHealthTests {

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new AddressBookHealthController()).build();

    @Test
    void reportsUpAtTheHealthRoute() throws Exception {
        // Exercise reports up at the health route and check the expected outcome.
        mvc.perform(get("/addressbook/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void servesTheStatusAsJson() throws Exception {
        // Exercise serves the status as JSON and check the expected outcome.
        mvc.perform(get("/addressbook/health").accept("application/json")).andExpect(content().contentTypeCompatibleWith("application/json"));
    }

    @Test
    void advertisesGetForTheHealthRoute() throws Exception {
        // Exercise advertises get for the health route and check the expected outcome.
        mvc.perform(options("/addressbook/health")).andExpect(status().isOk())
            .andExpect(header().string("Allow", org.hamcrest.Matchers.containsString("GET")));
    }

    @Test
    void rejectsPostToTheReadOnlyHealthRoute() throws Exception {
        // Check that the code rejects post to the read only health route.
        mvc.perform(post("/addressbook/health")).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void rejectsAnUnsupportedRepresentation() throws Exception {
        // Check that the code rejects an unsupported representation.
        mvc.perform(get("/addressbook/health").accept("application/xml")).andExpect(status().isNotAcceptable());
    }
}
