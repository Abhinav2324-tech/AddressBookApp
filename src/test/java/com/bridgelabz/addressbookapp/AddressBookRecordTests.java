/*
 * Tests address book behavior by checking that records keep their identity
 * and copy the supplied field values.
 */
package com.bridgelabz.addressbookapp;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.addressbookapp.dto.AddressBookDTO;
import com.bridgelabz.addressbookapp.model.AddressBookData;
import org.junit.jupiter.api.Test;

class AddressBookRecordTests {

    private AddressBookDTO request(String name) {
        // Exercise request and check the expected outcome.
        var request = new AddressBookDTO();
        request.name = name;
        request.phone = "0123456789";
        request.city = "Pune";
        return request;
    }

    @Test
    void keepsTheSuppliedId() throws Exception {
        // Check that the code keeps the supplied ID.
        assertEquals(12, new AddressBookData(12, request("Mira")).getContactId());
    }

    @Test
    void copiesTheRequestName() throws Exception {
        // Exercise copies the request name and check the expected outcome.
        assertEquals("Mira", new AddressBookData(12, request("Mira")).getName());
    }

    @Test
    void snapshotsValuesFromAMutableRequest() throws Exception {
        // Exercise snapshots values from a mutable request and check the expected outcome.
        var request = request("Mira");
        var record = new AddressBookData(12, request);
        request.name = "Renamed";
        assertEquals("Mira", record.getName());
    }

    @Test
    void keepsDistinctRecordIdsWithIdenticalFields() throws Exception {
        // Check that the code keeps distinct record IDs with identical fields.
        assertNotEquals(new AddressBookData(12, request("Mira")).getContactId(), new AddressBookData(13, request("Mira")).getContactId());
    }

    @Test
    void preservesThePhone() throws Exception {
        // Check that the code preserves the phone.
        assertEquals("0123456789", new AddressBookData(12, request("Mira")).getPhone());
    }

    @Test
    void preservesTheCity() throws Exception {
        // Check that the code preserves the city.
        assertEquals("Pune", new AddressBookData(12, request("Mira")).getCity());
    }
}
