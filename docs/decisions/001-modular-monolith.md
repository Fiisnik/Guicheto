# 001. One application, split into modules

**Problem.** The project has several domains (catalog, slots, orders, payments) and one person to build it.

**Options.** Microservices, a layered monolith, or a monolith split into modules.

**Choice.** A modular monolith. Each module has its own three layers and only shows the others what sits at its root. Tests check these boundaries.

**What we lose.** A module cannot be deployed or scaled alone. The boundary is checked by a test, not by the network or the compiler.
