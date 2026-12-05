package org.example.cli;

import java.util.List;
import java.util.Objects;

import org.example.model.user.PasswordPolicy;
import org.example.model.user.Session;
import org.example.model.user.UserProfile;
import org.example.service.Authenticator;
import org.example.service.PasswordRecoveryService;
import org.example.service.ProfileService;
import org.example.service.RegistrationService;
import org.example.service.dto.RegistrationRequest;
import org.example.service.notification.SentNotifications;

/** What a visitor who is not logged in can do: browse, sign up, log in, recover a password. */
public class GuestMenu extends Menu {

    private final RegistrationService registration;
    private final PasswordRecoveryService recovery;
    private final Authenticator auth;
    private final ProfileService profiles;
    private final SentNotifications sentMessages;
    private final CatalogMenu catalogMenu;
    private final CliSession session;

    public GuestMenu(ConsoleIO io, RegistrationService registration,
            PasswordRecoveryService recovery, Authenticator auth,
            ProfileService profiles, SentNotifications sentMessages, CatalogMenu catalogMenu,
            CliSession session) {
        super(io);
        this.registration = Objects.requireNonNull(registration, "registration");
        this.recovery = Objects.requireNonNull(recovery, "recovery");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.sentMessages = Objects.requireNonNull(sentMessages, "sentMessages");
        this.catalogMenu = Objects.requireNonNull(catalogMenu, "catalogMenu");
        this.session = Objects.requireNonNull(session, "session");
    }

    /**
     * Shows the guest menu until the user logs in or exits.
     *
     * <p>EFFECTS: Returns true after a successful login, false if the user chose to exit.
     */
    public boolean run() {
        while (true) {
            int choice = io.choose("Welcome, guest", List.of("Browse the store", "Sign up",
                    "Log in", "Forgot my password"), "Exit");
            switch (choice) {
                case 1 -> catalogMenu.run();
                case 2 -> attempt(this::signUp);
                case 3 -> {
                    if (attempt(this::logIn)) {
                        return true;
                    }
                }
                case 4 -> attempt(this::recoverPassword);
                default -> {
                    return false;
                }
            }
        }
    }

    private void signUp() {
        io.title("Sign up");
        io.println("Enter an e-mail, a mobile number, or both.");
        String name = io.readRequired("Full name");
        String email = io.readLine("E-mail (optional)");
        String phone = io.readLine("Mobile 09XXXXXXXXX (optional)");
        io.println("Password: " + PasswordPolicy.MIN_LENGTH + "-" + PasswordPolicy.MAX_LENGTH
                + " characters with letters and digits.");
        String password = io.readRequired("Password");
        UserProfile profile =
                registration.register(new RegistrationRequest(name, email, phone, password));
        io.success("Account " + profile.id() + " was created. You can log in now.");
    }

    private void logIn() {
        io.title("Log in");
        String identifier = io.readLine("E-mail or mobile number");
        String password = io.readLine("Password");
        Session newSession = auth.login(identifier, password);
        UserProfile profile = profiles.viewProfile(newSession.token());
        session.start(newSession, profile);
        io.success("Welcome, " + profile.fullName() + "!");
    }

    private void recoverPassword() {
        io.title("Password recovery");
        String identifier = io.readRequired("Your registered e-mail or mobile number");
        String destination = recovery.requestPasswordReset(identifier);
        sentMessages.latestFor(destination).ifPresent(message -> io.println(
                "[simulated message to " + destination + "] " + message.body()));
        String code = io.readRequired("Recovery code");
        String newPassword = io.readRequired("New password");
        recovery.resetPassword(identifier, code, newPassword);
        io.success("Your password was changed. You can log in now.");
    }
}
