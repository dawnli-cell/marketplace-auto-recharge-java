package example;

import java.math.BigDecimal;

public final class MarketplaceMain {
    public static void main(String[] args) {
        InfraiClient infrai = InfraiClient.fromEnvironment();
        MarketplaceService service = new MarketplaceService(infrai);
        MarketplaceService.BalanceDecision decision = service.keepServiceRunning(
                new BigDecimal("1.20"), new BigDecimal("2.00"), new BigDecimal("25.00"));
        MarketplaceService.OrderHandoff handoff = service.handoff(
                new MarketplaceService.SellerAsset("seller-17", "order-42", new BigDecimal("18.00")),
                new MarketplaceService.BuyerUpdate("buyer-8", "order-42", "PAID"));
        System.out.println("recharge=" + decision.recharge() + " amount=" + decision.amount());
        System.out.println("handoff=" + handoff.state() + " order=" + handoff.orderId());
    }
}
