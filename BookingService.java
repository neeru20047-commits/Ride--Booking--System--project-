import java.util.*;

/**
 * Core domain models, Java Collections storage, and business operations
 * for the Ride Booking System.
 */
public class BookingService {

    public static class Rider {
        public final int id;
        public final String name;
        public final String phone;

        public Rider(int id, String name, String phone) {
            this.id = id;
            this.name = name;
            this.phone = phone;
        }

        @Override
        public String toString() {
            return "Rider ID: " + id +
                ", Name: " + name +
                ", Phone: " + phone;
        }
    }

    public static class Driver {
        public final int id;
        public final String name;
        public final String vehicleType;
        public boolean available = true;

        public Driver(int id, String name, String vehicleType) {
            this.id = id;
            this.name = name;
            this.vehicleType = vehicleType;
        }

        @Override
        public String toString() {
            return "Driver ID: " + id +
                ", Name: " + name +
                ", Vehicle: " + vehicleType +
                ", Available: " + available;
        }
    }

    public static class Ride {
        public final int id;
        public final int riderId;
        public final int driverId;
        public final double distance;
        public final double fare;
        public String status;

        public Ride(int id, int riderId, int driverId,
            double distance, double fare) {
            this.id = id;
            this.riderId = riderId;
            this.driverId = driverId;
            this.distance = distance;
            this.fare = fare;
            this.status = "Booked";
        }

        @Override
        public String toString() {
            return "Ride ID: " + id +
                ", Rider ID: " + riderId +
                ", Driver ID: " + driverId +
                ", Distance: " + distance +
                " km, Fare: Rs." + fare +
                ", Status: " + status;
        }
    }

    private final ArrayList<Rider> riderList = new ArrayList<>();
    private final ArrayList<Driver> driverList = new ArrayList<>();
    private final ArrayList<Ride> rideList = new ArrayList<>();

    private final HashMap<Integer, Rider> riders = new HashMap<>();
    private final HashMap<Integer, Driver> drivers = new HashMap<>();

    private final HashSet<Integer> rideIds = new HashSet<>();
    private final LinkedHashMap<Integer, Ride> rides = new LinkedHashMap<>();

    private static final Map<String, Double> VEHICLE_RATES = createVehicleRates();
    private static final Map<String, String> VEHICLE_NAMES = createVehicleNames();

    private static Map<String, Double> createVehicleRates() {
        Map<String, Double> rates = new HashMap<>();
        rates.put("bike", 10.0);
        rates.put("auto", 15.0);
        rates.put("car", 20.0);
        return Collections.unmodifiableMap(rates);
    }

    private static Map<String, String> createVehicleNames() {
        Map<String, String> names = new HashMap<>();
        names.put("bike", "Bike");
        names.put("auto", "Auto");
        names.put("car", "Car");
        return Collections.unmodifiableMap(names);
    }

    public static double getRateForVehicle(String vehicleType) {
        String normalized = normalizeVehicleType(vehicleType);
        return VEHICLE_RATES.get(normalized.toLowerCase(Locale.ROOT));
    }

    public static String normalizeVehicleType(String vehicleType) {
        if (vehicleType == null) {
            throw new IllegalArgumentException("Vehicle type is required.");
        }
        String key = vehicleType.trim().toLowerCase(Locale.ROOT);
        String canonical = VEHICLE_NAMES.get(key);
        if (canonical == null) {
            throw new IllegalArgumentException("Invalid vehicle type. Choose Bike, Auto, or Car.");
        }
        return canonical;
    }

    public Rider registerRider(int id, String name, String phone) {
        if (id <= 0) {
            throw new IllegalArgumentException("Rider ID must be a positive number.");
        }
        if (riders.containsKey(id)) {
            throw new IllegalArgumentException("Rider ID already exists.");
        }
        String cleanName = name == null ? "" : name.trim();
        String cleanPhone = phone == null ? "" : phone.trim();
        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Rider name is required.");
        }
        if (cleanPhone.isEmpty()) {
            throw new IllegalArgumentException("Phone number is required.");
        }

