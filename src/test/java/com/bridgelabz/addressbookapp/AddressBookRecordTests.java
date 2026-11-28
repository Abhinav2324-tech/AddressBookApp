package com.bridgelabz.addressbookapp;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.addressbookapp.dto.AddressBookDTO;
import com.bridgelabz.addressbookapp.model.AddressBookData;
import org.junit.jupiter.api.Test;

class AddressBookRecordTests {

    private AddressBookDTO request(String name) {
        var request = new AddressBookDTO();
        request.name = name;
        request.phone = "0123456789";
        request.city = "Pune";
        return request;
    }

    @Test
    void keepsTheSuppliedId() throws Exception {
        assertEquals(12, new AddressBookData(12, request("Mira")).getContactId());
    }

    @Test
    void copiesTheRequestName() throws Exception {
        assertEquals("Mira", new AddressBookData(12, request("Mira")).getName());
    }

    @Test
    void snapshotsValuesFromAMutableRequest() throws Exception {
        var request = request("Mira");
        var record = new AddressBookData(12, request);
        request.name = "Renamed";
        assertEquals("Mira", record.getName());
    }

    @Test
    void keepsDistinctRecordIdsWithIdenticalFields() throws Exception {
        assertNotEquals(new AddressBookData(12, request("Mira")).getContactId(), new AddressBookData(13, request("Mira")).getContactId());
    }

    @Test
    void preservesThePhone() throws Exception {
        assertEquals("0123456789", new AddressBookData(12, request("Mira")).getPhone());
    }

    @Test
    void preservesTheCity() throws Exception {
        assertEquals("Pune", new AddressBookData(12, request("Mira")).getCity());
    }
}
