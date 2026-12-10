import java.util.Scanner;

public class CalorieTracker {
    private static Scanner in = new Scanner(System.in);
    private static CalorieLog log = new CalorieLog();

    public static void main(String[] args) {
        System.out.println("A Dailay food Intake and Calorie Monitoring application");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("", 0, 6);
            switch (choice) {
                case 1:
                    addFood();
                    break;
                case 2:
                    viewLog();
                    break;
                case 3:
                    deleteEntry();
                    break;
                case 4:
                    setGoal();
                    break;
                case 5:
                    viewLargest();
                    break;
                case 6:
                    clearLog();
                    break;
                case 0:
                    running = false;
                    break;
            }
        }
        System.out.println("Items created this session: " + Item.getTotalCreated());
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("Total: " + log.getTotal() + " / " + log.getDailyGoal() + " kcal");
        System.out.println("1) Add food");
        System.out.println("2) View log");
        System.out.println("3) Delete an entry");
        System.out.println("4) Set daily goal");
        System.out.println("5) View largest entry");
        System.out.println("6) Clear log");
        System.out.println("0) Exit");
        System.out.print("> ");
    }

    private static void addFood() {
        if (log.isFull()) {
            System.out.println("The log is full.");
            return;
        }
        String name = readText("Food name: ");
        if (name.length() == 0) {
            System.out.println("Name cannot be empty.");
            return;
        }
        int calories = readInt("Calories: ");
        log.addEntry(name, calories);
        System.out.println("Added " + name + ".");
        printStatus();
    }

    private static void viewLog() {
        if (log.isEmpty()) {
            System.out.println("Nothing logged yet.");
            return;
        }
        System.out.println("--- Log ---");
        for (int i = 0; i < log.getCount(); i++) {
            Entry e = log.getEntry(i);
            System.out.println((i + 1) + ". " + e.getLabel() + " - " + e.getCalories() + " kcal [" + e.getType() + "]");
        }
        printStatus();
    }

    private static void deleteEntry() {
        if (log.isEmpty()) {
            System.out.println("Nothing to delete.");
            return;
        }
        viewLog();
        int choice = readInt("Entry number to delete (0 to cancel): ", 0, log.getCount());
        if (choice == 0) {
            return;
        }
        String name = log.getEntry(choice - 1).getName();
        log.removeEntry(choice - 1);
        System.out.println("Deleted " + name + ".");
    }

    private static void setGoal() {
        log.setDailyGoal(readInt("New daily goal (kcal): ", 500, Loggable.MAX_CALORIES));
        System.out.println("Goal set to " + log.getDailyGoal() + " kcal.");
    }

    private static void viewLargest() {
        Integer largest = log.getLargestCalories();
        System.out.print("Largest entry: ");
        showKcal(largest);
        System.out.print("Total so far: ");
        showKcal(log.getTotal());
    }

    private static void clearLog() {
        int sure = readInt("Clear the whole log? (1 = yes, 0 = no): ", 0, 1);
        if (sure == 1) {
            log.clear();
            System.out.println("Log cleared.");
        }
    }

    private static void showKcal(int kcal) {
        System.out.println(kcal + " kcal");
    }

    private static void showKcal(Integer kcal) {
        if (kcal == null) {
            System.out.println("none yet");
        } else {
            System.out.println(kcal + " kcal (boxed)");
        }
    }

    private static void printStatus() {
        System.out.println("-------------------------------");
        System.out.println("Total: " + log.getTotal() + " kcal | Goal: " + log.getDailyGoal() + " kcal");
        if (log.isOverGoal()) {
            System.out.println("Over goal by " + (-log.getRemaining()) + " kcal");
        } else {
            System.out.println("Remaining: " + log.getRemaining() + " kcal");
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            return "";
        }
        return in.nextLine().trim();
    }

    private static int readInt(String prompt) {
        return readInt(prompt, 1, Loggable.MAX_CALORIES);
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (in.hasNextInt()) {
                int value = in.nextInt();
                in.nextLine();
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Enter a number between " + min + " and " + max + ".");
            } else {
                if (!in.hasNextLine()) {
                    return min;
                }
                in.nextLine();
                System.out.println("Please enter a valid whole number.");
            }
        }
    }
}

interface Loggable {
    int MAX_CALORIES = 10000;

    String getType();

    int getCalories();
}

interface Describable {
    String getLabel();
}

interface Trackable extends Loggable, Describable {
}

interface Summarizable {
    int getTotal();

    boolean isOverGoal();
}

interface Resettable {
    void clear();
}

abstract class Item {
    private static int totalCreated = 0;

    private String name;

    protected Item(String name) {
        this.name = name;
        totalCreated++;
    }

    public String getName() {
        return name;
    }

    public abstract String getType();

    public static int getTotalCreated() {
        return totalCreated;
    }
}

abstract class Entry extends Item implements Trackable {
    private int calories;

    protected Entry(int calories) {
        this("No name", calories);
    }

    protected Entry(String name, int calories) {
        super(name);
        this.calories = calories;
    }

    public final int getCalories() {
        return calories;
    }

    public String getLabel() {
        return getName();
    }
}

class FoodEntry extends Entry {

    public FoodEntry(int calories) {
        super(calories);
    }

    public FoodEntry(String name, int calories) {
        super(name, calories);
    }

    public String getType() {
        return "Food";
    }
}

final class CalorieLog implements Summarizable, Resettable {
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