        Rider rider = new Rider(id, cleanName, cleanPhone);
        riders.put(id, rider);
        riderList.add(rider);
        return rider;
    }

    public Driver addDriver(int id, String name, String vehicleType) {
        if (id <= 0) {
            throw new IllegalArgumentException("Driver ID must be a positive number.");
        }
        if (drivers.containsKey(id)) {
            throw new IllegalArgumentException("Driver ID already exists.");
        }
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Driver name is required.");
        }
        String normalizedVehicle = normalizeVehicleType(vehicleType);

        Driver driver = new Driver(id, cleanName, normalizedVehicle);
        drivers.put(id, driver);
        driverList.add(driver);
        return driver;
    }

    public Ride bookRide(int rideId, int riderId, int driverId, double distance) {
        if (rideId <= 0) {
            throw new IllegalArgumentException("Ride ID must be a positive number.");
        }
        if (rideIds.contains(rideId)) {
            throw new IllegalArgumentException("Ride ID already exists.");
        }
        if (!riders.containsKey(riderId) || !drivers.containsKey(driverId)) {
            throw new IllegalArgumentException("Invalid Rider or Driver ID.");
        }
        Driver driver = drivers.get(driverId);
        if (!driver.available) {
            throw new IllegalStateException("Driver is not available.");
        }
        if (Double.isNaN(distance) || Double.isInfinite(distance) || distance <= 0) {
            throw new IllegalArgumentException("Distance must be greater than 0.");
        }

        double rate = getRateForVehicle(driver.vehicleType);
        double fare = Math.round(distance * rate * 100.0) / 100.0;

        Ride ride = new Ride(rideId, riderId, driverId, distance, fare);
        rideIds.add(rideId);
        rides.put(rideId, ride);
        rideList.add(ride);
        driver.available = false;

        return ride;
    }

    public Ride cancelRide(int rideId) {
        if (!rides.containsKey(rideId)) {
            throw new IllegalArgumentException("Ride not found.");
        }
        Ride ride = rides.get(rideId);
        if ("Cancelled".equals(ride.status)) {
            throw new IllegalStateException("Ride is already cancelled.");
        }

        ride.status = "Cancelled";
        Driver driver = drivers.get(ride.driverId);
        if (driver != null) {
            driver.available = true;
        }
        return ride;
    }

    public Rider getRider(int id) {
        return riders.get(id);
    }

    public Driver getDriver(int id) {
        return drivers.get(id);
    }

    public Ride getRide(int id) {
        return rides.get(id);
    }

    public List<Rider> getRiders() {
        return Collections.unmodifiableList(riderList);
    }

    public List<Driver> getDrivers() {
        return Collections.unmodifiableList(driverList);
    }

    public List<Ride> getRides() {
        return Collections.unmodifiableList(rideList);
    }

    public int getAvailableDriverCount() {
        int count = 0;
        for (Driver d : driverList) {
            if (d.available) {
                count++;
            }
        }
        return count;
    }

    public int getActiveRideCount() {
        int count = 0;
        for (Ride r : rideList) {
            if ("Booked".equals(r.status)) {
                count++;
            }
        }
        return count;
    }

    public double getTotalBookedRevenue() {
        double total = 0.0;
        for (Ride r : rideList) {
            if ("Booked".equals(r.status)) {
                total += r.fare;
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    /**
     * Populates a small sample dataset matching the README scenario if empty.
     *
     * @return number of records added
     */
    public int loadSampleData() {
        int added = 0;
        if (!riders.containsKey(101)) {
            registerRider(101, "Aarav Sharma", "9876543210");
            added++;
        }
        if (!riders.containsKey(102)) {
            registerRider(102, "Priya Nair", "9123456780");
            added++;
        }
        if (!drivers.containsKey(201)) {
            addDriver(201, "Vikram Rao", "Car");
            added++;
        }
        if (!drivers.containsKey(202)) {
            addDriver(202, "Kiran Patel", "Auto");
            added++;
        }
        if (!drivers.containsKey(203)) {
            addDriver(203, "Rohan Das", "Bike");
            added++;
        }
        if (!rideIds.contains(301) && riders.containsKey(101)
                && drivers.containsKey(201) && drivers.get(201).available) {
            bookRide(301, 101, 201, 10.0);
            added++;
        }
        return added;
    }
}
