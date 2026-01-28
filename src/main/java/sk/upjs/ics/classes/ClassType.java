package sk.upjs.ics.classes;

public enum ClassType {
    LECTURE,
    PRACTICE,
    SEMINAR;

    @Override
    public String toString() {
        String s = name().toLowerCase().replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public String getChipStyleClass() {
        String s = null;
        switch (this) {
            case LECTURE -> s = "chip--green";
            case PRACTICE -> s = "chip--blue";
            case SEMINAR -> s = "chip--purple";
        }
        return s;
    }
}
