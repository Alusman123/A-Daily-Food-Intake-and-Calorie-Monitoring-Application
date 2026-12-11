public final class CalorieLog implements Summarizable, Resettable {
    public static final int MAX_ENTRIES = 100;

    private Entry[] entries = new Entry[MAX_ENTRIES];
    private int count;
    private int dailyGoal;

    public CalorieLog() {
        this(2000);
    }

    public CalorieLog(int dailyGoal) {
        this.dailyGoal = dailyGoal;
    }

    public int getDailyGoal() {
        return dailyGoal;
    }

    public void setDailyGoal(int dailyGoal) {
        this.dailyGoal = dailyGoal;
    }

    public int getCount() {
        return count;
    }

    public Entry getEntry(int index) {
        return entries[index];
    }

    public boolean isEmpty() {
        return count == 0;
    }

    public boolean isFull() {
        return count >= MAX_ENTRIES;
    }

    public void addEntry(Entry entry) throws IllegalStateException {
        if (isFull()) {
            throw new IllegalStateException("The log is full.");
        }
        entries[count] = entry;
        count++;
    }

    public void addEntry(String name, int calories) throws IllegalStateException {
        addEntry(new FoodEntry(name, calories));
    }

    public void removeEntry(int index) {
        for (int i = index; i < count - 1; i++) {
            entries[i] = entries[i + 1];
        }
        count--;
        entries[count] = null;
    }

    public int getTotal() {
        int sum = 0;
        for (int i = 0; i < count; i++) {
            sum += entries[i].getCalories();
        }
        return sum;
    }

    public int getRemaining() {
        return dailyGoal - getTotal();
    }

    public boolean isOverGoal() {
        return getTotal() > dailyGoal;
    }

    public Integer getLargestCalories() {
        if (count == 0) {
            return null;
        }
        int largest = entries[0].getCalories();
        for (int i = 1; i < count; i++) {
            if (entries[i].getCalories() > largest) {
                largest = entries[i].getCalories();
            }
        }
        return largest;
    }

    public void clear() {
        for (int i = 0; i < count; i++) {
            entries[i] = null;
        }
        count = 0;
    }
}