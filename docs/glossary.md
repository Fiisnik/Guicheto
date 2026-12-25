# Glossary

The same words everywhere: in discussions, screens, code and database. If a word changes here, it also changes in the code.

## Business words

| Word | In the code | Meaning |
|---|---|---|
| Shop | `Shop` | A business on the platform. In the database, its identifier is `shop_id`. |
| Customer | `Customer` | The person who orders, without an account. They follow their order with a secret link. |
| Merchant | `Merchant` | The person who manages a shop, with an account. |
| Product | `Product` | What is sold, with a price and a cost in points. |
| Available | `available` | What can still be sold, reservations already taken out. Never negative. |
| Basket | `Basket` | The customer's draft. It holds nothing. |
| Reservation | `Reservation` | Products and a place in a slot, held while the customer pays. |
| Expiry | `Expiry` | The end of an unpaid reservation. Everything becomes available again, only once. |
| Slot | `Slot` | A pickup period, for example from 12:00 to 12:15. |
| Point | `Point` | A measure of the effort needed to prepare a product. |
| Capacity | `Capacity` | The maximum number of points in a slot. |
| Order | `Order` | What the customer confirmed, with its state. |
| Late payment | `LatePayment` | A payment received after the order expired or was cancelled. It is refunded. |
| Refund | `Refund` | The whole payment given back, never a part of it. |
| Pickup | `Pickup` | Handing the order to the customer, after reading the QR code. |

Not to be confused: the **basket** is a wish, the **reservation** is a promise for a few minutes, the **paid order** is a commitment.

## Order states

| State | In the code | Can become |
|---|---|---|
| Awaiting payment | `AWAITING_PAYMENT` | Paid, Expired, Cancelled |
| Paid | `PAID` | In preparation, Refund pending |
| In preparation | `IN_PREPARATION` | Ready, Refund pending |
| Ready | `READY` | Picked up, Not picked up |
| Picked up | `PICKED_UP` | nothing, it is over |
| Not picked up | `NOT_PICKED_UP` | nothing, no automatic refund |
| Expired | `EXPIRED` | Refund pending, if a late payment arrives |
| Cancelled | `CANCELLED` | Refund pending, if a late payment arrives |
| Refund pending | `REFUND_PENDING` | Refunded, Refund failed |
| Refund failed | `REFUND_FAILED` | Refund pending, through a new attempt |
| Refunded | `REFUNDED` | Refund failed, only if Stripe reports it afterwards |

Any other change is refused.

- An order becomes "Not picked up" when the merchant decides so.
- When a refund starts, the stock and the place are given back if the order was "Paid". If preparation has started, they are not.

## Events

| Event | When | Who reacts |
|---|---|---|
| `OrderPaid` | The payment is confirmed | Merchant screen, confirmation email |
| `OrderReady` | The merchant has finished preparing | Customer tracking page, email |
| `OrderRefunded` | The refund is confirmed | Merchant screen, email |
