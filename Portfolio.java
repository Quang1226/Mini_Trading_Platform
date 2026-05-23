import java.util.*;
import java.util.stream.Collectors;

public class Portfolio implements Observable<String> {
    private final String portfolioId;
    private final String ownerName;
    private final List<Position> positions;
    private final List<Observer<String>> observers;

    public Portfolio(String portfolioId, String ownerName) {
        this.portfolioId = portfolioId;
        this.ownerName = ownerName;
        this.positions = new ArrayList<>();
        this.observers = new ArrayList<>();
    }

    public void addPosition(Instrument inst, int qty, double costBasis) {
        Position pos = getPositionOrNull(inst.getSymbol());
        if (pos == null) {
            pos = new Position(inst, qty, costBasis);
            positions.add(pos);
        } else {
            pos.addQuantity(qty, costBasis);
        }
        notifyObservers("ADDED: " + inst.getSymbol() + " x" + qty);
    }

    public void removePosition(String symbol) throws PositionNotFoundException {
        Position pos = getPosition(symbol);
        positions.remove(pos);
        notifyObservers("REMOVED: " + symbol);
    }

    public double totalMarketValue() {
        return positions.stream().mapToDouble(Position::marketValue).sum();
    }

    public double totalUnrealizedPnL() {
        return positions.stream().mapToDouble(Position::unrealizedPnL).sum();
    }

    private Position getPositionOrNull(String symbol) {
        return positions.stream().filter(p -> p.getInstrument().getSymbol().equals(symbol)).findFirst().orElse(null);
    }

    public Position getPosition(String symbol) throws PositionNotFoundException {
        Position pos = getPositionOrNull(symbol);
        if (pos == null) {
            throw new PositionNotFoundException("Position " + symbol + " not found");
        }
        return pos;
    }

    public List<Position> getPositionsSortedByValue() {
        return positions.stream().sorted((a, b) -> Double.compare(b.marketValue(), a.marketValue()))
                .collect(Collectors.toList());
    }

    public Map<String, Double> allocationByAssetClass() {
        return positions.stream()
                .collect(Collectors.groupingBy(p -> p.getInstrument().assetClass(),
                        Collectors.summingDouble(Position::marketValue)));
    }

    public void revalueAll(PricingStrategy strategy) {
        for (Position pos : positions) {
            Instrument inst = pos.getInstrument();
            double fairValue = strategy.calculateFairValue(inst);
            inst.updatePrice(fairValue);
        }
        notifyObservers("REVALUED: " + strategy.strategyName());
    }

    @Override
    public void addObserver(Observer<String> observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer<String> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String event) {
        for (Observer<String> o : observers) {
            o.onEvent(event);
        }
    }

    public String getPortfolioId() {
        return portfolioId;
    }

    public String getOwnerName() {
        return ownerName;
    }
}
