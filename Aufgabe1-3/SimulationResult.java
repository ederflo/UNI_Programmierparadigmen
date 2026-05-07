import java.util.List;

// simple DTO
public final class SimulationResult {
    public final String detailsString;
    public final List<ReportingDay> dayReportings;

    public SimulationResult(String detailsString, List<ReportingDay> dayReportings) {
        this.detailsString = detailsString;
        this.dayReportings = dayReportings;
    }
}
