package pl.gridmaintenance.user;

public final class PasswordPolicy {

    public static final int MIN_LENGTH = 12;
    // BCrypt ignores everything after 72 bytes
    public static final int MAX_LENGTH = 72;

    private PasswordPolicy() {
    }
}
