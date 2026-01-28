package sk.upjs.ics.courses;

import sk.upjs.ics.classes.ClassType;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.users.Gender;
import sk.upjs.ics.users.MemoryUserDao;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public class MemoryCourseDao implements CourseDao {
    private final List<Course> courses;

    public MemoryCourseDao(List<Course> courses) {
        this.courses = courses;
    }

    @Override
    public Course create(Course course) {
        return null;
    }

    @Override
    public List<Course> findAll() {
        return courses;
    }

    @Override
    public Course findById(long id) {
        return courses.stream()
                .filter(course -> course.id() == id)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Course with id " + id + " not found"));
    }

    @Override
    public List<Course> findByIds(Collection<Long> courseIds) {
        return List.of();
    }

    @Override
    public Course update(Course course) {
        return null;
    }

    @Override
    public void delete(long id) {

    }

    @Override
    public int fromResources() {
        try (var coursesInputStream = MemoryCourseDao.class.getResourceAsStream("../sample_data/courses.csv")) {
            Objects.requireNonNull(coursesInputStream);
            Scanner sc = new Scanner(coursesInputStream);
            sc.nextLine();
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (line.isBlank()) {
                    continue;
                }

                String[] parts = line.splitWithDelimiters(",", -1);
                long id = Long.parseLong(parts[0]);
                String name = parts[2];
                String code = parts[4];
                int credits = Integer.parseInt(parts[6]);
                Semester semester = Semester.valueOf(parts[8]);
                Completion completion = Completion.valueOf(parts[10]);

                Map<ClassType, Integer> classHours = new HashMap<>();
                String[] partsForHours = parts[12].split(";");
                for (String part : partsForHours) {
                    if (!part.isBlank()) {
                        String[] kv = part.split(":");
                        classHours.put(ClassType.valueOf(kv[0]), Integer.parseInt(kv[1]));
                    }
                }

                Map<ClassType, Integer> classAbsences = new HashMap<>();
                String[] partsForAbsences = parts[14].split(";");
                for (String part : partsForAbsences) {
                    if (!part.isBlank()) {
                        String[] kv = part.split(":");
                        classAbsences.put(ClassType.valueOf(kv[0]), Integer.parseInt(kv[1]));
                    }
                }

                Course course = new Course(id, name, code, credits, semester, completion, classHours, classAbsences);
                courses.add(course);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return courses.size();
    }
}
