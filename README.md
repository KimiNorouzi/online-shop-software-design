# Online Shop — Software Design Principles Project

A terminal-based online shop written in Java 17, built for the *Principles of Software
Design* course (Faculty of Mathematics and Computer Science, Amirkabir University of
Technology, instructor Dr. Hanieh Falah).

- **Phase 1** modelled the domain from 36 user stories and implemented it as a layered
  Maven project (model, service, CLI) with in-memory storage.
- **Phase 2** (this version) models the architecture with UML, refactors the code so that
  it follows the five SOLID principles, and organises the work with Git and GitHub.

Customers can sign up, log in, browse/search/filter the catalogue, manage a cart, check
out, pay through a simulated bank gateway, follow their orders and review the products they
bought. Managers can manage categories, products, stock and orders.

## Group members

| Name | Student ID | GitHub | Branch |
|------|------------|--------|--------|
| Kimia Norouzi | 40112052 | [@KimiNorouzi](https://github.com/KimiNorouzi) | `member-1` |
| Rozhan Vasef | 40113434 | [@rozhanvassef](https://github.com/rozhanvassef) | `member-2` |

## Repository layout

```
.
|-- README.md
|-- .gitignore
|-- docs/
|   |-- Phase2-Design-Document.pdf   design document (Persian): diagrams + SOLID changes
|   |-- report/                      LaTeX source of the design document (xelatex main.tex)
|   `-- diagrams/                    UML sources (.dot / .mmd) and rendered .svg / .png
|       |-- class/                   six class-diagram views, generated from the code
|       |-- tools/                   generator that builds the class diagrams by reflection
|       |-- object-diagram.*
|       |-- activity-diagram.*
|       |-- component-diagram.*
|       |-- deployment-diagram.*
|       `-- sequence-diagram.*       (bonus)
`-- online-shop/                     the Maven project
    |-- pom.xml
    `-- src/
        |-- main/java/org/example/
        |   |-- Main, ApplicationContext, CliAssembler, SampleDataLoader
        |   |-- cli/                 terminal UI: ShopCli, MainMenu, MenuOption, menus
        |   |-- model/               entities, value objects and business rules
        |   |   `-- common, user, catalog, cart, order, payment, review
        |   `-- service/             use cases: Auth, Registration, PasswordRecovery,
        |       |                    Profile, Catalog, Cart, Checkout, Payment, Order,
        |       |                    Review, Inventory, ProductAdmin, StockLedger
        |       |-- repository/      repository interfaces the services depend on
        |       |-- storage/         in-memory implementations of those interfaces
        |       |-- payment/         PaymentGateway + simulator
        |       |   `-- verification/  PaymentVerifier and its rules
        |       |-- security/        PasswordHasher, CodeGenerator + implementations
        |       |-- notification/    NotificationSender, SentNotifications, outbox
        |       |-- dto/             read models returned to the CLI
        |       `-- exception/       service-level exceptions
        `-- test/java/               JUnit 5 tests
```

Dependencies always point inwards: `cli` → `service` → `model`. Services depend only on
interfaces (`AccessGuard`, the repositories, `PaymentGateway`, `PasswordHasher`,
`CodeGenerator`, `NotificationSender`); `ApplicationContext` is the only class that chooses
the concrete implementations.

## How to run

Requirements: JDK 17 or newer and Apache Maven 3.9+.

```bash
cd online-shop

# run the tests
mvn test

# start the shop with sample data
mvn -q compile exec:java

# start with an empty shop
mvn -q compile exec:java -Dexec.args="--empty"

# or build a jar and run it
mvn -q package
java -jar target/online-shop-1.0-SNAPSHOT.jar
```

Sample accounts (loaded unless `--empty` is given):

| Role | Login | Password |
|------|-------|----------|
| Manager | `admin@shop.ir` | `Admin1234` |
| Customer | `kimia@example.com` | `Kimia1234` |
| Customer | `09121112233` | `Rozhan1234` |

The payment gateway is simulated: on the "bank page" you can confirm, cancel, or let the
bank decline the payment.

## SOLID refactoring (phase 2)

| Principle | What changed |
|-----------|--------------|
| **S** — Single Responsibility | `StockLedger` owns all stock changes and their log; `AccountService` split into `RegistrationService` and `PasswordRecoveryService`; payment checks moved out of `PaymentService`. |
| **O** — Open/Closed | Payment checks are `PaymentVerificationRule`s run by `PaymentVerifier`; main menus are built from `MenuOption`s; `ShopCli` looks up the menu of a role in a map. |
| **L** — Liskov Substitution | Repositories no longer inherit `deleteById`/`count` from a generic map class; each one owns an `InMemoryStore` and exposes only its interface, so every implementation can stand in for its abstraction. |
| **I** — Interface Segregation | `AuthService` implements `Authenticator` (CLI) and `AccessGuard` (services); the outbox implements `NotificationSender` and `SentNotifications`; narrow per-aggregate repository interfaces. |
| **D** — Dependency Inversion | Services depend on repository interfaces, `AccessGuard`, `CodeGenerator` and `NotificationSender` instead of concrete classes. |

Details, with before/after code and all diagrams, are in
[`docs/Phase2-Design-Document.pdf`](docs/Phase2-Design-Document.pdf).

## Git workflow

- `main` — stable, final versions only.
- `develop` — integration branch.
- `member-1`, `member-2` — personal branches, created from `develop`.
- `feature/*` — one branch per feature, created from the owner's personal branch and merged
  back into it through a pull request. Personal branches are merged into `develop` through
  pull requests reviewed by the other member; `develop` is merged into `main` at the end.

Commit messages follow `<type>: <short summary>` with the types `init`, `feat`, `fix`,
`style`, `refactor`, `docs` and `chore`.
