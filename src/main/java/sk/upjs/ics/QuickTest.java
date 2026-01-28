package sk.upjs.ics;

import sk.upjs.ics.classes.ClassType;
import sk.upjs.ics.courses.*;
import sk.upjs.ics.coursesinstructors.CourseInstructorDao;
import sk.upjs.ics.coursesinstructors.PostgresCourseInstructorDao;
import sk.upjs.ics.events.EventService;
import sk.upjs.ics.users.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class QuickTest {
    public static void printUsers(UserDao userDao) {
        int k = userDao.fromResources();
        userDao.findAll().forEach(System.out::println);
    }

    public static void main(String[] args) {
//        Map<ClassType, Integer> m1 = new HashMap<>();
//        m1.put(ClassType.LECTURE, 3);
//        m1.putIfAbsent(ClassType.PRACTICE, 1);
//
//        Map<ClassType, Integer> m2 = new HashMap<>();
//        m2.put(ClassType.LECTURE, 3);
//
//        System.out.println(m1.equals(m2));


//        System.out.println(LocalDate.now().getYear());


//        Map<Long, Long> map = new HashMap<>();
//        map.put(2L, 5L);
//        System.out.println(map.get(null));


        EventService eventService = Factory.INSTANCE.getEventService();
//        System.out.println(eventService.findTodayEvents());
    }
}
