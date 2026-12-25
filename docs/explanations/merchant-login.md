# How a merchant logs in

## What it does

A merchant sends an email and a password. If both are right, the server answers with a token valid for 12 hours. The token contains the merchant's shop, so every later request knows which shop it belongs to.

## The path through the code

```mermaid
sequenceDiagram
  participant M as Merchant
  participant C as LogInController
  participant U as LogIn
  participant D as PostgreSQL
  M->>C: POST /api/merchant/login
  C->>U: email, password
  U->>D: find the account by email
  U->>U: compare the password with its hash
  U-->>C: signed token with the shop
  C-->>M: token and expiry date
  M->>C: next request, with the token
  Note over C: the filter checks the token,<br/>then the controller receives a ShopId
```

- `shops/domain`: `Email` and `Password` refuse invalid values. No Spring here.
- `shops/application`: `LogIn` decides. It only knows three interfaces: accounts, passwords, tokens.
- `shops/infrastructure`: the HTTP controller, JPA, bcrypt and the token.
- `platform/security`: which addresses are open, and how a token is checked.

## Why it is built this way

- **Same answer for a wrong password and an unknown email.** The server also does the same hashing work in both cases, so the response time does not reveal which accounts exist.
- **The shop comes from the token, never from the request.** A shop sent by the browser is ignored.
- **No database connection is held while hashing.** Hashing is slow on purpose. Holding a connection meanwhile would block the other shops.
- **72 bytes at most for a password.** bcrypt ignores everything after that, so a longer password could match with a wrong ending.
- **No default secret.** Without a secret of at least 32 bytes, the application does not start.

## Known limits

- The number of attempts is not limited yet. This must be done before going live.
- A token cannot be cancelled before it expires.
- No use case creates an account yet.
