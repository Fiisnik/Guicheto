# User stories

Each acceptance criterion will become a test. The stories of later steps will be added at the start of each step.

## Step 2: skeleton and security

### 1. Log in

As a merchant, I want to log in, so that I can manage my shop.

- A wrong password is refused, without saying which of the two fields is wrong.
- A management page requested without logging in is refused.
- The token contains the shop, decided by the server.

## Step 3: shops, catalog and stock

### 2. See a shop

As a customer, I want to see a shop's products, so that I can choose.

- The pastry shop only shows its own products, with its logo and colours.
- A sold-out product stays visible, but cannot be added to the basket.

### 3. Reserve

As a customer, I want my products to be held while I pay, so that I do not lose them.

- 10 available, I reserve 2: 8 are left.
- If a single product of the basket is missing, nothing is reserved and the missing product is named.
- A zero or negative quantity is refused.

### 4. The last products

As a merchant, I want to never sell more than my stock, so that I disappoint nobody.

- 100 customers each ask for 1 of the last 10 cakes at the same moment: 10 reservations, 90 refusals.
- The available quantity ends at 0, never below, checked on a real PostgreSQL.
- No reservation is saved twice.

### 5. Stay in my own shop

As a merchant, I want to see only my shop, so that my data stays private.

- The restaurant asks the API for a product of the pastry shop: the answer is "not found".
- It can neither change it nor delete it.

## Step 4: slots and orders

### 6. Release

As a merchant, I want unpaid reservations to be released, so that I can sell the products again.

- A reservation expires after 10 minutes. This delay can be configured.
- After it expires, the products become available again, only once.
