/*
 * Tests address book behavior by checking that invalid requests return the
 * expected HTTP errors.
 */
package com.bridgelabz.addressbookapp;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.bridgelabz.addressbookapp.controller.AddressBookController;
import com.bridgelabz.addressbookapp.service.AddressBookService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AddressBookRequestErrorsTests {

    private static final String ROOT = "/addressbook";
    private static final String REQUEST = "{\"name\":\"Mira\",\"phone\":\"0123456789\",\"city\":\"Pune\"}";
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new AddressBookController(new AddressBookService())).build();

    @Test
    void rejectsNonNumericLookupIds() throws Exception {
        // Check that the code rejects non numeric lookup IDs.
        mvc.perform(get(ROOT + "/get/not-a-number")).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMalformedJsonOnCreate() throws Exception {
        // Check that the code rejects malformed JSON on create.
        mvc.perform(post(ROOT + "/create").contentType("application/json").content("{"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnsupportedCreateMediaTypes() throws Exception {
        // Check that the code rejects unsupported create media types.
        mvc.perform(post(ROOT + "/create").contentType("text/plain").content(REQUEST))
            .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void requiresCreateRequestBody() throws Exception {
        // Exercise requires create request body and check the expected outcome.
        mvc.perform(post(ROOT + "/create").contentType("application/json")).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsGetOnTheCreateRoute() throws Exception {
        // Check that the code rejects get on the create route.
        mvc.perform(get(ROOT + "/create")).andExpect(status().isMethodNotAllowed());
    }
}
