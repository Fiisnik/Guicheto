# 002. Reserve in a single transaction

**Problem.** Reserving must hold the products and the place in the slot, or nothing at all, even with 100 customers at the same time.

**Options.** One local transaction across three modules, or a chain of events with compensations on failure (saga).

**Choice.** One local transaction. Stock is taken by an SQL update that only succeeds if enough is left. Locks are always taken in the same order.

**What we lose.** The three modules are tied together by this transaction. Moving one of them to a microservice would mean rewriting this part. For stock, PostgreSQL decides, not the Java object.
