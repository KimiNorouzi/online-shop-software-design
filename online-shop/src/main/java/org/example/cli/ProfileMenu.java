package org.example.cli;

import java.util.List;
import java.util.Objects;

import org.example.model.user.Address;
import org.example.model.user.AddressDetails;
import org.example.model.user.AddressId;
import org.example.model.user.SessionToken;
import org.example.model.user.UserProfile;
import org.example.service.ProfileService;

/** The customer's profile page and address book. */
public class ProfileMenu extends Menu {

    private final ProfileService profiles;
    private final CliSession session;
    private final AddressForm addressForm;

    public ProfileMenu(ConsoleIO io, ProfileService profiles, CliSession session) {
        super(io);
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.session = Objects.requireNonNull(session, "session");
        this.addressForm = new AddressForm(io);
    }

    /** Shows the profile menu until the user goes back. */
    public void run() {
        while (true) {
            int choice = io.choose("My profile", List.of("View profile", "Edit profile",
                    "Address book", "Add an address", "Edit an address", "Delete an address",
                    "Set the default address"), "Back");
            switch (choice) {
                case 1 -> attempt(this::showProfile);
                case 2 -> attempt(this::editProfile);
                case 3 -> attempt(this::showAddresses);
                case 4 -> attempt(this::addAddress);
                case 5 -> attempt(this::editAddress);
                case 6 -> attempt(this::deleteAddress);
                case 7 -> attempt(this::setDefaultAddress);
                default -> {
                    return;
                }
            }
        }
    }

    /**
     * Adds an address interactively and returns it; also used during checkout when the
     * customer has no address yet.
     */
    public Address addAddress() {
        AddressDetails details = addressForm.read();
        boolean makeDefault = io.confirm("Use it as the default address?");
        Address address = profiles.addAddress(token(), details, makeDefault);
        io.success("Address " + address.id() + " was added.");
        return address;
    }

    private void showProfile() {
        UserProfile profile = profiles.viewProfile(token());
        io.title("Profile");
        io.println("Account id:  " + profile.id());
        io.println("Full name:   " + profile.fullName());
        io.println("E-mail:      " + profile.email().map(Object::toString).orElse("-"));
        io.println("Mobile:      " + profile.phone().map(Object::toString).orElse("-"));
        io.println("Member since " + ConsoleFormatter.dateTime(profile.registeredAt()));
        io.println("Addresses:   " + profile.addressCount());
    }

    private void editProfile() {
        UserProfile current = profiles.viewProfile(token());
        String currentEmail = current.email().map(Object::toString).orElse("");
        String currentPhone = current.phone().map(Object::toString).orElse("");
        io.println("Press Enter to keep the current value, or type '-' to remove it.");
        String name = keep(io.readLine("Full name [" + current.fullName() + "]"),
                current.fullName());
        String email = keep(io.readLine("E-mail [" + currentEmail + "]"), currentEmail);
        String phone = keep(io.readLine("Mobile [" + currentPhone + "]"), currentPhone);
        profiles.updateProfile(token(), name, email, phone);
        io.success("Your profile was updated.");
    }

    private void showAddresses() {
        List<Address> addresses = profiles.listAddresses(token());
        if (addresses.isEmpty()) {
            io.println("Your address book is empty.");
            return;
        }
        io.title("Address book");
        for (Address address : addresses) {
            io.println(ConsoleFormatter.address(address,
                    profiles.isDefaultAddress(token(), address.id())));
        }
    }

    private void editAddress() {
        showAddresses();
        AddressId addressId = io.read("Address id to edit", InputParsers::addressId);
        profiles.updateAddress(token(), addressId, addressForm.read());
        io.success("Address " + addressId + " was updated.");
    }

    private void deleteAddress() {
        showAddresses();
        AddressId addressId = io.read("Address id to delete", InputParsers::addressId);
        if (io.confirm("Delete address " + addressId + "?")) {
            profiles.removeAddress(token(), addressId);
            io.success("Address " + addressId + " was deleted.");
        }
    }

    private void setDefaultAddress() {
        showAddresses();
        AddressId addressId = io.read("Address id to make default", InputParsers::addressId);
        profiles.setDefaultAddress(token(), addressId);
        io.success("Address " + addressId + " is now your default address.");
    }

    private SessionToken token() {
        return session.requireToken();
    }

    private static String keep(String typed, String current) {
        if (typed.isEmpty()) {
            return current;
        }
        return typed.equals("-") ? "" : typed;
    }
}
