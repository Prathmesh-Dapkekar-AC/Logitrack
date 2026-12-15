# LogiTrack – Smart Logistics Platform

A shipper posts a load. Transport owners send quotations. The shipper compares them and accepts one, and a booking is created. The transport owner assigns a vehicle and driver, then updates the tracking checkpoints. Finally the delivery is confirmed and an invoice is generated.

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4.2.0, Spring MVC |
| View | Thymeleaf + plain CSS (`static/css/style.css`) |
| Database | MySQL 8, Spring Data JPA / Hibernate |
| Security | Spring Security, BCrypt, JWT (jjwt 0.12) |
| Build / test | Maven, Postman |

Request flow (same as in class):
`Browser → Thymeleaf form → @Controller → Service → Repository → Hibernate → MySQL`

---

## 1. How to run

1. **Database.** Make sure MySQL 8 is running (user `root` / password `root`; change these in `application.properties` if yours differ).
   Run the script, which creates `logitrack_db` with demo data:
   ```
   mysql -u root -p < docs/logitrack_db.sql
   ```
   Or open it in MySQL Workbench and execute it.
2. **Import.** In STS choose *File → Import → Existing Maven Project* and select the `LogiTrack` folder.
   Wait for Maven to download the dependencies.
3. **Start.** Run `LogiTrackApplication` as a *Spring Boot App*, then open http://localhost:8080.

Demo accounts:

| Role | Email | Password |
|---|---|---|
| Admin | admin@logitrack.com | admin123 |
| Shipper | shipper@punecomponents.com | user123 |
| Shipper | sneha@deccanfoods.com | user123 |
| Transport owner | ops@swiftcargo.com | trans123 |
| Transport owner | booking@deccanroadways.com | trans123 |
| Transport owner | desk@bharatfreight.com | trans123 |

---

## 2. Roles and features

| Role | What they can do |
|---|---|
| **Admin** (`ROLE_ADMIN`) | Dashboard; full CRUD on **Users** and **Shipments** (search, add, edit, soft delete); view all invoices |
| **Shipper** (`ROLE_USER`) | Sign up / login; create, search and cancel own shipments (no editing once submitted); **compare quotations and accept one**; follow tracking; see own invoices and mark them paid |
| **Transport owner** (`ROLE_TRANSPORTER`) | Browse and search open requests; **send a quotation**; see own quotations; dispatch the booking (vehicle + driver); mark checkpoints reached; confirm delivery |

**Business rules** (checked in the service layer):
- An email can be registered only once.
- A transport owner can send only one quotation per shipment (also enforced by a DB unique key).
- Quotations are accepted only while the shipment is `OPEN`.
- Accepting one quotation rejects all the others and creates exactly one booking. This happens in one `@Transactional` method.
- Vehicle capacity must be at least the shipment weight.
- Checkpoints must be marked in order.
- Delivery can be confirmed only after the last checkpoint is reached, and the delivered quantity cannot exceed the shipped quantity.
- The invoice is generated automatically on delivery (shipment charges + 18% GST).
- A shipper cannot edit a shipment once it is submitted (only the admin can). It can be cancelled only while it is `OPEN`. Delete is a soft delete: users get `status = false`, shipments become `CANCELLED`.

**Status flow:**
`OPEN → BOOKED → DISPATCHED → IN_TRANSIT → DELIVERED`, with `CANCELLED` used as the soft delete.

**Tracking** has no maps. Each checkpoint is a node joined to the next one by a line:
`Picked up (Pune) ── In transit ── Arrived (Hyderabad) ── Delivered` (the same four fixed steps for every booking).

---

## 3. Database (6 tables)

```
users 1───* shipments 1───* quotations
  │              │1             │1
  │              │              │
  └──────* bookings 1──────────┘        (booking: 1 shipment, 1 accepted quotation, 1 transporter)
               │1 1
               │  └───* tracking_checkpoints
               └───1 invoices
```

One-to-many links: `users → shipments`, `shipments → quotations`, `bookings → tracking_checkpoints`.

---

## 4. Security (Spring Security + JWT, simple version)

- Passwords are stored as **BCrypt** hashes (`BCryptPasswordEncoder`).
- At login, `AuthenticationManager` checks the email, password and `status`. `JwtUtils` then creates a signed **JWT** (HS256). The token holds the user id, name, email and role, and expires after 120 minutes.
- Browser pages keep the token in an **HttpOnly cookie** (`LT_TOKEN`). Postman sends it as `Authorization: Bearer <token>`.
- `JwtAuthenticationFilter` runs on **every request**. It verifies the token and puts the user into the `SecurityContext`. No HttpSession is used to remember the login (stateless).
- URL rules in `SecurityConfig`:
  - `/admin/**` → ADMIN
  - `/user/**` → USER
  - `/transporter/**` → TRANSPORTER
  - A user who opens an admin page is redirected to the 403 page. The API returns a 401/403 JSON response instead.
