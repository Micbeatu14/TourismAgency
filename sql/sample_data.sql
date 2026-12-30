-- Made-up data for trying the queries
INSERT INTO Customer (CustomerID, Name, Address, Email, PhoneNumber, DateOfBirth) VALUES (1, 'Ava Sample', '10 First Street, Toronto', 'ava@example.com', '555-0101', DATE '1995-04-12');
INSERT INTO Customer (CustomerID, Name, Address, Email, PhoneNumber, DateOfBirth) VALUES (2, 'Ben Sample', '20 Second Street, Montreal', 'ben@example.com', '555-0102', DATE '2002-09-30');
INSERT INTO Customer (CustomerID, Name, Address, Email, PhoneNumber, DateOfBirth) VALUES (3, 'Cara Sample', '30 Third Street, Vancouver', 'cara@example.com', '555-0103', DATE '2004-01-18');
INSERT INTO Customer (CustomerID, Name, Address, Email, PhoneNumber, DateOfBirth) VALUES (4, 'Dan Sample', '40 Fourth Street, Calgary', 'dan@example.com', '555-0104', DATE '1988-07-05');

INSERT INTO Flight (FlightID, FlightNumber, DepartureAirport, ArrivalAirport, DepartureTime, ArrivalTime, Price) VALUES (1, 'TA100', 'Toronto', 'Paris', TIMESTAMP '2026-06-01 18:00:00', TIMESTAMP '2026-06-02 07:30:00', 850);
INSERT INTO Flight (FlightID, FlightNumber, DepartureAirport, ArrivalAirport, DepartureTime, ArrivalTime, Price) VALUES (2, 'TA200', 'Montreal', 'Rome', TIMESTAMP '2026-06-10 20:00:00', TIMESTAMP '2026-06-11 10:00:00', 920);
INSERT INTO Flight (FlightID, FlightNumber, DepartureAirport, ArrivalAirport, DepartureTime, ArrivalTime, Price) VALUES (3, 'TA300', 'Vancouver', 'Tokyo', TIMESTAMP '2026-07-03 12:00:00', TIMESTAMP '2026-07-04 14:30:00', 1200);

INSERT INTO Hotel (HotelID, HotelName, Address, CheckInDate, CheckOutDate, PricePerNight) VALUES (1, 'Sample Hotel Paris', '1 Example Avenue, Paris', DATE '2026-06-02', DATE '2026-06-08', 210);
INSERT INTO Hotel (HotelID, HotelName, Address, CheckInDate, CheckOutDate, PricePerNight) VALUES (2, 'Sample Hotel Rome', '2 Example Road, Rome', DATE '2026-06-11', DATE '2026-06-16', 180);

INSERT INTO Activity (ActivityID, ActivityName, Description, Duration, Price, TourGuideName) VALUES (1, 'River Cruise', 'Evening boat tour', 2, 45, 'Guide One');
INSERT INTO Activity (ActivityID, ActivityName, Description, Duration, Price, TourGuideName) VALUES (2, 'Museum Tour', 'Guided museum visit', 3, 60, 'Guide Two');
INSERT INTO Activity (ActivityID, ActivityName, Description, Duration, Price, TourGuideName) VALUES (3, 'Food Walk', 'Tasting tour of the old town', 4, 75, 'Guide Three');

INSERT INTO Location (LocationID, PlaceName, City, Country, Availability, BasePrice) VALUES (1, 'City Centre', 'Paris', 'France', 'Available', 100);
INSERT INTO Location (LocationID, PlaceName, City, Country, Availability, BasePrice) VALUES (2, 'Old Town', 'Rome', 'Italy', 'Available', 90);

INSERT INTO BooksFlight (CustomerID, FlightID) VALUES (1, 1);
INSERT INTO BooksFlight (CustomerID, FlightID) VALUES (1, 2);
INSERT INTO BooksFlight (CustomerID, FlightID) VALUES (2, 1);

INSERT INTO BooksHotel (CustomerID, HotelID) VALUES (1, 1);
INSERT INTO BooksHotel (CustomerID, HotelID) VALUES (2, 1);

INSERT INTO BooksActivity (CustomerID, ActivityID) VALUES (1, 1);
INSERT INTO BooksActivity (CustomerID, ActivityID) VALUES (2, 3);

INSERT INTO HotelLocation (HotelID, LocationID) VALUES (1, 1);
INSERT INTO HotelLocation (HotelID, LocationID) VALUES (2, 2);

INSERT INTO ActivityLocation (ActivityID, LocationID) VALUES (1, 1);
INSERT INTO ActivityLocation (ActivityID, LocationID) VALUES (2, 1);
INSERT INTO ActivityLocation (ActivityID, LocationID) VALUES (3, 2);
