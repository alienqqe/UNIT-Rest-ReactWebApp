package sk.upjs.ics.security;

import lombok.Getter;
import lombok.Setter;
import sk.upjs.ics.users.Role;

public enum Auth {
    INSTANCE;

//    @Getter
//    @Setter
//    private Principal principal;

    private Principal principal = new Principal(1L, "John", "john.doe@student.upjs.sk", Role.STUDENT);

    public boolean isAuthenticated() {
        return principal != null;
    }


    public Principal getPrincipal() {
        return principal;
    }


    public void login(Principal principal) {
        this.principal = principal;
    }


    public void logout() {
        this.principal = null;
    }
}
