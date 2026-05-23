import java.util.*;
import java.util.stream.Collectors;

public class RiskAnalyzer<T extends Instrument> {
    private final List<T> instruments = new ArrayList<>();

    public void add(T instrument) {
        instruments.add(instrument);
    }

    public double averageRisk() {
        if (instruments.isEmpty())
            return 0.0;
        return instruments.stream().mapToDouble(T::riskScore).average().orElse(0.0);
    }

    public T highestRisk() {
        if (instruments.isEmpty())
            return null;
        return instruments.stream().max((a, b) -> Double.compare(a.riskScore(), b.riskScore())).orElse(null);
    }

    public T lowestRisk() {
        if (instruments.isEmpty())
            return null;
        return instruments.stream().min((a, b) -> Double.compare(a.riskScore(), b.riskScore())).orElse(null);
    }

    public List<T> getAboveRiskThreshold(double threshold) {
        return instruments.stream().filter(i -> i.riskScore() > threshold).collect(Collectors.toList());
    }
}
