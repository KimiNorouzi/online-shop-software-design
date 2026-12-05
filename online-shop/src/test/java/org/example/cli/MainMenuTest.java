package org.example.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.example.model.user.Role;
import org.example.model.user.Session;
import org.example.model.user.SessionToken;
import org.example.model.user.UserId;
import org.example.model.user.UserProfile;
import org.example.service.Authenticator;
import org.junit.jupiter.api.Test;

/** Drives the option-based main menu through a scripted console. */
class MainMenuTest {

    @Test
    void runsTheChosenOptionsAndLogsOut() {
        List<String> ran = new ArrayList<>();
        RecordingAuthenticator auth = new RecordingAuthenticator();
        CliSession session = loggedInSession();
        MainMenu menu = new MainMenu(console("2\n1\n0\n"), auth, session, () -> "Test",
                List.of(new MenuOption("First", () -> ran.add("first")),
                        new MenuOption("Second", () -> ran.add("second"))));

        menu.run();

        assertEquals(List.of("second", "first"), ran);
        assertTrue(auth.loggedOut);
        assertFalse(session.isLoggedIn());
    }

    private static ConsoleIO console(String input) {
        return new ConsoleIO(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
    }

    private static CliSession loggedInSession() {
        CliSession session = new CliSession();
        UserId id = new UserId("U-1");
        session.start(new Session(new SessionToken("t"), id, LocalDateTime.now()),
                new UserProfile(id, "Sara Karimi", Optional.empty(), Optional.empty(),
                        Role.CUSTOMER, LocalDateTime.now(), 0));
        return session;
    }

    private static final class RecordingAuthenticator implements Authenticator {
        private boolean loggedOut;

        @Override
        public Session login(String identifier, String rawPassword) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void logout(SessionToken token) {
            loggedOut = true;
        }

        @Override
        public boolean isActive(SessionToken token) {
            return !loggedOut;
        }
    }
}
