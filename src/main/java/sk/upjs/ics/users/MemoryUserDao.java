package sk.upjs.ics.users;

import sk.upjs.ics.exceptions.NotFoundException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class MemoryUserDao implements UserDao {
    private final List<User> users;
    private long nextId;

    public MemoryUserDao(List<User> users) {
        this.users = users;
        nextId = users.stream()
                .map(User::id)
                .max(Comparator.naturalOrder())
                .orElse(0L) + 1;
    }

    @Override
    public User create(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User is null");
        }
        if (user.id() != null) {
            throw new IllegalArgumentException("User id is already set");
        }

        user = user.withId(nextId++);
        users.add(user);
        return user;
    }

    @Override
    public List<User> findAll() {
        return users;
    }

    @Override
    public User findById(long id) {
        return users.stream()
                .filter(u -> u.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("User with id " + id + " not found"));
    }

    @Override
    public Map<Long, List<User>> findInstructorsByClassIdIn(Long[] classIds) {
        return Map.of();
    }

    @Override
    public Map<Long, List<User>> findInstructorsByCourseIdIn(Long[] courseIds) {
        return Map.of();
    }

    @Override
    public Map<Long, List<User>> findUsersByEventIdInAndRole(Long[] eventIds, Role role) {
        return null;
    }

    @Override
    public User update(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User is null");
        }
        if (user.id() == null) {
            throw new IllegalArgumentException("User doesn't have id");
        }

        int index = -1;
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).id().equals(user.id())) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            throw new NotFoundException("User with id " + user.id() + " not found");
        }

        users.set(index, user);
        return user;
    }

    @Override
    public void delete(long id) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).id().equals(id)) {
                users.remove(i);
                break;
            }
        }
    }

    @Override
    public int fromResources() {
        Set<Long> existingIds = users.stream()
                .map(User::id)
                .collect(Collectors.toSet());

        Scanner sc;
        try {
            InputStream usersInputStream = MemoryUserDao.class.getResourceAsStream("../sample_data/users.csv");
            if (usersInputStream == null) {
                throw new FileNotFoundException("Could not find the resource file");
            }
            sc = new Scanner(usersInputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        int loaded = 0;
        long maxId = nextId - 1;
        sc.nextLine(); // skip header
        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            if (line.isBlank()) {
                continue;
            }

            String[] parts = line.splitWithDelimiters(",", 0);

            long id = Long.parseLong(parts[0]);
            maxId = Math.max(id, maxId);
            if (existingIds.contains(id)) {
                continue;
            }

            String name = parts[2];
            String surname = parts[4];
            String email = parts[6];

            Gender gender = Gender.UNKNOWN;
            if (!parts[8].isBlank()) {
                gender = Gender.valueOf(parts[8]);
            }
            LocalDate birthdate = LocalDate.parse(parts[10]);
            boolean active = Boolean.parseBoolean(parts[12]);
            Role role = Role.valueOf(parts[14]);

            User user = new User(id, name, surname, email, gender, birthdate, active, role);
            users.add(user);
            loaded++;
        }
        nextId = maxId + 1;
        return loaded;
    }
}
