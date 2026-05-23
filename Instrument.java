import java.time.LocalDateTime;

public abstract class Instrument implements Tradeable, Priceable {
    private final String symbol;
    private String name;
    private double currentPrice;
    private LocalDateTime lastUpdated;

    public Instrument(String symbol, String name, double currentPrice) {
        this.symbol = symbol;
        this.name = name;
        this.currentPrice = currentPrice;
        this.lastUpdated = LocalDateTime.now();
    }

    public abstract double riskScore();

    public abstract String assetClass();

    public void updatePrice(double newPrice) {
        if (newPrice < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.currentPrice = newPrice;
        this.lastUpdated = LocalDateTime.now();
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public double getCurrentPriceValue() {
        return currentPrice;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    @Override
    public boolean isAvailableForTrading() {
        return true;
    }

    public double getPriceChange(double previousPrice) {
        return currentPrice - previousPrice;
    }

    public double getPriceChangePercent(double previousPrice) {
        if (previousPrice == 0)
            return 0.0;
        return ((currentPrice - previousPrice) / previousPrice) * 100;
    }

    public abstract void accept(InstrumentVisitor visitor);

    @Override
    public String toString() {
        String cls = getClass().getSimpleName();
        return cls + "[symbol=" + symbol + ", price=" + currentPrice + ", risk=" + riskScore() + "]";
    }
}
