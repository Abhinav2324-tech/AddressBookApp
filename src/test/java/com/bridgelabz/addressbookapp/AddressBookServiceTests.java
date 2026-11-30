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
    void generatesDistinctIds() throws Exception {
        // Exercise generates distinct IDs and check the expected outcome.
        var first = service.createContact(request("Mira"));
        var second = service.createContact(request("Ravi"));
        assertNotEquals(first.getContactId(), second.getContactId());
    }

    @Test
    void preservesAnIdWhenUpdating() throws Exception {
        // Check that the code preserves an ID when updating.
        var original = service.createContact(request("Mira"));
        var edited = service.updateContact(original.getContactId(), request("Nila"));
        assertEquals(original.getContactId(), edited.getContactId());
        assertEquals("Nila", service.getContactById(edited.getContactId()).getName());
    }

    @Test
    void removesTheRequestedEntryOnly() throws Exception {
        // Exercise removes the requested entry only and check the expected outcome.
        var first = service.createContact(request("Mira"));
        var second = service.createContact(request("Ravi"));
        service.deleteContact(first.getContactId());
        assertEquals(java.util.List.of(second), service.getAllContacts());
    }

    @Test
    void usesNotFoundForAnUnknownId() throws Exception {
        // Check that the code uses not found for an unknown ID.
        var error = assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> service.getContactById(999));
        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void returnsASnapshotOfTheRecords() throws Exception {
        // Check that the code returns a snapshot of the records.
        var snapshot = service.getAllContacts();
        service.createContact(request("Mira"));
        assertTrue(snapshot.isEmpty());
        assertEquals(1, service.getAllContacts().size());
    }
}
