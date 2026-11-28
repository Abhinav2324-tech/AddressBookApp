package com.bridgelabz.addressbookapp;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.addressbookapp.dto.AddressBookDTO;
import com.bridgelabz.addressbookapp.service.AddressBookService;
import org.junit.jupiter.api.Test;

class AddressBookServiceTests {

    private final AddressBookService service = new AddressBookService();

    private AddressBookDTO request(String name) {
        var request = new AddressBookDTO();
        request.name = name;
        request.phone = "0123456789";
        request.city = "Pune";
        return request;
    }

    @Test
    void generatesDistinctIds() throws Exception {
        var first = service.createContact(request("Mira"));
        var second = service.createContact(request("Ravi"));
        assertNotEquals(first.getContactId(), second.getContactId());
    }

    @Test
    void preservesAnIdWhenUpdating() throws Exception {
        var original = service.createContact(request("Mira"));
        var edited = service.updateContact(original.getContactId(), request("Nila"));
        assertEquals(original.getContactId(), edited.getContactId());
        assertEquals("Nila", service.getContactById(edited.getContactId()).getName());
    }

    @Test
    void removesTheRequestedEntryOnly() throws Exception {
        var first = service.createContact(request("Mira"));
        var second = service.createContact(request("Ravi"));
        service.deleteContact(first.getContactId());
        assertEquals(java.util.List.of(second), service.getAllContacts());
    }

    @Test
    void usesNotFoundForAnUnknownId() throws Exception {
        var error = assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> service.getContactById(999));
        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void returnsASnapshotOfTheRecords() throws Exception {
        var snapshot = service.getAllContacts();
        service.createContact(request("Mira"));
        assertTrue(snapshot.isEmpty());
        assertEquals(1, service.getAllContacts().size());
    }
}
