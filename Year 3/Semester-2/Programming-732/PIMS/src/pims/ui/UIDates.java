package pims.ui;

import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/** Small helpers so date spinners can be used with java.time.LocalDate. */
public final class UIDates {

    private UIDates() {
    }

    public static JSpinner dateSpinner(LocalDate initial) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel());
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        setDate(spinner, initial == null ? LocalDate.now() : initial);
        UITheme.styleField(spinner);
        return spinner;
    }

    public static void setDate(JSpinner spinner, LocalDate date) {
        LocalDate safe = date == null ? LocalDate.now() : date;
        Date value = Date.from(safe.atStartOfDay(ZoneId.systemDefault()).toInstant());
        spinner.setValue(value);
    }

    public static LocalDate getDate(JSpinner spinner) {
        Object value = spinner.getValue();
        if (value instanceof Date) {
            Instant instant = Instant.ofEpochMilli(((Date) value).getTime());
            return instant.atZone(ZoneId.systemDefault()).toLocalDate();
        }
        return LocalDate.now();
    }
}
