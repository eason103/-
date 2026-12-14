

public class ExpenseRecord {
    private final String name;
    private final String category;
    private final double amount;

    public ExpenseRecord(String name, String category, double amount) {
        this.name = name;
        this.category = category;
        this.amount = amount;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public String toCsvLine() {
        return escapeCsv(name) + "," + escapeCsv(category) + "," + amount;
    }

    public static ExpenseRecord fromCsvLine(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 3) {
            return null;
        }
        try {
            String name = parts[0].trim();
            String category = parts[1].trim();
            double amount = Double.parseDouble(parts[2].trim());
            if (name.isEmpty() || amount < 0) {
                return null;
            }
            return new ExpenseRecord(name, category.isEmpty() ? "未分類" : category, amount);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String escapeCsv(String value) {
        return value.replace(",", " ");
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %.2f 元", category, name, amount);
    }
}