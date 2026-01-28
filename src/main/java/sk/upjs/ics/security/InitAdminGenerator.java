package sk.upjs.ics.security;

import org.springframework.security.crypto.bcrypt.BCrypt;
import sk.upjs.ics.Factory;

import java.util.Scanner;

public class InitAdminGenerator {
    public static void main(String[] args) {
        var jdbcOperations = Factory.INSTANCE.getJdbcOperations();

        var scanner = new Scanner(System.in);

        System.out.println("This program will create an admin user in the database.");
        System.out.println("Please enter new email:");
        var adminEmail = scanner.nextLine();
        System.out.println("Please enter new password:");
        var adminPassword = scanner.nextLine();

        var salt = BCrypt.gensalt();
        var adminPasswordHash = BCrypt.hashpw(adminPassword, salt);

        long id = -1;
        var existingMinId = jdbcOperations.queryForObject("SELECT MIN(id) FROM users WHERE id < 0", Long.class);
        if (existingMinId != null) {
            id = existingMinId - 1;
        }


        jdbcOperations.update(
                "INSERT INTO unit.users (id, name, surname, email, role, password_hash, birthdate) " +
                        "VALUES (?, ?, ?, ?, 'ADMIN', ?, '2000-01-01')",
                id,
                "Admin",
                "Admin",
                adminEmail,
                adminPasswordHash
        );


        System.out.printf("Admin created with email `%s` password: `%s`%n", adminEmail, adminPassword);
    }

}
