public abstract class Entry extends Item implements Trackable {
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