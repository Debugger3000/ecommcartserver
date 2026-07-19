package com.ecommerce.ecommcart.service;

import com.ecommerce.ecommcart.dto.UserRequest;
import com.ecommerce.ecommcart.lib.EmailAlreadyExistsException;
import com.ecommerce.ecommcart.lib.UserNotFoundException;
import com.ecommerce.ecommcart.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

/**
 * Thin service that talks directly to the Supabase Postgres database via
 * {@link JdbcClient}. There is no local repository/persistence layer — every
 * call reads from or writes to Supabase and returns the result.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final JdbcClient db;

    /** Maps a {@code users} row into a {@link User}. */
    private static final RowMapper<User> USER_MAPPER = (rs, rowNum) -> User.builder()
            .id(rs.getLong("id"))
            .name(rs.getString("name"))
            .email(rs.getString("email"))
            .createdAt(rs.getTimestamp("created_at").toInstant())
            .updatedAt(rs.getTimestamp("updated_at").toInstant())
            .build();

    // --- Create -------------------------------------------------------------

    @Transactional
    public User create(UserRequest request) {
        if (existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        Instant now = Instant.now();
        Long id = db.sql("""
                        INSERT INTO users (name, email, created_at, updated_at)
                        VALUES (?, ?, ?, ?)
                        RETURNING id
                        """)
                .param(request.name())
                .param(request.email())
                .param(Timestamp.from(now))
                .param(Timestamp.from(now))
                .query(Long.class)
                .single();

        return User.builder()
                .id(id)
                .name(request.name())
                .email(request.email())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    // --- Boilerplate read / update / delete over the users columns ----------

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return db.sql("SELECT id, name, email, created_at, updated_at FROM users ORDER BY id")
                .query(USER_MAPPER)
                .list();
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return db.sql("SELECT id, name, email, created_at, updated_at FROM users WHERE id = ?")
                .param(id)
                .query(USER_MAPPER)
                .optional()
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional
    public User update(Long id, UserRequest request) {
        findById(id); // throws UserNotFoundException if the row is missing

        Instant now = Instant.now();
        db.sql("UPDATE users SET name = ?, email = ?, updated_at = ? WHERE id = ?")
                .param(request.name())
                .param(request.email())
                .param(Timestamp.from(now))
                .param(id)
                .update();

        return findById(id);
    }

    @Transactional
    public void delete(Long id) {
        int rows = db.sql("DELETE FROM users WHERE id = ?")
                .param(id)
                .update();
        if (rows == 0) {
            throw new UserNotFoundException(id);
        }
    }

    // --- Helpers ------------------------------------------------------------

    private boolean existsByEmail(String email) {
        Long count = db.sql("SELECT count(*) FROM users WHERE email = ?")
                .param(email)
                .query(Long.class)
                .single();
        return count != null && count > 0;
    }
}
