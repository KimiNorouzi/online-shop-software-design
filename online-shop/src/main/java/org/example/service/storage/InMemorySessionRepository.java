package org.example.service.storage;

import org.example.model.user.Session;
import org.example.model.user.SessionToken;
import org.example.service.repository.SessionRepository;

/** In-memory implementation of {@link SessionRepository}. */
public class InMemorySessionRepository extends AbstractInMemoryRepository<SessionToken, Session>
        implements SessionRepository {

    public InMemorySessionRepository() {
        super(Session::token);
    }
}
