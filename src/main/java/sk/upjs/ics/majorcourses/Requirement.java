package sk.upjs.ics.majorcourses;

public enum Requirement {
    COMPULSORY,
    COMPULSORY_ELECTIVE,
    ELECTIVE;

    @Override
    public String toString() {
        String s = name().toLowerCase().replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
