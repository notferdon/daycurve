package dk.daycurve.calculator;

public enum ForecastStatus {

    NO_WORK_PLANNED("No work planned"),
    WITHIN_CAPACITY("Within capacity"),
    OVERLOADED("Overloaded");

    private final String label;

    ForecastStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
