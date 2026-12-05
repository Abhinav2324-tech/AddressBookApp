/*
 * Checks that contact request fields survive JSON binding.
 */
package com.bridgelabz.addressbookapp.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tools.jackson.databind.json.JsonMapper;

class AddressBookDTOTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void readsAContactName() {
        // Deserialize the request used by the controller and check the supplied name.
        var dto = mapper.readValue("{\"name\":\"Mira\"}", AddressBookDTO.class);
        assertEquals("Mira", dto.name);
    }

    @Test
    void keepsThePhoneAsText() {
        // Keep a leading zero to distinguish a telephone number from a numeric value.
        var dto = mapper.readValue("{\"phone\":\"0123456789\"}", AddressBookDTO.class);
        assertEquals("0123456789", dto.phone);
    }

    @Test
    void readsTheSuppliedCity() {
        // Verify an address with spaces can be read without trimming its city name.
        var dto = mapper.readValue("{\"city\":\"New Delhi\"}", AddressBookDTO.class);
        assertEquals("New Delhi", dto.city);
    }

    @Test
    void leavesOmittedFieldsUnspecified() {
        // Read an empty request without inventing contact details.
        var dto = mapper.readValue("{}", AddressBookDTO.class);
        assertNull(dto.name);
        assertNull(dto.phone);
        assertNull(dto.city);
    }

    @Test
    void serializesTheContactFieldsUnderTheirOwnKeys() {
        // Serialize a request with non-ASCII text and verify its keys and values.
        var dto = new AddressBookDTO();
        dto.name = "José";
        dto.phone = "0123";
        dto.city = "Pune";
        var json = mapper.readTree(mapper.writeValueAsString(dto));
        assertEquals("José", json.get("name").asText());
        assertEquals("0123", json.get("phone").asText());
        assertEquals("Pune", json.get("city").asText());
    }
}
