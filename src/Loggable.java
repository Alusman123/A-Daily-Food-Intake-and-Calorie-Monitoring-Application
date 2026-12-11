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