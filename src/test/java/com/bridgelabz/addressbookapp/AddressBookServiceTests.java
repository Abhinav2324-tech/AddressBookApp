/*
 * Tests address book behavior by checking that the service returns the
 * expected results for its supported operations.
 */
package com.bridgelabz.addressbookapp;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.addressbookapp.dto.AddressBookDTO;
import com.bridgelabz.addressbookapp.service.AddressBookService;
import org.junit.jupiter.api.Test;

class AddressBookServiceTests {

    private final AddressBookService service = new AddressBookService();

    private AddressBookDTO request(String name) {
        // Exercise request and check the expected outcome.
        var request = new AddressBookDTO();
        request.name = name;
        request.phone = "0123456789";
        request.city = "Pune";
        return request;
    }

    @Test
    void listsTheSampleRecord() throws Exception {
        // Exercise lists the sample record and check the expected outcome.
        assertEquals(1, service.getAllContacts().size());
    }

    @Test
    void usesTheRequestedIdForLookup() throws Exception {
        // Check that the code uses the requested ID for lookup.
        assertEquals(42, service.getContactById(42).getContactId());
    }

    @Test
    void usesTheSubmittedNameForCreate() throws Exception {
        // Check that the code uses the submitted name for create.
        assertEquals("Mira", service.createContact(request("Mira")).getName());
    }

    @Test
    void usesTheSubmittedNameForUpdate() throws Exception {
        // Check that the code uses the submitted name for update.
        assertEquals("Nila", service.updateContact(9, request("Nila")).getName());
    }

    @Test
    void keepsTheSampleListingAfterDelete() throws Exception {
        // Check that the code keeps the sample listing after delete.
        service.deleteContact(1);
        assertEquals(1, service.getAllContacts().size());
    }
}