- Logout deletes the cookie.

---

## 5. REST API (Shipment) – tested in Postman

Import `docs/LogiTrack.postman_collection.json` and run **Sign in** first; it saves the token automatically.

| Method | URL | Result |
|---|---|---|
| POST | `/api/auth/signin` | 200 + JWT, or 401 |
| GET | `/api/shipments?keyword=&status=` | 200 list (admin: all, shipper: own, transporter: open) |
| GET | `/api/shipments/{id}` | 200, 403 or 404 |
| POST | `/api/shipments` | 201 Created, or 400 with field errors |
| PUT | `/api/shipments/{id}` | 200, or 409 if not OPEN |
| DELETE | `/api/shipments/{id}` | 200 (soft delete → CANCELLED) |

The API returns DTOs (`ShipmentResponse`, `ApiResponse`), never the entities, wrapped in `ResponseEntity`.

---

## 6. Team split (5 members)

Each member owns separate files, so the work can be divided and merged with few conflicts.
Shared files (entities, enums, `pom.xml`) should be changed only after the whole team agrees.

| # | Module | Files owned (package `com.logitrack`) | Templates |
|---|---|---|---|
| 1 | **Security, auth & users** (integration lead) | `security/*`, `controller/AuthController`, `controller/AdminUserController`, `controller/HomeController`, `controller/api/AuthRestController`, `service/AuthService(+Impl)`, `service/UserService(+Impl)`, `repository/UserRepository`, `dto/LoginForm, SignUpForm, UserForm, AuthRequest, AuthResponse`, `exception/*`, `application.properties`, `pom.xml` | `auth/*`, `admin/users/*`, `access-denied`, `error` |
| 2 | **Shipments + REST API** | `entities/Shipment`, `repository/ShipmentRepository`, `service/ShipmentService(+Impl)`, `controller/ShipmentController`, `controller/AdminShipmentController`, `controller/api/ShipmentRestController`, `dto/ShipmentForm, ShipmentResponse, ApiResponse`, Postman collection | `shipment/form`, `user/shipments`, `admin/shipments/*` |
| 3 | **Quotation, booking & invoice** | `entities/Quotation, Booking, Invoice`, `repository/QuotationRepository, BookingRepository, InvoiceRepository`, `service/QuotationService(+Impl)` (accept → booking), `service/InvoiceService(+Impl)`, `controller/QuotationController`, `controller/InvoiceController`, `dto/QuotationForm` | `transporter/requests`, `transporter/quote-form`, `transporter/quotations`, `invoice/*`, quotation section of `shipment/details` |
| 4 | **Dispatch, tracking & delivery** | `entities/TrackingCheckpoint`, `repository/TrackingCheckpointRepository`, `service/TrackingService(+Impl)`, `controller/BookingController`, `controller/ShipmentViewHelper`, `dto/DispatchForm, DeliveryForm` | `transporter/bookings`, `transporter/booking-details`, `fragments/tracking`, booking/tracking sections of `shipment/details` |
| 5 | **UI, dashboards & data** | `static/css/style.css`, `static/images/logo-mark.svg`, `controller/DashboardController`, `controller/GlobalModelAttributes`, `service/DashboardService(+Impl)`, `entities/BaseEntity`, `enums/*`, `docs/logitrack_db.sql` | `fragments/layout`, `index`, `admin/dashboard`, `user/dashboard`, `transporter/dashboard` |

---

## 7. Demo script (about 5 minutes)

1. **Shipper** logs in (`shipper@punecomponents.com`) and opens shipment **#1 Pune → Hyderabad, 8,000 kg**.
   The three quotations are listed lowest price first (₹22,000 / ₹25,000 / ₹27,000), with LOWEST and FASTEST tags.
2. The shipper **accepts ₹22,000 (Deccan Roadways)**. The other two quotations become REJECTED, the shipment becomes BOOKED, and booking `LT-BK-00003` is created.
3. **Transport owner** logs in (`booking@deccanroadways.com`), opens *Bookings → Manage*, and dispatches with vehicle `TS 09 AB 1111`, Truck (10 T), capacity 10000 and a driver.
   - Try a capacity of 5000 first to show the business rule message.
4. Mark the checkpoints one by one: **Picked up → In transit → Arrived**. The node tracker turns green step by step.
5. **Confirm delivery** with a receiver name and quantity 120. The shipment becomes DELIVERED and invoice `LT-INV-00002` is generated.
6. The shipper opens the invoice, clicks **Mark as paid**, then **Print**.
7. **Admin** logs in: dashboard counts, Users CRUD and Shipments CRUD. Show that a shipper opening `/admin/users` gets the 403 page.
8. **Postman**: sign in → list, create (201), validation error (400), not found (404), no token (401).

Also show:
- A transporter sending a second quotation on the same shipment (blocked).
- Signing up with an existing email (error shown on the form).
