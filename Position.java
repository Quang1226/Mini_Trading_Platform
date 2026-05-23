public class Position {
    private final Instrument instrument;
    private int quantity;
    private double averageCostBasis;

    public Position(Instrument instrument, int quantity, double averageCostBasis) {
        this.instrument = instrument;
        this.quantity = quantity;
        this.averageCostBasis = averageCostBasis;
    }

    public double marketValue() {
        return quantity * instrument.getCurrentPriceValue();
    }

    public double unrealizedPnL() {
        return marketValue() - (quantity * averageCostBasis);
    }

    public void addQuantity(int qty, double costBasis) {
        if (qty <= 0)
            throw new IllegalArgumentException("Quantity must be positive");
        if (quantity == 0) {
            quantity = qty;
            averageCostBasis = costBasis;
        } else {
            double totalCost = (quantity * averageCostBasis) + (qty * costBasis);
            double totalQty = quantity + qty;
            averageCostBasis = totalCost / totalQty;
            quantity = (int) totalQty;
        }
    }

    public Instrument getInstrument() {
        return instrument;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getAverageCostBasis() {
        return averageCostBasis;
    }

    @Override
    public String toString() {
        return getInstrument().getSymbol() + " x" + quantity + " @$" + averageCostBasis + " (MV: $" + marketValue()
                + ", P&L: $" + unrealizedPnL() + ")";
    }
}
