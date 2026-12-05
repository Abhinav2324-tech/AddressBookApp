/*
 * Exercises the contact service contract through its branch-specific implementation.
 */
package com.bridgelabz.addressbookapp.service;

import com.bridgelabz.addressbookapp.dto.AddressBookDTO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IAddressBookServiceTest {

    private final IAddressBookService service = new AddressBookService();

    private static AddressBookDTO contact(String name, String city) {
        // Populate the same contact fields accepted by the service interface.
        var request = new AddressBookDTO();
        request.name = name;
        request.phone = "0123456789";
        request.city = city;
        return request;
    }

    @Test
    void listsContactsThroughTheInterface() {
        // Check the initial listing defined by this use case.
        assertTrue(service.getAllContacts().isEmpty());
    }

    @Test
    void looksUpAContactById() {
        // Verify which contact the ID lookup resolves.
        var created = service.createContact(contact("Mira", "Pune"));
        assertEquals("Mira", service.getContactById(created.getContactId()).getName());
    }

    @Test
    void returnsTheSubmittedContactOnCreate() {
        // Check that creation carries a leading zero in the phone field.
        assertEquals("0123456789", service.createContact(contact("Mira", "Pune")).getPhone());
    }

    @Test
    void updatesTheSelectedContact() {
        // Check that the update preserves the selected ID and returns the new city.
        int id = service.createContact(contact("Mira", "Pune")).getContactId();
        var updated = service.updateContact(id, contact("Mira", "Mumbai"));
        assertEquals(id, updated.getContactId());
        assertEquals("Mumbai", updated.getCity());
    }

    @Test
    void handlesDeletionAccordingToTheStorageContract() {
        // Check the listing after invoking deletion through the interface.
        int id = service.createContact(contact("Mira", "Pune")).getContactId();
        service.deleteContact(id);
        assertTrue(service.getAllContacts().isEmpty());
    }
}
