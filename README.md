# Tourism Agency Booking System

A Java desktop app for a travel agency, backed by an Oracle database. Staff can manage customers and run reports on flights, hotels and activities.

**Built:** Fall 2025, as a group project for a university database course.

**Team:** Michael Salama, Philo Maqar and Vraj Patel

![Bookings per customer](docs/bookings-per-customer.webp)

## What it does

- **Customers:** add, search, edit and delete customers
- **Reports:** nine SQL queries, such as bookings per customer, flights nobody has booked, and the most expensive activity in each city
- **Relational algebra:** projection, selection, cross product, union and set difference, each run as SQL
- **Tables:** create, fill and drop all ten tables from the menu

| Reports menu | Customers and their flights |
|---|---|
| ![Reports menu](docs/query-menu.webp) | ![Customers and their flights](docs/customer-flights.webp) |

| Relational algebra menu | Edit a customer |
|---|---|
| ![Relational algebra menu](docs/relational-algebra.webp) | ![Edit a customer](docs/edit-customer.png) |

## Database design

Five main tables hold the data, and five more link them together.

| Table | Functional dependencies |
|---|---|
| Customer | CustomerID → Name, Address, Email, PhoneNumber, DateOfBirth |
| Flight | FlightID → FlightNumber; FlightNumber → DepartureAirport, ArrivalAirport, DepartureTime, ArrivalTime, Price |
| Hotel | HotelID → HotelName, Address, CheckInDate, CheckOutDate, PricePerNight |
| Activity | ActivityID → ActivityName, Description, Duration, Price, TourGuideName |
| Location | LocationID → PlaceName, City, Country, Availability, BasePrice |
| BooksFlight | CustomerID, FlightID → BookingDate |
| BooksHotel | CustomerID, HotelID → BookingDate |
| BooksActivity | CustomerID, ActivityID → BookingDate |
| HotelLocation | HotelID → LocationID |
| ActivityLocation | ActivityID → LocationID |

Flight has a transitive dependency: its details depend on FlightNumber, which depends on FlightID.

## Run it

You need Java 17 or newer, an Oracle database, and the [Oracle JDBC driver](https://www.oracle.com/database/technologies/appdev/jdbc-downloads.html) (`ojdbc11.jar`) in this folder.

```
javac -encoding UTF-8 -d out src/TourismDB_Final_GUI.java
java -cp "out;ojdbc11.jar" TourismDB_Final_GUI
```

On Mac or Linux, use `:` instead of `;`. Log in, then choose **Create Tables** and **Populate Tables**. The sample data is made up.

## Updates

The first commit is the 2025 version, with login details removed. These changes were made in December 2026:

- The Create, Populate and Drop buttons now run the scripts in `sql/`. Before, they only showed a message.
- Exit now closes the app. Before, it ran Drop Tables.
- The login form asks for the database address and username, and hides the password.
- Adding a customer checks the date of birth.

The updated version was tested with SQLite and a stand-in connection, but not yet with a live Oracle database. The screenshots are from the 2025 version.
