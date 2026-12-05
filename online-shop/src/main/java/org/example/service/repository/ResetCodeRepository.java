package org.example.service.repository;

import org.example.model.user.PasswordResetCode;
import org.example.model.user.UserId;

/** Stores the latest password-recovery code of each account. */
public interface ResetCodeRepository extends Repository<UserId, PasswordResetCode> {
}
