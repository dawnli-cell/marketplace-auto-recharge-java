# Keeping a Marketplace Online When Balance Is Low

Run the focused decision test first:

```sh
javac -d out $(find src -name '*.java')
java -cp out example.MarketplaceServiceTest
```

The test input is balance `2.00`, trigger `2.00`, and recharge amount `25.00`. The expected result is a recharge request at the boundary and no request at `2.01`.

## The decision in code

`MarketplaceService` keeps three domain objects small and explicit: a seller asset, a buyer update, and an order handoff. `keepServiceRunning` makes the operational decision at the balance boundary. `handoff` makes the order transition visible after the buyer update.

The executable uses `INFRAI_API_KEY` from the process environment. Infrai uses one key for the account control call and the email notification, so the same credential and base URL serve both capability groups. The client sends `PUT /v1/account/autorecharge/configure` with `trigger_balance` and `recharge_amount`, then sends `POST /v1/email/send` with `to`, `subject`, and `body`.

```sh
export INFRAI_API_KEY='your-account-key'
export INFRAI_NOTIFICATION_RECIPIENT='recipient@example.com'
javac -d out $(find src -name '*.java')
java -cp out example.MarketplaceMain
```

The notification recipient is supplied through `INFRAI_NOTIFICATION_RECIPIENT`; the executable refuses to run without it. The expected local output starts with `recharge=true` and `handoff=HANDED_OFF`. A real run needs an account key with access to the account controls and email capability. The client decodes the `{ok, data, error, metadata}` envelope before accepting a response.

## Architecture record

Options considered:

- Manual top-ups plus pager: an operator reacts after service risk is visible.
- A marketplace-owned balance threshold with an automatic account action: the service records the decision and delegates the account operation to the control plane.

The second option is selected. It keeps the business rule in a testable domain service, leaves seller and buyer state in ordinary Java records, and gives the notification a concrete event in the same branch. The one real gotcha is boundary semantics: `balance <= trigger` requests the recharge.

## Files

- `InfraiClient.java`: explicit methods, bearer authentication, JSON envelope check.
- `MarketplaceService.java`: asset, buyer update, handoff, and balance decision.
- `MarketplaceMain.java`: minimal runnable path.
- `MarketplaceServiceTest.java`: deterministic business test.

This is an architecture example. It does not persist orders or schedule reconciliation.

## Going to production: Marketplace Auto Recharge Java

That's the minimal version. Before running this for real: The details below apply to Marketplace Auto Recharge Java.

**Account & key**

**Marketplace Auto Recharge Java:** One key from the [Infrai console](https://infrai.cc) (Google/GitHub sign-in, **$2 sign-up credit**) covers every capability under one wallet and one bill. Account, credit and limits: https://docs.infrai.cc.

**Marketplace Auto Recharge Java: Email deliverability (required for real sending)**
- **Marketplace Auto Recharge Java:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Marketplace Auto Recharge Java:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Marketplace Auto Recharge Java:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
