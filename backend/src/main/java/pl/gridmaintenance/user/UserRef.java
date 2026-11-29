package pl.gridmaintenance.user;

import java.util.UUID;

public record UserRef(UUID id, String fullName) {

    public static UserRef from(User user) {
        return user == null ? null : new UserRef(user.getId(), user.getFullName());
    }
}
