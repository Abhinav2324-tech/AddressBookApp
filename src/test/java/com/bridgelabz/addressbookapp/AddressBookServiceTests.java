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
    void listsTheSampleRecord() throws Exception {
        assertEquals(1, service.getAllContacts().size());
    }

    @Test
    void usesTheRequestedIdForLookup() throws Exception {
        assertEquals(42, service.getContactById(42).getContactId());
    }

    @Test
    void usesTheSubmittedNameForCreate() throws Exception {
        assertEquals("Mira", service.createContact(request("Mira")).getName());
    }

    @Test
    void usesTheSubmittedNameForUpdate() throws Exception {
        assertEquals("Nila", service.updateContact(9, request("Nila")).getName());
    }

    @Test
    void keepsTheSampleListingAfterDelete() throws Exception {
        service.deleteContact(1);
        assertEquals(1, service.getAllContacts().size());
    }
}
