package example;

import java.math.BigDecimal;

public final class MarketplaceService {
    @FunctionalInterface
    public interface RechargeNotifier {
        void notify(BigDecimal trigger, BigDecimal amount);
    }
    public record SellerAsset(String sellerId, String assetId, BigDecimal price) {}
    public record BuyerUpdate(String buyerId, String orderId, String status) {}
    public record OrderHandoff(String orderId, String sellerId, String buyerId, String state) {}
    public record BalanceDecision(boolean recharge, BigDecimal amount) {}

    private final RechargeNotifier notifier;

    public MarketplaceService(InfraiClient infrai) {
        this(infrai, notificationRecipient());
    }

    public MarketplaceService(InfraiClient infrai, String recipient) {
        this((trigger, amount) -> {
            infrai.configureAutorecharge(trigger, amount);
            infrai.sendEmail(recipient, "Marketplace balance recharge requested",
                    "Balance reached the configured trigger.");
        });
    }

    private static String notificationRecipient() {
        String recipient = System.getenv("INFRAI_NOTIFICATION_RECIPIENT");
        if (recipient == null || recipient.isBlank()) {
            throw new IllegalArgumentException("INFRAI_NOTIFICATION_RECIPIENT is required");
        }
        return recipient;
    }

    public MarketplaceService(RechargeNotifier notifier) {
        this.notifier = notifier;
    }

    public BalanceDecision keepServiceRunning(BigDecimal balance, BigDecimal trigger, BigDecimal rechargeAmount) {
        boolean recharge = balance.compareTo(trigger) <= 0;
        if (recharge) {
            notifier.notify(trigger, rechargeAmount);
        }
        return new BalanceDecision(recharge, recharge ? rechargeAmount : BigDecimal.ZERO);
    }

    public OrderHandoff handoff(SellerAsset asset, BuyerUpdate update) {
        if (!asset.assetId().equals(update.orderId())) {
            throw new IllegalArgumentException("asset and order must match");
        }
        return new OrderHandoff(update.orderId(), asset.sellerId(), update.buyerId(), "HANDED_OFF");
    }
}
