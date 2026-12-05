#!/bin/bash
# Regenerates the six class-diagram views in docs/diagrams/class from the compiled code,
# so the diagrams always match the classes, fields and methods that really exist.
# Requirements: JDK 17+, Maven, Graphviz (dot, unflatten).
set -e
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
(cd "$ROOT/online-shop" && mvn -q compile)
B="$ROOT/online-shop/target/classes"; O="$ROOT/docs/diagrams/class"; mkdir -p "$O"
TOOL=$(mktemp -d); javac -d "$TOOL" "$HERE/ClassDiagramGen.java"
S=org.example.service; M=org.example.model
g() { # name title full compact [rankdir]
  java -Dnoedge=${7:-} -Didrefs=${6:-false} -Dsrc="$ROOT/online-shop/src/main/java" -Drankdir=${5:-BT} -cp "$TOOL:$B" ClassDiagramGen $B "$2" "$O/$1.raw.dot" "$3" "$4"
  unflatten -l 4 -f -c 4 "$O/$1.raw.dot" > "$O/$1.dot"; rm "$O/$1.raw.dot"
  dot -Tsvg "$O/$1.dot" -o "$O/$1.svg"; dot -Tpng -Gdpi=110 "$O/$1.dot" -o "$O/$1.png"
}
g class-1-access-accounts "Class Diagram 1 - Authentication, accounts and profiles" \
  "$S.AccessGuard,$S.Authenticator,$S.AuthService,$S.RegistrationService,$S.PasswordRecoveryService,$S.ProfileService,$S.security.*,$S.notification.*" \
  "$S.repository.UserRepository,$S.repository.SessionRepository,$S.repository.ResetCodeRepository,$S.repository.IdGenerator,$S.repository.Repository" LR
g class-2-shopping "Class Diagram 2 - Catalogue, cart, checkout, orders and reviews" \
  "$S.CatalogService,$S.CartService,$S.CheckoutService,$S.OrderService,$S.ReviewService,$S.dto.*" \
  "$S.AccessGuard,$S.repository.ProductRepository,$S.repository.CategoryRepository,$S.repository.CartRepository,$S.repository.OrderDraftRepository,$S.repository.OrderRepository,$S.repository.PaymentRepository,$S.repository.ReviewRepository,$S.repository.UserRepository,$S.repository.IdGenerator" LR
g class-3-payment-inventory "Class Diagram 3 - Payment, verification rules and stock" \
  "$S.PaymentService,$S.StockLedger,$S.InventoryService,$S.ProductAdminService,$S.payment.*,$S.payment.verification.*" \
  "$S.AccessGuard,$S.repository.ProductRepository,$S.repository.CategoryRepository,$S.repository.OrderRepository,$S.repository.PaymentRepository,$S.repository.StockChangeLog,$S.repository.IdGenerator" LR
g class-4-repositories "Class Diagram 4 - Repository interfaces and in-memory storage" \
  "$S.repository.*,$S.storage.*" "" LR
g class-5-domain "Class Diagram 5 - Domain model" \
  "$M.user.*,$M.catalog.*,$M.cart.*,$M.order.*,$M.payment.*,$M.review.*,$M.common.*" "" BT true
g class-6-cli "Class Diagram 6 - Terminal interface and application assembly" \
  "org.example.cli.*,org.example.Main,org.example.ApplicationContext,org.example.CliAssembler,org.example.SampleDataLoader" \
  "$S.Authenticator,$S.CatalogService,$S.CartService,$S.ReviewService,$S.ProfileService,$S.CheckoutService,$S.PaymentService,$S.OrderService,$S.RegistrationService,$S.PasswordRecoveryService,$S.notification.SentNotifications,$S.ProductAdminService,$S.InventoryService" LR false org.example.cli.CliSession
echo "Class diagrams written to $O"
