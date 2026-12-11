public abstract class Item {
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