package dk.daycurve.model;

public class Competency {

    private final int id;
    private final String name;

    public Competency(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
