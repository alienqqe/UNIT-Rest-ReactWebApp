package sk.upjs.ics.courses;

public enum Semester {
    WINTER,
    SUMMER;

    @Override
    public String toString() {
        String s = name().toLowerCase().replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
