package model;

public class HistoryFact {
    private final String title;
    private final String detail;

    public HistoryFact(String title, String detail) {
        this.title = title;
        this.detail = detail;
    }

    public String getTitle() {
        return title;
    }

    public String getDetail() {
        return detail;
    }
}
