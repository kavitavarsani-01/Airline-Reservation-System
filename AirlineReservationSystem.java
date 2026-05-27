import java.util.ArrayList;
import java.util.Scanner;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class AirlineReservationSystem {
    private static final String USER_DATA_FILE = "users.dat";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ReservationSystem reservationSystem = new ReservationSystem();
        UserManager userManager = new UserManager();

        // Load existing users from file
        userManager.loadUsers();

        // Adding Indian flights with timing and airport names
        reservationSystem.addFlight(new Flight("AI201", "Delhi", "Indira Gandhi International Airport (DEL)",
                "          10:00 AM      ", 50));
        reservationSystem.addFlight(new Flight("6E202", "Mumbai",
                "Chhatrapati Shivaji Maharaj International Airport (BOM)", "     12:30 PM      ", 40));
        reservationSystem.addFlight(new Flight("SG203", "Bangalore", "Kempegowda International Airport (BLR)",
                "          03:00 PM      ", 30));
        reservationSystem.addFlight(new Flight("UK204", "Hyderabad", "Rajiv Gandhi International Airport (HYD)",
                "          05:45 PM      ", 35));
        reservationSystem.addFlight(
                new Flight("G8205", "Chennai", "Chennai International Airport (MAA)", "          08:15 PM      ", 25));
        reservationSystem.addFlight(new Flight("9W206", "Kolkata",
                "Netaji Subhas Chandra Bose International Airport (CCU)", "      09:30 PM      ", 20));

        while (true) {
            System.out.println("\nWELCOME TO AIRLINE RESERVATION SYSTEM");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter a username: ");
                    String regUsername = scanner.nextLine();
                    System.out.print("Enter a password (8-16 characters): ");
                    String regPassword = scanner.nextLine();

                    if (regPassword.length() < 8 || regPassword.length() > 16) {
                        System.out.println("Password must be between 8 and 16 characters.");
                        break;
                    }

                    if (userManager.registerUser(regUsername, regPassword)) {
                        userManager.saveUsers();
                    }
                    break;
                case 2:
                    System.out.print("Enter your username: ");
                    String loginUsername = scanner.nextLine();
                    System.out.print("Enter your password: ");
                    String loginPassword = scanner.nextLine();
                    if (userManager.loginUser(loginUsername, loginPassword)) {
                        System.out.println("Login successful!");
                        reservationMenu(scanner, reservationSystem);
                    } else {
                        System.out.println("Invalid username or password.");
                    }
                    break;
                case 3:
                    System.out.println("Exiting the system.");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void reservationMenu(Scanner scanner, ReservationSystem reservationSystem) {
        while (true) {
            System.out.println("\n1. Display Available Flights");
            System.out.println("2. Book Flight");
            System.out.println("3. Logout");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    reservationSystem.displayFlights();
                    break;
                case 2:
                    System.out.print("Enter Flight Sr. No.: ");
                    int srNo = scanner.nextInt();
                    scanner.nextLine();

                    // Get number of passengers
                    int numPassengers = 0;
                    while (numPassengers <= 0) {
                        System.out.print("Enter number of passengers (max 10): ");
                        numPassengers = scanner.nextInt();
                        scanner.nextLine();
                        if (numPassengers <= 0 || numPassengers > 10) {
                            System.out.println("Number of passengers must be between 1 and 10.");
                        }
                    }

                    // Travel date input with validation
                    LocalDate travelDate = null;
                    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                    while (travelDate == null) {
                        System.out.print("Enter Travel Date (dd-mm-yyyy): ");
                        String dateInput = scanner.nextLine();
                        try {
                            travelDate = LocalDate.parse(dateInput, dateFormatter);
                            if (travelDate.isBefore(LocalDate.now())) {
                                System.out.println("Travel date cannot be in the past.");
                                travelDate = null;
                            }
                        } catch (DateTimeParseException e) {
                            System.out.println("Invalid date format. Please use dd-mm-yyyy format.");
                        }
                    }

                    ArrayList<Passenger> passengers = new ArrayList<>();
                    for (int i = 1; i <= numPassengers; i++) {
                        System.out.println("\nEnter details for Passenger " + i);
                        System.out.print("Name: ");
                        String name = scanner.nextLine();

                        // Passport number validation
                        String passportNumber;
                        while (true) {
                            System.out.print("Passport Number (8 alphanumeric characters): ");
                            passportNumber = scanner.nextLine();
                            if (passportNumber.length() == 8 && passportNumber.matches("^[a-zA-Z0-9]*$")) {
                                break;
                            }
                            System.out.println("Invalid passport number. Must be exactly 8 alphanumeric characters.");
                        }

                        String bookingDate = new SimpleDateFormat("dd-MM-yyyy").format(new Date());
                        passengers.add(
                                new Passenger(name, passportNumber, bookingDate, travelDate.format(dateFormatter)));
                    }

                    reservationSystem.bookFlight(srNo, passengers);
                    break;
                case 3:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }
}

class Flight {
    private String flightNumber;
    private String city;
    private String airport;
    private String timing;
    private int availableSeats;

    Flight(String flightNumber, String city, String airport, String timing, int availableSeats) {
        this.flightNumber = flightNumber;
        this.city = city;
        this.airport = airport;
        this.timing = timing;
        this.availableSeats = availableSeats;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getCity() {
        return city;
    }

    public String getAirport() {
        return airport;
    }

    public String getTiming() { // Fixed typo from getTiming() to getTiming()
        return timing;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public boolean bookSeats(int numSeats) {
        if (availableSeats >= numSeats) {
            availableSeats -= numSeats;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return String.format("%-8s %-15s %-50s %-10s %-3d seats available",
                flightNumber, city, airport, timing, availableSeats);
    }
}

class Passenger implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private String passportNumber;
    private String bookingDate;
    private String travelDate;

    public Passenger(String name, String passportNumber, String bookingDate, String travelDate) {
        this.name = name;
        this.passportNumber = passportNumber;
        this.bookingDate = bookingDate;
        this.travelDate = travelDate;
    }

    public String getTravelDate() {
        return travelDate;
    }

    @Override
    public String toString() {
        return String.format("%-20s %-10s", name, passportNumber);
    }
}

class ReservationSystem {
    private ArrayList<Flight> flights;
    private ArrayList<ArrayList<Passenger>> bookings;

    public ReservationSystem() {
        flights = new ArrayList<>();
        bookings = new ArrayList<>();
    }

    public void addFlight(Flight flight) {
        flights.add(flight);
    }

    public void displayFlights() {
        System.out.println("\nAvailable Flights:");
        System.out.println(
                "--------------------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-8s %-15s %-50s %-10s %s\n", " Flight", "  City", "    Airport", "              Time",
                "            Seats");
        System.out.println(
                "--------------------------------------------------------------------------------------------------------------------------");

        int i = 1;
        for (Flight flight : flights) {
            System.out.println(i + ". " + flight);
            i++;
        }
    }

    public void bookFlight(int srNo, ArrayList<Passenger> passengers) {
        if (srNo < 1 || srNo > flights.size()) {
            System.out.println("Invalid Sr. No. Please try again.");
            return;
        }

        Flight flight = flights.get(srNo - 1);
        if (flight.bookSeats(passengers.size())) {
            bookings.add(passengers);
            System.out.println("\nBooking successful for " + passengers.size() + " passengers!");
            System.out.println("Flight: " + flight.getFlightNumber() + " to " + flight.getCity());
            System.out.println("Travel Date: " + passengers.get(0).getTravelDate());
            System.out.println("\nPassenger Details:");
            System.out.println("------------------------------");
            System.out.printf("%-20s %-10s\n", "Name", "Passport");
            System.out.println("------------------------------");
            for (Passenger p : passengers) {
                System.out.println(p);
            }
            System.out.println("-------------------------------");
        } else {
            System.out.println("Not enough available seats for " + passengers.size() + " passengers.");
        }
    }
}

class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String username;
    private String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}

class UserManager {
    private ArrayList<User> users;
    private static final String USER_DATA_FILE = getDataFilePath();

    public UserManager() {
        users = new ArrayList<>();
    }

    // Helper method to get a safe file path
    private static String getDataFilePath() {
        // Try user's home directory first
        String homeDir = System.getProperty("user.home");
        File dataDir = new File(homeDir, "airline_data");

        // Create directory if it doesn't exist
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        return new File(dataDir, "users.dat").getAbsolutePath();
    }

    public boolean registerUser(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                System.out.println("Username already exists.");
                return false;
            }
        }
        users.add(new User(username, password));
        System.out.println("User registered successfully!");
        return saveUsers();
    }

    public boolean loginUser(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public void loadUsers() {
        File file = new File(USER_DATA_FILE);
        if (!file.exists()) {
            System.out.println("No existing user data found. Starting fresh.");
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            users = (ArrayList<User>) ois.readObject();
            System.out.println("User data loaded successfully from: " + file.getAbsolutePath());
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading user data: " + e.getMessage());
        }
    }

    public boolean saveUsers() {
        File file = new File(USER_DATA_FILE);
        try {
            // Create the file if it doesn't exist
            if (!file.exists()) {
                file.createNewFile();
            }

            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(users);
                // System.out.println("User data saved successfully to: " +
                // file.getAbsolutePath());
                return true;
            }
        } catch (IOException e) {
            System.out.println("Error saving user data: " + e.getMessage());
            return false;
        }
    }
}