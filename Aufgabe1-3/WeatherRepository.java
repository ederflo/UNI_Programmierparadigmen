import java.io.*;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.*;

// --- [OBJEKTORIENTIERT] ---

public class WeatherRepository {

    // Name of the CSV file that stores the weather data
    private static final String CSV_FILE = "tempTabelle.csv";

    // Character used to separate the values in the CSV file
    private static final String DELIM = ";";

    /**
     * PRECONDITIONS:
     *  - CSV_FILE exists and is readable.
     *  - Each line (after header) has at least 6 values:
     *      p[1]=date (yyyy-MM-dd), p[2]=min, p[3]=max, p[4]=rain, p[5]=sun.
     *  - Numeric values are valid doubles.
     *
     * POSTCONDITIONS:
     *  - Returns a non-null Map<MonthDay, WeatherData>.
     *  - Each valid line produces one entry (last occurrence wins).
     *  - Throws RuntimeException if the file cannot be read.
     */
    public Map<MonthDay, WeatherData> loadYear() {

        Map<MonthDay, WeatherData> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(CSV_FILE))) {
            String header = br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(DELIM);
                MonthDay day = MonthDay.from(LocalDate.parse(p[1].trim()));
                double min = Double.parseDouble(p[2].trim());
                double max = Double.parseDouble(p[3].trim());
                double rain = Double.parseDouble(p[4].trim());
                double sun  = Double.parseDouble(p[5].trim());
                map.put(day, new WeatherData(day, min, max, rain, sun));
            }
        } catch (IOException e) {
            System.out.println(new File(".").getAbsolutePath());
            throw new RuntimeException("Fehler beim Lesen: " + CSV_FILE, e);
        }
        return map;
    }
}
