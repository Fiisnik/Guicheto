# Backend architecture

Status: **approved on 25 December 2026**, before the code was written.

In one sentence: a single application, six modules, three layers per module. Reserving happens in one PostgreSQL transaction, and nothing external (Stripe, email) is called during a transaction.

## 1. Modules

| Module | Aggregates | Rules it protects |
|---|---|---|
| `shops` | `Shop`, `MerchantAccount` | Unique web address. An account belongs to a single shop. |
| `catalog` | `Product`, `Stock` | Positive price. **The available quantity is never negative.** |
| `slots` | `Slot` | **Used points never exceed the capacity.** No overlapping slots. |
| `orders` | `Order`, with its lines and its reservation | **Only the planned state changes.** Prices frozen when the order is placed. |
| `payments` | `Payment`, `Refund` | One payment per order. A refund is always for the full amount. |
| `notifications` | `Email` | One email per order and per type. |

Two packages without business rules: `shared` (`ShopId`, `Money`, `Points`, errors) and `platform` (security, HTTP errors, OpenAPI).

```mermaid
flowchart LR
  notifications --> orders
  orders --> catalog
  orders --> slots
  orders --> payments
  orders --> shops
  catalog --> shops
  slots --> shops
```

No arrow goes backwards. `payments` knows no other module: it announces a result through an interface that `orders` implements.

**Direct call or event?** One question only: *if the other one fails, must I fail too?* Yes (stock, place, money): call a public interface, in the same transaction. No (email, live screen): publish an event after the transaction.

## 2. Folder tree

```
Guicheto/
├─ .github/workflows/
├─ docs/
├─ compose.yaml   .env.example   README.md
├─ frontend/                              later
└─ backend/
   ├─ pom.xml   lombok.config
   └─ src/
      ├─ main/java/io/github/fiisnik/guicheto/
      │  ├─ GuichetoApplication.java
      │  ├─ shared/
      │  ├─ platform/         security/  web/  openapi/
      │  ├─ shops/            domain/  application/  infrastructure/
      │  ├─ catalog/          domain/  application/  infrastructure/
      │  ├─ slots/            domain/  application/  infrastructure/
      │  ├─ orders/           domain/  application/  infrastructure/
      │  ├─ payments/         domain/  application/  infrastructure/
      │  └─ notifications/    domain/  application/  infrastructure/
      ├─ main/resources/      application.yaml   db/migration/
      └─ test/java/io/github/fiisnik/guicheto/
         ├─ architecture/     layers, module boundaries
         ├─ scenarios/        100 customers, shop isolation, end to end
         └─ (same packages as the code)
```

One module in detail:

```
catalog/
├─ ProductReservation.java                public: what other modules may call
├─ package-info.java                      allowed dependencies
├─ domain/                                plain Java
│  ├─ Product.java   ProductId.java
│  ├─ Stock.java     Quantity.java
│  └─ InsufficientStock.java   ProductNotFound.java
├─ application/                           the use cases
│  ├─ ViewStorefront.java   ManageProducts.java   AdjustStock.java
│  ├─ ReserveProducts.java                implements ProductReservation
│  └─ port/   ProductRepository.java   StockRepository.java
└─ infrastructure/
   ├─ web/            StorefrontController, ProductController, requests and responses
   └─ persistence/    ProductEntity, StockEntity, mapper, port implementations
```

- What sits directly in `catalog/` is public. The three subfolders are private.
- `domain` knows neither Spring nor JPA. `application` only knows `@Service` and `@Transactional`.
- A use case is a class with an `execute` method. No duplicate interfaces: an interface only exists when it is there to replace something.

## 3. Database

PostgreSQL 18, one schema per module, eleven tables before step 7. Every table owned by a shop has a `shop_id`.

```mermaid
erDiagram
  shop ||--o{ merchant_account : employs
  shop ||--o{ product : sells
  shop ||--o{ slot : offers
  shop ||--o{ order_counter : numbers
  product ||--|| stock : has
  slot ||--o{ customer_order : hosts
  customer_order ||--|{ order_line : contains
  product ||--o{ order_line : "is ordered in"
  customer_order ||--o| payment : "paid by"
  payment ||--o{ refund : "given back by"
```

| Table | Main columns | Safeguards in the database |
|---|---|---|
| `shops.shop` | `slug`, `name`, `time_zone`, colours, `opening_hours` (jsonb) | unique `slug` |
| `shops.merchant_account` | `email`, `password_hash` | unique `email` |
| `catalog.product` | `name`, `price_cents`, `points`, `active` | price > 0 |
| `catalog.stock` | `product_id`, `available` | **`available >= 0`** |
| `slots.slot` | `starts_at`, `ends_at`, `capacity_points`, `used_points`, `open` | **`used_points` between 0 and the capacity**, unique start |
| `orders.customer_order` | `state`, `client_key`, `expires_at`, `slot_id`, `total_points`, `total_cents`, `pickup_day`, `number`, `tracking_token`, `pickup_token` | `client_key`, `pickup_token` and daily number unique per shop; total ≥ 50 cents |
| `orders.order_line` | product, **copied** name and price, `quantity` | quantity > 0 |
| `orders.order_counter` | `day`, `last_number` | one counter per shop and per day |
| `payments.payment` | `status`, `amount_cents`, Stripe identifiers, `paid_at` | one payment per order |
| `payments.refund` | `status`, `stripe_refund_id`, `failure_reason` | a single active refund per payment |

