

import java.util.ArrayList;
import java.util.List;

public class TieredCalculator {
    public static class Tier {
        private final double upperBound; // Infinity 代表無上限
        private final double rate;

        public Tier(double upperBound, double rate) {
            this.upperBound = upperBound;
            this.rate = rate;
        }

        public double getUpperBound() {
            return upperBound;
        }

        public double getRate() {
            return rate;
        }
    }

    public static class CalculationResult {
        private final double totalUsage;
        private final double totalCost;
        private final List<String> breakdown;

        public CalculationResult(double totalUsage, double totalCost, List<String> breakdown) {
            this.totalUsage = totalUsage;
            this.totalCost = totalCost;
            this.breakdown = breakdown;
        }

        public double getTotalUsage() {
            return totalUsage;
        }

        public double getTotalCost() {
            return totalCost;
        }

        public List<String> getBreakdown() {
            return breakdown;
        }
    }

    private final List<Tier> tiers;

    public TieredCalculator(List<Tier> tiers) {
        this.tiers = tiers;
    }

    public static TieredCalculator defaultElectricityCalculator() {
        List<Tier> defaultTiers = new ArrayList<>();
        defaultTiers.add(new Tier(120.0, 1.63));
        defaultTiers.add(new Tier(330.0, 2.38));
        defaultTiers.add(new Tier(500.0, 3.52));
        defaultTiers.add(new Tier(700.0, 4.80));
        defaultTiers.add(new Tier(1000.0, 5.66));
        defaultTiers.add(new Tier(Double.POSITIVE_INFINITY, 6.41));
        return new TieredCalculator(defaultTiers);
    }

    public CalculationResult calculate(double usage) {
        if (usage < 0) {
            throw new IllegalArgumentException("用量不得小於 0");
        }

        double previousBound = 0.0;
        double totalCost = 0.0;
        List<String> breakdown = new ArrayList<>();

        for (int i = 0; i < tiers.size(); i++) {
            Tier tier = tiers.get(i);
            if (usage <= previousBound) {
                break;
            }

            double currentUpper = tier.getUpperBound();
            double tierUnits = Double.isInfinite(currentUpper)
                    ? (usage - previousBound)
                    : Math.max(0.0, Math.min(usage, currentUpper) - previousBound);

            if (tierUnits > 0) {
                double tierCost = tierUnits * tier.getRate();
                totalCost += tierCost;
                String rangeLabel = Double.isInfinite(currentUpper)
                        ? String.format("%.0f 度以上", previousBound)
                        : String.format("%.0f - %.0f 度", previousBound, currentUpper);
                breakdown.add(String.format("級距 %d（%s）：%.2f 度 × %.2f 元 = %.2f 元",
                        i + 1, rangeLabel, tierUnits, tier.getRate(), tierCost));
            }

            if (Double.isInfinite(currentUpper)) {
                break;
            }
            previousBound = currentUpper;
        }

        return new CalculationResult(usage, totalCost, breakdown);
    }
}