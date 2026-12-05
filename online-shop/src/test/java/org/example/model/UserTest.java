package org.example.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.example.model.common.DomainException;
import org.example.model.user.Address;
import org.example.model.user.AddressDetails;
import org.example.model.user.AddressId;
import org.example.model.user.Email;
import org.example.model.user.PasswordHash;
import org.example.model.user.PhoneNumber;
import org.example.model.user.PostalCode;
import org.example.model.user.Role;
import org.example.model.user.User;
import org.example.model.user.UserId;
import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void accountNeedsAnEmailOrAPhone() {
        assertThrows(DomainException.class, () -> User.register(new UserId("U-1"), "Ali",
                null, null, hash(), Role.CUSTOMER, LocalDateTime.now()));
    }

    @Test
    void profileNeverContainsThePassword() {
        User user = sampleUser();
        assertFalse(user.profile().toString().contains("secret-hash"));
        assertFalse(user.toString().contains("secret-hash"));
    }

    @Test
    void firstAddressBecomesDefaultAndDefaultMovesOnRemoval() {
        User user = sampleUser();
        user.addAddress(new Address(new AddressId("A-1"), details("Home")), false);
        user.addAddress(new Address(new AddressId("A-2"), details("Work")), false);
        assertTrue(user.isDefaultAddress(new AddressId("A-1")));
        user.removeAddress(new AddressId("A-1"));
        assertTrue(user.isDefaultAddress(new AddressId("A-2")));
        user.removeAddress(new AddressId("A-2"));
        assertTrue(user.defaultAddress().isEmpty());
    }

    @Test
    void foreignAddressCannotBeUsed() {
        User user = sampleUser();
        assertThrows(DomainException.class, () -> user.address(new AddressId("A-99")));
    }

    @Test
    void editingAnAddressKeepsItsIdentity() {
        User user = sampleUser();
        user.addAddress(new Address(new AddressId("A-1"), details("Home")), true);
        user.updateAddress(new AddressId("A-1"), details("New home"));
        assertEquals("New home", user.address(new AddressId("A-1")).details().title());
    }

    private static User sampleUser() {
        return User.register(new UserId("U-1"), "Ali Ahmadi", new Email("ali@example.com"),
                null, hash(), Role.CUSTOMER, LocalDateTime.now());
    }

    private static PasswordHash hash() {
        return new PasswordHash("secret-hash", "salt");
    }

    private static AddressDetails details(String title) {
        return new AddressDetails(title, "Ali Ahmadi", new PhoneNumber("09121234567"), "Iran",
                "Tehran", "Azadi St.", new PostalCode("1234567890"));
    }
}
