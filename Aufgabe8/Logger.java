import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static final String Log_LOCATION = "logs/";
    private static final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    static {
        new File(Log_LOCATION).mkdirs();
    }

    public static  synchronized void log(String processId, String message) {
        String time = LocalDateTime.now().format(dateFormat);
        String file = Log_LOCATION + processId + ".log";

        try (PrintWriter out = new PrintWriter(new FileWriter(file, true))) {
            out.println("[" + time + "][" + Thread.currentThread().getName() + "] " + message);
        } catch (IOException e) {
            System.err.println("error at logging file: " + e.getMessage());
        }
    }

    public static synchronized void error(String processId, String message, Exception e) {
        String time = LocalDateTime.now().format(dateFormat);
        String file = Log_LOCATION + processId + ".log";

        try (PrintWriter out = new PrintWriter(new FileWriter(file, true))) {
            out.println("[" + time + "][" + Thread.currentThread().getName() + "] ERROR: " + message);
            if (e != null)
                e.printStackTrace(out);
        } catch (IOException ex) {
            System.err.println("error at logging file: " + ex.getMessage());
        }
    }

    public static  synchronized void clear() {
        File dir = new File(Log_LOCATION);
        File[] files = dir.listFiles();
        if (files != null)
            for (File file : files)
                file.delete();
    }
}
