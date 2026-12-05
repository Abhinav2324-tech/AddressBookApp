/*
 * Checks the contact operations provided by this use case.
 */
package com.bridgelabz.addressbookapp.service;

import com.bridgelabz.addressbookapp.dto.AddressBookDTO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AddressBookServiceTest {

    private final AddressBookService service = new AddressBookService();

    private AddressBookDTO request(String name) {
        // Create a contact request with known fields.
        var request = new AddressBookDTO();
        request.name = name;
        request.phone = "0123456789";
        request.city = "Pune";
        return request;
    }

    @Test
    void listsTheSampleRecord() throws Exception {
        // Check the pre-CRUD service supplies the single built-in sample record.
        assertEquals(1, service.getAllContacts().size());
    }

    @Test
    void usesTheRequestedIdForLookup() throws Exception {
        // Check that the code uses the requested ID for lookup.
        assertEquals(42, service.getContactById(42).getContactId());
    }

    @Test
    void usesTheSubmittedNameForCreate() throws Exception {
        // Create a response record and check it carries the submitted name.
        assertEquals("Mira", service.createContact(request("Mira")).getName());
    }

    @Test
    void usesTheSubmittedNameForUpdate() throws Exception {
        // Send an update request and verify the returned record reflects the submitted name.
        assertEquals("Nila", service.updateContact(9, request("Nila")).getName());
    }

    @Test
    void keepsTheSampleListingAfterDelete() throws Exception {
        // Confirm that deletion does not remove the built-in sample before persistence is introduced.
        service.deleteContact(1);
        assertEquals(1, service.getAllContacts().size());
    }
}
