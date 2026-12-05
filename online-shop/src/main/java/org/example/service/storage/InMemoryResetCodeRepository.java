package org.example.service.storage;

import org.example.model.user.PasswordResetCode;
import org.example.model.user.UserId;
import org.example.service.repository.ResetCodeRepository;

/** In-memory implementation of {@link ResetCodeRepository}. */
public class InMemoryResetCodeRepository extends AbstractInMemoryRepository<UserId, PasswordResetCode>
        implements ResetCodeRepository {

    public InMemoryResetCodeRepository() {
        super(PasswordResetCode::userId);
    }
}
