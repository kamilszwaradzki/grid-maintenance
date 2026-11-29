package pl.gridmaintenance.user;

public enum Role {
    TECHNICIAN,
    MANAGER,
    ADMIN;

    public boolean isManagerOrAdmin() {
        return this == MANAGER || this == ADMIN;
    }
}
