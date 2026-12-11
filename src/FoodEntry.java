public class FoodEntry extends Entry {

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