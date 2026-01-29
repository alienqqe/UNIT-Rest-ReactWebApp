package sk.upjs.ics.restServer;

import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import sk.upjs.ics.Factory;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.security.AuthService;
import sk.upjs.ics.security.AuthServiceImpl;
import sk.upjs.ics.users.User;
import sk.upjs.ics.users.UserDao;

@RestController
@RequestMapping("/users")
public class UserRestController {

    public record UserCreateRequest(User user, String password) {}

    private final UserDao userDao = Factory.INSTANCE.getUserDao();
    private final AuthService authService = new AuthServiceImpl();

    @GetMapping
    public List<User> listUsers(@RequestParam(value = "q", required = false) String query) {
        List<User> users = userDao.findAll();
        return filterUsers(users, query);
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable("id") long id) {
        try {
            return userDao.findById(id);
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User create(@RequestBody UserCreateRequest req) {
        if (req.password() == null || req.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        }
        try {
            User newUser = userDao.create(req.user().withId(null));
            authService.updatePasswordForUser(newUser.id(), req.password());
            return newUser;
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists", e);
        } catch (DataAccessException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @PutMapping("/{id}")
    public User update(@PathVariable("id") long id, @RequestBody UserCreateRequest req) {
        try {
            // ensures that user exists
            userDao.findById(id);

            if (req.password() != null && !req.password().isBlank()) {
                authService.updatePasswordForUser(id, req.password());
            }
            return userDao.update(req.user().withId(id));
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists", e);
        } catch (DataAccessException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") long id) {
        try {
            userDao.findById(id);
            userDao.delete(id);
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }

    private List<User> filterUsers(List<User> users, String query) {
        if (query == null || query.isBlank()) {
            return users;
        }
        String q = query.toLowerCase();
        return users.stream()
                .filter(u -> contains(u.name(), q) || contains(u.surname(), q)
                        || contains(u.email(), q) || contains(u.role().name(), q)
                        || contains(u.gender().name(), q))
                .toList();
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }
}
