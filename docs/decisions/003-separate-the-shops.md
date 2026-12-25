# 003. Shared tables, mandatory shop

**Problem.** Several shops share the application. None of them may see another shop's data.

**Options.** One database per shop, one schema per shop, or shared tables with a `shop_id`.

**Choice.** Shared tables. The shop is a mandatory parameter of every data access, and foreign keys include the shop. PostgreSQL Row-Level Security will come as an extra protection.

**What we lose.** Isolation depends on the code until Row-Level Security is in place. So tests try every address with another shop's account.
