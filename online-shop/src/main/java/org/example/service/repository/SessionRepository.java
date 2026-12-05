package org.example.service.repository;

import org.example.model.user.Session;
import org.example.model.user.SessionToken;

/** Stores login sessions by their token. */
public interface SessionRepository extends Repository<SessionToken, Session> {
}
