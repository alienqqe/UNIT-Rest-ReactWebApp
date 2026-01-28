package sk.upjs.ics.events;

public enum EventType {
    LECTURE,
    PRACTICE,
    SEMINAR,
    TEST,
    EXAM,
    CONSULTATION;

    public String getChipStyleClass() {
        String s = null;
        switch (this) {
            case LECTURE -> s = "chip--green";
            case PRACTICE -> s = "chip--blue";
            case SEMINAR -> s = "chip--purple";
            case CONSULTATION -> s = "chip--teal";
            case TEST -> s = "chip--yellow";
            case EXAM -> s = "chip--red";
        }
        return s;
    }
}
