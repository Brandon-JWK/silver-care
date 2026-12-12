# Silver Care

A portfolio revamp of a two-person Java Applications Development school project. The [original group snapshot](original/source/README.md) is preserved at `c1e9b0c`. The exact graded revision remains unverified.

A JSP-based web application for managing elderly care services, built for the ST0510 Java Applications Development module.

Silver Care allows clients to browse services, make bookings, confirm appointments, and leave feedback, while administrators manage services, categories, clients, and reviews.
The system follows proper MVC structure (Model–View–Controller), uses a MySQL database, and is deployed using Apache Tomcat.

---

## Open in Eclipse

1. Use **Eclipse IDE for Enterprise Java and Web Developers** with a Java 21 JDK.
2. In **File → Import → General → Existing Projects into Workspace**, select this directory. Import the project in place. If Eclipse already has a project called `JAD-assignment-1`, use a separate Eclipse workspace for this checkout.
3. In **Preferences → Server → Runtime Environments**, configure Apache Tomcat 10.1 with the JDK. The checked-in Eclipse runtime name is `apache-tomcat-10.1.36`. If the installed runtime has a different name, reselect it in **Project Properties → Targeted Runtimes**. The project uses Java 21 and Dynamic Web Module 6.0.
4. Add the project to the Tomcat server from the **Servers** view. The Eclipse context path is `/JAD-assignment-1`.

The GitHub source archive excludes bundled dependency JARs. Use the authorised local Eclipse checkout with the Java libraries available to reproduce the verified build.

## Features

### Client Features
- Browse services by categories
- View service details with pricing and images
- Add service(s) to cart (Pending Booking)
- Remove individual booking items
- Confirm booking (Pending → Confirmed)
- Leave feedback for past services
- Edit profile / delete account
- Login and registration

### Admin Features
- Login authentication
- Manage service categories (CRUD)
- Manage services (CRUD)
- Manage clients
- View bookings
- View customer feedback
- Dashboard with quick statistics
- Responsive collapsible sidebar

---

## System Architecture (MVC)

### **Model Layer (Java Beans)**
- `Client`
- `Admin`
- `Service`
- `ServiceCategory`
- `Feedback`
- `Booking` *(Pending / Confirmed)*
- `BookingDetails`

### **Controller Layer (Servlets)**
- `AuthController`
- `CartController`
- `BookingController`
- `FeedbackController`
- CRUD controllers for services & categories

### **DAO Layer**
- `ClientDao`
- `AdminDao`
- `ServiceDao`
- `CategoryDao`
- `FeedbackDao`
- `CartDao` *(booking + booking_details logic)*

### **View Layer**
- JSP pages located under:
  - `/public`
  - `/client`
  - `/admin`
  - `/booking`
  - `/includes` (navbar, footer, header)

---

## Database Schema

### **Tables**
- `admin(admin_id, username, password)`
- `client(client_id, full_name, email, password, phone, address)`
- `service_category(category_id, category_name, description)`
- `service(service_id, category_id, name, description, price, image_path)`
- `booking(booking_id, client_id, status, created_at)`
- `booking_details(detail_id, booking_id, service_id)`
- `feedback(feedback_id, client_id, service_id, rating, comments, created_at)`

### **Booking Workflow**
- Client adds service → `booking_details` item is created
- If no pending booking exists → system auto-creates `booking(Pending)`
- On checkout → status updates to `Confirmed`, feedback becomes available

---

## Frontend / UI
Two complete themes:

### Admin UI
- Gradient navbar
- Animated collapsible sidebar
- Clean metrics dashboard
- Shadowed cards and tables

### Client UI
- Fully separate CSS (`client.css`)
- Smooth animations
- Styled forms, cards, and tables

---

## Technologies Used
- Java 17
- JSP + JSTL
- Servlets
- MySQL 8
- JDBC
- Apache Tomcat 10.1
- HTML5 / Bootstrap
- CSS3 (custom themes)

---

## Private portfolio follow-up

The checkout revamp builds on the two-person Silver Care group project at c1e9b0c. The graded submission revision remains unverified. The follow-up covers the client cart, checkout and confirmation.

- The cart uses the same line pricing as checkout. Checkout displays the subtotal, discount, GST and total and asks for a date and time together. Both may be left blank if the visit will be arranged later. When entered, the visit must be in the future in Singapore time.
- Pay Later locks the selected booking and saves the booking status, amounts and service status in one MySQL transaction. A repeat submission returns the existing confirmation. Validation and a failed save preserve the user's entered details.
- The three screens share button styles and responsive layouts. Keyboard focus remains visible, and motion respects the system preference.

The [fictional checkout fixture](docs/fixtures/checkout.sql) supports the local P03 rehearsal. With Java 21, Tomcat 10.1.48, MySQL 8.0.41 and Edge, it compiles the Java source, stages the JSPs, and rehearses login, cart and Pay Later against fictional data. The original SQL setup is unavailable, so fixture coverage is limited to the tested journey. Live card payment is outside the rehearsal.

## Eclipse rebuild

Shared controls have visible keyboard focus and reduced-motion support. The mobile administration menu opens by keyboard and returns focus on Escape. Service counts render in an accessible table without an external chart script.

The isolated Tomcat 10.1.36 rehearsal passed 25 HTTP and database checks plus the Edge booking and administration workflows using fictional records.

[Desktop checkout](docs/evidence/checkout-1440.png) · [Mobile confirmation](docs/evidence/confirmation-390.png) · [Mobile admin dashboard](docs/evidence/admin-dashboard-390.png) · [Keyboard focus in the mobile menu](docs/evidence/admin-menu-390.png)

## Screenshots

| Version | Views |
|---|---|
| Current app | [Desktop checkout](docs/evidence/checkout-1440.png) · [Mobile confirmation](docs/evidence/confirmation-390.png) · [Validation](docs/evidence/checkout-error-390.png) |
| School project | [Desktop checkout](original/review/evidence/checkout-1440.png) · [Mobile checkout](original/review/evidence/checkout-390.png) |

The checkout rehearsal used fictional data and verified 25 HTTP and database checks, plus a browser check. A fictional S$100 visit came to S$109 after GST. Full group history, bundled JARs, coursework artwork and machine-specific rehearsal scripts remain in the private local workspace.
