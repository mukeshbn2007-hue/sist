# OOP in Java: Chennai Ride App

Java FSD OOPs exercise. A small ride-hailing app set in Chennai: riders book an auto, bike or cab, the nearest free
driver is matched, the fare depends on the vehicle and the time of day, and the ride moves through fixed steps.
Plain Java 8 with Maven and JUnit 5. No database, no framework.

## Run

```bash
mvn test                                  # 29 unit tests
mvn package
java -jar target/oops-exercise-1.0.0.jar # walk-through of the app
```

## Where each OOP idea is used

| Idea | Where |
|---|---|
| **Abstraction** | `Vehicle` and `Person` are abstract: they say what every vehicle or person must offer, not how |
| **Inheritance** | `Bike`, `Auto`, `MiniCab`, `SedanCab` extend `Vehicle`; `Rider` and `Driver` extend `Person`; `PeakHourFare` and `NightFare` extend `StandardFare` |
| **Polymorphism** | `RideService` prices a ride through the `FareStrategy` interface and does not care which strategy it gets; the same call returns different fares |
| **Encapsulation** | `Wallet` keeps its balance private and checks every change; `Ride` only changes status through methods that refuse wrong moves; `Rider.getRideHistory()` is read-only |
| **Interfaces** | `FareStrategy` (pricing), `Rateable` (implemented by `Driver`) |
| **Enums** | `ChennaiArea`, `VehicleType`, `RideStatus` |
| **Immutability** | `Location` is final with final fields, with `equals` and `hashCode` |
| **Custom exceptions** | `RideException` and `NoDriverAvailableException`, `InsufficientBalanceException`, `InvalidRideStateException` |
| **Collections and streams** | `RideService.findNearestDriver` filters the free drivers with the right vehicle and takes the nearest |

## The rules

- **Matching:** the nearest free driver with the requested vehicle type, by straight-line distance to the pickup.
- **Distance:** straight line between the two places (haversine) times 1.3 for roads, to 0.1 km.
- **Fare:** base fare + rate per km. Bike Rs 20 + 8/km, Auto Rs 30 + 15/km, Mini cab Rs 50 + 14/km, Sedan Rs 70 + 18/km.
- **Time of day:** peak 8:00-10:59 and 17:00-20:59 is x1.5; night 22:00-04:59 is x1.25.
- **Booking** needs the wallet to cover the fare. **Completing** charges the wallet, pays the driver 80%, and leaves the driver free at the drop point.
- **Cancelling** is allowed only before the ride starts and costs Rs 20 (less if the wallet is short).
- **Rating** 1 to 5 stars, only after a completed ride.

The area coordinates and the price list are my own choices for the exercise, not from a specification.
