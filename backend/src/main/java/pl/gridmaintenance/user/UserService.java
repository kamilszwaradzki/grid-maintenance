package pl.gridmaintenance.user;

import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gridmaintenance.common.error.ConflictException;
import pl.gridmaintenance.common.error.InvalidRequestException;
import pl.gridmaintenance.common.error.NotFoundException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    private static final Sort BY_NAME = Sort.by("fullName");

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    UserService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<User> list(Role role) {
        return role == null ? users.findAll(BY_NAME) : users.findByRole(role, BY_NAME);
    }

    @Transactional(readOnly = true)
    public User get(UUID id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("User", id));
    }

    public User create(String email, String fullName, Role role, String password) {
        String normalizedEmail = normalizeEmail(email);
        if (users.existsByEmail(normalizedEmail)) {
            throw ConflictException.duplicate("email", "User with email %s already exists".formatted(normalizedEmail));
        }
        return users.save(new User(normalizedEmail, fullName.strip(), passwordEncoder.encode(password), role));
    }

    public User update(UUID id, UpdateUserRequest request, User actor) {
        User user = get(id);
        if (user.getVersion() != request.version()) {
            throw ConflictException.staleVersion();
        }
        if (user.is(actor) && (!request.enabled() || request.role() != Role.ADMIN)) {
            throw new ConflictException("You cannot disable your own account or remove your own admin role.");
        }
        user.update(request.fullName().strip(), request.role(), request.enabled());
        return users.saveAndFlush(user);
    }

    public void changePassword(User user, String currentPassword, String newPassword) {
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new InvalidRequestException("currentPassword", "Current password is incorrect");
        }
        user.changePasswordHash(passwordEncoder.encode(newPassword));
        users.save(user);
    }

    public static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
