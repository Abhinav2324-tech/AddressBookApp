/*
 * Checks the contact HTTP routes and invalid requests for this use case.
 */
package com.bridgelabz.addressbookapp.controller;

import com.bridgelabz.addressbookapp.service.AddressBookService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AddressBookControllerTest {

    private static final String ROOT = "/addressbook";

    private static final String REQUEST = "{\"name\":\"Mira\",\"phone\":\"0123456789\",\"city\":\"Pune\"}";

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new AddressBookController(new AddressBookService())).build();

    private org.springframework.test.web.servlet.ResultActions createRecord() throws Exception {
        // Exercise create record and check the expected outcome.
        return mvc.perform(post(ROOT + "/create").contentType("application/json").content(REQUEST))
                .andExpect(status().isOk());
    }

    @Test
    void returnsAnEmptyCollectionBeforeCreatingRecords() throws Exception {
        // Check that the code returns an empty collection before creating records.
        mvc.perform(get(ROOT)).andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void returnsCreatedFieldsAndAssignedId() throws Exception {
        // Check that the code returns created fields and assigned ID.
        createRecord().andExpect(jsonPath("$.data.contactId").value(1)).andExpect(jsonPath("$.data.name").value("Mira"));
    }

    @Test
    void readsARecordCreatedInTheSameService() throws Exception {
        // Exercise reads a record created in the same service and check the expected outcome.
        createRecord();
        mvc.perform(get(ROOT + "/get/1")).andExpect(status().isOk()).andExpect(jsonPath("$.data.contactId").value(1));
    }

    @Test
    void updatesTheRequestedId() throws Exception {
        // Check that the code updates the requested ID.
        createRecord();
        mvc.perform(put(ROOT + "/update/1").contentType("application/json").content(REQUEST.replace("Mira", "Sana")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Sana"));
    }

    @Test
    void deletesARecordAndReturnsNotFoundOnLookup() throws Exception {
        // Check that the code deletes a record and returns not found on lookup.
        createRecord();
        mvc.perform(delete(ROOT + "/delete/1")).andExpect(status().isOk());
        mvc.perform(get(ROOT + "/get/1")).andExpect(status().isNotFound());
    }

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
