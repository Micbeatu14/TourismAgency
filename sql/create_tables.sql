-- CUSTOMER
CREATE TABLE Customer (
    CustomerID INTEGER,
    Name VARCHAR2(100) NOT NULL,
    Address VARCHAR2(200) NOT NULL,
    Email VARCHAR2(150) UNIQUE NOT NULL,
    PhoneNumber VARCHAR2(20),
    DateOfBirth DATE,
    CONSTRAINT pk_customer PRIMARY KEY (CustomerID)
);

-- FLIGHT
CREATE TABLE Flight (
    FlightID INTEGER,
    FlightNumber VARCHAR2(20) NOT NULL,
    DepartureAirport VARCHAR2(50) NOT NULL,
    ArrivalAirport VARCHAR2(50) NOT NULL,
    DepartureTime TIMESTAMP NOT NULL,
    ArrivalTime TIMESTAMP NOT NULL,
    Price NUMBER CHECK (Price >= 0),
    CONSTRAINT pk_flight PRIMARY KEY (FlightID)
);

-- HOTEL
CREATE TABLE Hotel (
    HotelID INTEGER,
    HotelName VARCHAR2(100) NOT NULL,
    Address VARCHAR2(200) NOT NULL,
    CheckInDate DATE NOT NULL,
    CheckOutDate DATE NOT NULL,
    PricePerNight NUMBER CHECK (PricePerNight >= 0),
    CONSTRAINT pk_hotel PRIMARY KEY (HotelID)
);

-- ACTIVITY
CREATE TABLE Activity (
    ActivityID INTEGER,
    ActivityName VARCHAR2(100) NOT NULL,
    Description VARCHAR2(500),
    Duration INTEGER CHECK (Duration >= 0),
    Price NUMBER CHECK (Price >= 0),
    TourGuideName VARCHAR2(100),
    CONSTRAINT pk_activity PRIMARY KEY (ActivityID)
);

-- LOCATION
CREATE TABLE Location (
    LocationID INTEGER,
    PlaceName VARCHAR2(100) NOT NULL,
    City VARCHAR2(100) NOT NULL,
    Country VARCHAR2(100) NOT NULL,
    Availability VARCHAR2(20) DEFAULT 'Available'
        CHECK (Availability IN ('Available','Unavailable')),
    BasePrice NUMBER CHECK (BasePrice >= 0),
    CONSTRAINT pk_location PRIMARY KEY (LocationID)
);

-- CUSTOMER BOOKS FLIGHT (M:N)
CREATE TABLE BooksFlight (
    CustomerID INTEGER NOT NULL,
    FlightID INTEGER NOT NULL,
    BookingDate DATE DEFAULT SYSDATE,
    CONSTRAINT pk_booksflight PRIMARY KEY (CustomerID, FlightID),
    CONSTRAINT fk_booksflight_customer FOREIGN KEY (CustomerID)
        REFERENCES Customer(CustomerID),
    CONSTRAINT fk_booksflight_flight FOREIGN KEY (FlightID)
        REFERENCES Flight(FlightID)
);

-- CUSTOMER BOOKS HOTEL (M:N)
CREATE TABLE BooksHotel (
    CustomerID INTEGER NOT NULL,
    HotelID INTEGER NOT NULL,
    BookingDate DATE DEFAULT SYSDATE,
    CONSTRAINT pk_bookshotel PRIMARY KEY (CustomerID, HotelID),
    CONSTRAINT fk_bookshotel_customer FOREIGN KEY (CustomerID)
        REFERENCES Customer(CustomerID),
    CONSTRAINT fk_bookshotel_hotel FOREIGN KEY (HotelID)
        REFERENCES Hotel(HotelID)
);

-- CUSTOMER BOOKS ACTIVITY (M:N)
CREATE TABLE BooksActivity (
    CustomerID INTEGER NOT NULL,
    ActivityID INTEGER NOT NULL,
    BookingDate DATE DEFAULT SYSDATE,
    CONSTRAINT pk_booksactivity PRIMARY KEY (CustomerID, ActivityID),
    CONSTRAINT fk_booksactivity_customer FOREIGN KEY (CustomerID)
        REFERENCES Customer(CustomerID),
    CONSTRAINT fk_booksactivity_activity FOREIGN KEY (ActivityID)
        REFERENCES Activity(ActivityID)
);

-- HOTEL LOCATED AT LOCATION (1:M)
CREATE TABLE HotelLocation (
    HotelID INTEGER PRIMARY KEY,
    LocationID INTEGER NOT NULL,
    CONSTRAINT fk_hotellocation_hotel FOREIGN KEY (HotelID)
        REFERENCES Hotel(HotelID),
    CONSTRAINT fk_hotellocation_location FOREIGN KEY (LocationID)
        REFERENCES Location(LocationID)
);

-- ACTIVITY LOCATED AT LOCATION (1:M)
CREATE TABLE ActivityLocation (
    ActivityID INTEGER PRIMARY KEY,
    LocationID INTEGER NOT NULL,
    CONSTRAINT fk_activitylocation_activity FOREIGN KEY (ActivityID)
        REFERENCES Activity(ActivityID),
    CONSTRAINT fk_activitylocation_location FOREIGN KEY (LocationID)
        REFERENCES Location(LocationID)
);
