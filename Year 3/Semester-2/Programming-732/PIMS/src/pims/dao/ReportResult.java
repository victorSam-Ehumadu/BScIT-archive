package pims.dao;

import java.util.ArrayList;
import java.util.List;

/** A simple column/row holder so any report can be dropped straight into a JTable. */
public class ReportResult {

    private final String[] columns;
    private final List<Object[]> rows = new ArrayList<>();
    private String summary = "";

    public ReportResult(String... columns) {
        this.columns = columns;
    }

    public String[] getColumns() {
        return columns;
    }

    public List<Object[]> getRows() {
        return rows;
    }

    public void addRow(Object... values) {
        rows.add(values);
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public int size() {
        return rows.size();
    }
}
