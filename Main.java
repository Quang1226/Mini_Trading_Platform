import java.time.LocalDateTime;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== AP_Assign1 Mini Trading Platform Demo ===\n");

        // Prob1-3: Instruments
        Stock aapl = new Stock("AAPL", "Apple Inc.", 150.0, 3e12, "Technology");
        System.out.println(aapl); // Stock[AAPL, price=150.0, risk=3.0]
        System.out.println("Risk: " + aapl.riskScore());
        System.out.println("Class: " + aapl.assetClass());

        Bond us10y = new Bond("US10Y", "US Treasury 10Y", 1000.0, 5.0, 10);
        System.out.println(us10y.riskScore()); // 2.0
        System.out.println("Coupon (1 unit): " + us10y.annualCouponPayment(1)); // 50.0

        Option aaplCall = new Option("AAPL_CALL", "AAPL Call", 5.0, 160.0, true, 30);
        System.out.println("In the money at $170: " + aaplCall.isInTheMoney(170.0)); // true

        Future goldFut = new Future("GOLD_FUT", "Gold Future", 2000.0, 100.0, 90);
        System.out.println("Risk: " + goldFut.riskScore()); // 8.5
        System.out.println();

        // Prob4-5: Pricing & Tradeable
        SimplePricingStrategy simple = new SimplePricingStrategy();
        RiskAdjustedPricingStrategy risk = new RiskAdjustedPricingStrategy();
        System.out.println("AAPL Simple FV: " + simple.calculateFairValue(aapl)); // 157.5
        System.out.println("AAPL Risk FV: " + risk.calculateFairValue(aapl)); // ~154.5
        System.out.println("AAPL Trading: " + aapl.getTradingInfo());
        System.out.println(
                "AAPL change from $140: $" + aapl.getPriceChange(140) + " (" + aapl.getPriceChangePercent(140) + "%)");
        System.out.println();

        // Prob6: Portfolio & Observer
        Portfolio port = new Portfolio("PORT001", "Investor Duy");
        port.addPosition(aapl, 100, 145.0);
        port.addPosition(us10y, 10, 990.0);
        System.out.println("Total MV: $" + port.totalMarketValue());
        System.out.println("Total P&L: $" + port.totalUnrealizedPnL());
        System.out.println("Positions by value: " + port.getPositionsSortedByValue());
        System.out.println("Allocation: " + port.allocationByAssetClass());
        port.revalueAll(risk);
        System.out.println();

        // Prob7: RiskAnalyzer
        RiskAnalyzer<Instrument> analyzer = new RiskAnalyzer<>();
        analyzer.add(aapl);
        analyzer.add(us10y);
        analyzer.add(aaplCall);
        System.out.println("Average risk: " + analyzer.averageRisk());
        System.out.println("Highest risk: " + analyzer.highestRisk().getSymbol());
        System.out.println("Above 5: " + analyzer.getAboveRiskThreshold(5.0).size() + " items");
        System.out.println();

        // Prob8: Visitor Tax Report
        TaxReportVisitor taxVisitor = new TaxReportVisitor();
        port.getPositionsSortedByValue().forEach(p -> p.getInstrument().accept(taxVisitor));
        System.out.println("Tax Report:\\n" + taxVisitor.getReport());
        System.out.println("Total tax liability: $" + taxVisitor.getTotalTaxLiability());

        System.out.println("\\nDemo complete! All features work theo spec.");
    }
}
