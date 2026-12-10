public final class TimeSlot {
    private final int dayOfWeek;
    private final int startPeriod;
    private final int endPeriod;

    public TimeSlot(int dayOfWeek, int startPeriod, int endPeriod) {
        if (dayOfWeek < 1 || dayOfWeek > 7) {
            throw new IllegalArgumentException("星期須介於 1 到 7");
        }
        if (startPeriod < 1 || startPeriod > 13 || endPeriod < 1 || endPeriod > 13) {
            throw new IllegalArgumentException("節次須介於 1 到 13");
        }
        if (startPeriod > endPeriod) {
            throw new IllegalArgumentException("起始節次不得大於結束節次");
        }

        this.dayOfWeek = dayOfWeek;
        this.startPeriod = startPeriod;
        this.endPeriod = endPeriod;
    }

    public int getDayOfWeek() {
        return dayOfWeek;
    }

    public int getStartPeriod() {
        return startPeriod;
    }

    public int getEndPeriod() {
        return endPeriod;
    }

    public boolean overlaps(TimeSlot other) {
        return (dayOfWeek == other.dayOfWeek && startPeriod <= other.endPeriod && other.startPeriod <= endPeriod);
    }
}
