package sk.upjs.ics.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sk.upjs.ics.users.Role;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Principal {
    private Long id;
    private String name;
    private String email;
    private Role role;
}
