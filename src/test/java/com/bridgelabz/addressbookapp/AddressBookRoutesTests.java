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

        private org.springframework.test.web.servlet.ResultActions createRecord() throws Exception {
            return mvc.perform(post(ROOT + "/create").contentType("application/json").content(REQUEST))
                    .andExpect(status().isOk());
        }

    @Test
    void returnsAnEmptyCollectionBeforeCreatingRecords() throws Exception {
        mvc.perform(get(ROOT)).andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void returnsCreatedFieldsAndAssignedId() throws Exception {
        createRecord().andExpect(jsonPath("$.data.contactId").value(1)).andExpect(jsonPath("$.data.name").value("Mira"));
    }

    @Test
    void readsARecordCreatedInTheSameService() throws Exception {
        createRecord();
        mvc.perform(get(ROOT + "/get/1")).andExpect(status().isOk()).andExpect(jsonPath("$.data.contactId").value(1));
    }

    @Test
    void updatesTheRequestedId() throws Exception {
        createRecord();
        mvc.perform(put(ROOT + "/update/1").contentType("application/json").content(REQUEST.replace("Mira", "Sana")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Sana"));
    }

    @Test
    void deletesARecordAndReturnsNotFoundOnLookup() throws Exception {
        createRecord();
        mvc.perform(delete(ROOT + "/delete/1")).andExpect(status().isOk());
        mvc.perform(get(ROOT + "/get/1")).andExpect(status().isNotFound());
    }
}
