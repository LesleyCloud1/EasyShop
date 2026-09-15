# EasyShop: a plain-language code tour

## The big picture

Imagine a shop with a service desk and a stockroom. The client is the shopper. A controller is the service desk: it understands a request such as “show my cart.” A DAO is the stockroom worker: it knows how to retrieve the information from MySQL. A model is the form they pass between them.

An API is the agreed way one program talks to another. Here it uses HTTP, the same protocol browsers use. GET reads something; POST creates or adds something; PUT changes something; DELETE removes something. JSON is the text format used for request and response data.

## Start here

1. `src/main/java/org/yearup/EasyshopApplication.java`: Spring Boot starts the program and discovers its components.
2. `controllers/ProductsController.java`: follow `search()` and notice how the HTTP query values become Java arguments.
3. `data/ProductDao.java`: the interface describes what product storage must be able to do.
4. `data/mysql/MySqlProductDao.java`: the implementation builds SQL and maps rows to `Product` objects.
5. `models/Product.java`: holds the fields of one product.

All shortened paths above are beneath `src/main/java/org/yearup/`.

## Follow a product search

The client sends `GET /products?minPrice=10&color=Black`. Spring calls `ProductsController.search()`. The controller asks `ProductDao.search()` for results. The MySQL implementation adds the relevant filters and puts values into a prepared statement. The database returns rows; `mapRow()` builds Java objects; Spring serializes the resulting list into JSON.

The `?` markers in SQL are placeholders. Binding a value with `setString()` or `setBigDecimal()` keeps input separate from SQL instructions. An interface also means the controller does not have to know which database implementation is underneath it. This separation makes testing easier.

## Registration: creating an account

`AuthenticationController.register()` receives a `RegisterUserDto`. DTO means “data transfer object”: a small object representing incoming or outgoing data. Validation checks required fields. The controller checks that the two password entries match, checks for an existing username, and creates a standard `ROLE_USER` account.

The client may still send a role field for compatibility, but the server does not trust it. A person signing up cannot make themselves an administrator. `MySqlUserDao.create()` hashes the password using BCrypt before inserting it. A hash is a one-way representation used to verify a later password; it is not an encrypted password that the application decrypts.

The controller then creates a profile. These are currently separate database operations. If profile creation fails after account creation, a partial account can remain. A database transaction is the future improvement that would make both steps succeed or fail together.

## Login: proving identity

`POST /login` carries a username and password. `AuthenticationController.login()` asks Spring Security to authenticate them. `UserModelDetailsService` loads the user and saved hash. The configured BCrypt encoder checks the supplied password against that hash.

On success, `TokenProvider.createToken()` creates a JWT. Think of it as a signed entry pass containing the username, authorities, and expiration. The signature uses HS512 and a server-held key. The token is signed, not encrypted: its contents should not contain passwords or other secrets.

The response includes the token in its JSON body and its `Authorization` header. `User` marks the password with `@JsonIgnore`, so the hash is not serialized into the user response.

## Later requests: using the pass

The client sends `Authorization: Bearer <token>`. `JWTFilter` extracts the token, asks `TokenProvider` to validate its signature and expiration, and puts the authenticated identity into Spring's security context for that request.

`WebSecurityConfig` makes login, registration, and catalog reads public. Other routes require authentication. Method annotations add further checks: product writes require administrator authority. Authentication asks “who are you?” Authorization asks “may you do this?”

Cart and profile controllers use `Principal.getName()` to identify the signed-in user. They look up that user's ID rather than trusting an arbitrary user ID from a request. That is how the request is scoped to the current account.

## Credentials and token lifetime

- `DB_USERNAME` and `DB_PASSWORD` belong to the server's MySQL connection, not a shopper account.
- Shopper passwords are stored as BCrypt hashes in `users.hashed_password`.
- `JWT_SECRET` is the server's Base64 signing key. It comes from the environment and must remain private.
- Tokens default to one hour. The API is stateless: it does not maintain a server session for every browser.
- There is no refresh endpoint, logout denylist, or individual token revocation. A client deleting its token does not invalidate a stolen copy. Changing the signing key invalidates all tokens signed with the old key.
- Roles are copied into tokens. A database role change will not rewrite a token already issued.
- This repository does not contain the client implementation, so it does not establish whether a browser stores tokens in memory, local storage, or somewhere else.

CSRF protection is disabled for the explicit bearer-token design. That does not make tokens invulnerable. If authentication later moves to browser cookies, revisit CSRF protection. Use HTTPS for deployment.

## Java concepts you can point to

**Dependency injection:** Spring supplies a DAO through a constructor rather than the controller creating one itself. **Encapsulation:** models expose data through methods. **Interfaces:** `ProductDao` separates a promise from its implementation. **Exceptions:** error paths become HTTP status codes. **Try-with-resources:** JDBC connections close when a block ends. **BigDecimal:** product prices use decimal arithmetic.

## Tests to read

`AuthenticationControllerTest` proves a caller cannot register as admin and checks password mismatch/duplicate behavior. `AuthorizationTest` exercises public, anonymous, user, and admin HTTP access. `TokenProviderTest` checks identity, expiry, and wrong-key rejection. `MySqlProductDaoTest` runs a query against H2 in MySQL compatibility mode. H2 is useful for quick checks but does not prove every MySQL behavior.

## Practice explaining it

Try: “A request reaches a controller, which delegates storage to a DAO. Spring Security checks identity and permissions. MySQL stores the records, BCrypt protects saved passwords, and signed tokens identify later requests.”

Then answer: Why can't registration choose ADMIN? Why is hashing different from encryption? What happens when a token expires? Why is a DAO interface useful? Follow the functions above until you can answer without memorizing the wording.
