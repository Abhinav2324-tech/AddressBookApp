package com.bridgelabz.addressbookapp;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.bridgelabz.addressbookapp.controller.AddressBookController;
import com.bridgelabz.addressbookapp.service.AddressBookService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AddressBookRoutesTests {

    private static final String ROOT = "/addressbook";
    private static final String REQUEST = "{\"name\":\"Mira\",\"phone\":\"0123456789\",\"city\":\"Pune\"}";
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new AddressBookController(new AddressBookService())).build();

    @Test
    void returnsStructuredListResponse() throws Exception {
        mvc.perform(get(ROOT)).andExpect(status().isOk()).andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void returnsTheRequestedId() throws Exception {
        mvc.perform(get(ROOT + "/get/7")).andExpect(status().isOk()).andExpect(jsonPath("$.data.contactId").value(7));
    }

    @Test
    void mapsSubmittedFieldsOnCreate() throws Exception {
        mvc.perform(post(ROOT + "/create").contentType("application/json").content(REQUEST))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Mira"));
    }

    @Test
    void mapsTheUpdateIdentifiers() throws Exception {
        mvc.perform(put(ROOT + "/update/7").contentType("application/json").content(REQUEST))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.contactId").value(7));
    }

    @Test
    void returnsTheRequestedIdOnDelete() throws Exception {
        mvc.perform(delete(ROOT + "/delete/7")).andExpect(status().isOk()).andExpect(jsonPath("$.data").value(7));
    }
}
