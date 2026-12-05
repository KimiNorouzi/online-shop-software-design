package org.example.service.dto;

/**
 * The data a guest enters in the sign-up form.
 *
 * <p>Values are raw text exactly as typed; {@code RegistrationService} validates them.
 *
 * @param fullName    the guest's full name
 * @param email       an e-mail address, or blank
 * @param phone       a mobile number, or blank
 * @param rawPassword the chosen password
 */
public record RegistrationRequest(String fullName, String email, String phone,
        String rawPassword) {

    @Override
    public String toString() {
        return "RegistrationRequest[" + fullName + ", " + email + ", " + phone + "]";
    }
}
