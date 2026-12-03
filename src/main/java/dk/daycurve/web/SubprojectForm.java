package dk.daycurve.web;

import dk.daycurve.model.Subproject;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class SubprojectForm {

    private String name;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    public static SubprojectForm of(Subproject subproject) {
        SubprojectForm form = new SubprojectForm();
        form.name = subproject.getName();
        form.startDate = subproject.getStartDate();
        form.endDate = subproject.getEndDate();
        return form;
    }

    public Subproject toSubproject(int id, int projectId) {
        return new Subproject(id, projectId, name == null ? null : name.strip(), startDate, endDate);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