The eleventh, `payments.stripe_message`, keeps the identifiers of the messages already handled. Step 7 adds `notifications.outbox`, then `notifications.email` with Kafka.

- **Foreign keys include the shop**: `(shop_id, product_id)`. The database refuses an order of the pastry shop that points to a dish of the restaurant.
- **Identifiers**: UUID v7 created by the application. **Money**: cents. **Dates**: UTC, displayed in the shop's time zone.
- **JPA entities are separate from the domain**, linked by a hand-written mapper. An entity never leaves `infrastructure`.
- **Lombok**: `@Getter`, `@RequiredArgsConstructor`, protected constructor for JPA. `@Data`, `@Setter` and `@Builder` break the build, because they bypass the rules.

## 4. Reserving, all or nothing

```
PlaceOrder, one transaction
 1. read the products, prices and points, without a lock
 2. insert the order with its key            a double click stops here
 3. take each product from stock, sorted     refused if a single one is missing
 4. take the place in the slot               refused if full
 One refusal cancels everything.
```

```sql
UPDATE catalog.stock SET available = available - :quantity
 WHERE shop_id = :shop AND product_id = :product AND available >= :quantity;
```

- **Lock order, the same everywhere**: order, sorted stock, slot, counter, payment. Two different orders could make two customers block each other.
- **Double click**: the browser sends one key per basket. Same key and same basket: the existing order is returned. Same key and a different basket: refused.
- **A deliberate rule**: for stock and slots, PostgreSQL decides, not the Java object. An object in memory does not see the 99 other customers.

## 5. Expiring and paying

- **Before releasing** an order whose payment page is open, Stripe is asked to close it. If the customer has already paid, the order becomes paid. If Stripe does not answer, the order is released 5 minutes later.
- **Stock is given back only once**: by the transaction that moves the order from "Awaiting payment" to "Expired" or "Cancelled", or from "Paid" to "Refund pending".
- **Stripe is never called during a transaction**: save, call, then save the result after checking the state again.
- **A Stripe message is a signal**: the object is read again from Stripe before acting. A timeout is not a failure.
- **A regular check** catches up with lost messages.
- **The order number** is given at payment, per shop and per day. An abandoned basket leaves no gap.

## 6. Security

- **Merchant**: Spring Security, hashed password, 12-hour JWT. The shop comes from the token, never from the request.
- **Customer**: no account. One secret link to follow the order, another secret in the QR code.
- **Anything not explicitly opened is refused.**
- **Shop isolation**: the shop is a mandatory parameter of every data access, and another shop's data answers "not found". Repositories have no `findById` without a shop. Row-Level Security adds a protection in the database at step 7.
- **Two PostgreSQL roles** from the start: one for migrations, a more limited one for the application.

## 7. Use cases, in order

| Step | Use cases |
|---|---|
| 2 | `LogIn` |
| 3 | `ViewShop`, `ViewStorefront`, `ManageProducts`, `AdjustStock`, `ReserveProducts` |
| 4 | `ManageSlots`, `ViewAvailableSlots`, `ReservePlace`, `PlaceOrder`, `TrackOrder`, `CancelOrder`, `ExpireOrders` |
| 5 | `OpenOrderPayment`, `ReceiveStripeMessage`, `RecordPaymentResult`, `RequestRefund`, `SendRefunds`, `CheckDiscrepancies` |
| 6 | `ListOrders`, `PrepareOrder`, `HandOverOrder`, `RefundOrder`, `FollowLive` |
| 7a | `SendEmails`, `FailedEmails`, Row-Level Security |
| 7b | Kafka |

## 8. Tests and quality

- **JUnit** on the domain, **Mockito** on the use cases, **Testcontainers** for what the database decides.
- **ArchUnit** checks the layers. **Spring Modulith** checks the module boundaries, and is used for nothing else.
- **Spotless**: the same formatting everywhere. **PMD**: bad practices and overly complex methods. **SpotBugs**: real bugs found in the compiled code.
- **GitHub Actions** runs the same commands as locally: formatting, compilation, tests, PMD, SpotBugs.

## 9. What we accept to lose

| Choice | What we lose |
|---|---|
| One transaction across three modules | The modules are not fully independent. Turning them into microservices would mean rewriting this part. |
| Foreign keys between modules | A test has to create more rows. |
| A single Maven module | Boundaries are checked by a test, not by the compiler. |
| Hand-written mappers | More code to type, but nothing hidden. |
| Payment page hosted by Stripe | We do not control its design. No card ever goes through us. |
