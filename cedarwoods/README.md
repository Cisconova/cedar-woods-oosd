# Cedar Woods Accommodation System

UFCFB6-30-2 Object-Oriented Systems Development, group portfolio (2026-27).

A JavaFX desktop app for the owners and cleaning staff at Cedar Woods to view
accommodation by area, check guests in and out, update cleaning status, and see
daily breakfast and cleaning figures for each area.

## Requirements
- JDK 21 or later
- Maven 3.9+ (IntelliJ IDEA and NetBeans both have Maven built in)

Maven downloads JavaFX 21 and JUnit 5 the first time you build. You don't need
to install them yourself.

## Run it
```
mvn javafx:run
```
Or in IntelliJ: open the folder as a Maven project and run `uk.ac.uwe.cedarwoods.ui.Launcher`.

## Run the tests
```
mvn test
```
`CedarWoodsSiteTest` has 21 tests (TC01 to TC21), and their numbers match the
test case table in the portfolio.

## Structure
```
src/main/java/uk/ac/uwe/cedarwoods/
  model/   business logic (no JavaFX imports)
    Accommodation (abstract) <- Cabin, GeodesicDome, Yurt, Airstream
    Area, Guest, Booking, CleaningStatus, AccommodationType
    AccommodationService (interface) <- CedarWoodsSite (facade)
    SiteObserver (observer), AccommodationFactory, SiteFactory
    BookingException <- AccommodationUnavailableException,
                        CapacityExceededException, InvalidStatusChangeException
  ui/      JavaFX: CedarWoodsApp, MainView, Launcher
src/main/resources/.../ui/cedarwoods.css
src/test/java/.../model/CedarWoodsSiteTest.java
```

## Business rules
- Accommodation is **Available** only when it is unoccupied and **Clean**.
- Check-in is refused, with an error message, if the unit is occupied, Dirty or in
  Maintenance, or if the number of guests is more than its capacity.
- Check-out sets the unit to **Dirty** automatically.
- A unit in Maintenance must go to Dirty before it can be set to Clean.
- Status can't be changed while a guest is staying in the unit.
- Breakfasts per area = the number of guests in occupied units that asked for breakfast.
- The number needing cleaning per area = the number of Dirty units.
- Data is not saved between runs (the brief doesn't require it).
