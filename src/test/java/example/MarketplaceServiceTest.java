package example;

import java.math.BigDecimal;

public final class MarketplaceServiceTest {
    public static void main(String[] args) {
        MarketplaceService service = new MarketplaceService((trigger, amount) -> { });
        MarketplaceService.BalanceDecision atTrigger = service.keepServiceRunning(
                new BigDecimal("2.00"), new BigDecimal("2.00"), new BigDecimal("25.00"));
        if (!atTrigger.recharge() || atTrigger.amount().compareTo(new BigDecimal("25.00")) != 0) {
            throw new AssertionError("a balance at the trigger must request the configured recharge");
        }
        MarketplaceService.BalanceDecision aboveTrigger = service.keepServiceRunning(
                new BigDecimal("2.01"), new BigDecimal("2.00"), new BigDecimal("25.00"));
        if (aboveTrigger.recharge()) throw new AssertionError("a balance above the trigger must not recharge");
        System.out.println("MarketplaceServiceTest passed");
    }
}
