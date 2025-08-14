import java.sql.*;
//import java.sql.*;
//import.java.time.format.DateTimeParseException;
import java.util.*;
import java.sql.Date;
// import java.util.Scanner;
// import java.sql.*;
//import.java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
// import java.time.format.DateTimeParseException;
// import java.util.ArrayList;
// import java.util.HashSet;

// import java.util.List;
// import java.util.Random;
// import java.util.Scanner;
// import java.util.Set;
// import java.util.Iterator;
class rms {

    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/way";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "";

    // Safe input helpers with basic validation and exception handling
    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                String token = scanner.next();
                int value = Integer.parseInt(token);
                if (value < min || value > max) {
                    System.out.println("Please enter a number between " + min + " and " + max + ".");
                    System.out.println("--------------------------------------------------");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
                System.out.println("--------------------------------------------------");
            } catch (NoSuchElementException e) {
                System.out.println("No input received. Please try again.");
                System.out.println("--------------------------------------------------");
            }
        }
    }

    private static String readNonEmpty(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String s = scanner.next();
                if (s != null && !s.trim().isEmpty()) {
                    return s.trim();
                }
                System.out.println("Input cannot be empty. Please try again.");
                System.out.println("--------------------------------------------------");
            } catch (NoSuchElementException e) {
                System.out.println("No input received. Please try again.");
                System.out.println("--------------------------------------------------");
            }
        }
    }

    // Read double with lower bound validation
    private static double readDouble(Scanner scanner, String prompt, double minValue) {
        while (true) {
            System.out.print(prompt);
            try {
                String token = scanner.next();
                double value = Double.parseDouble(token);
                if (value < minValue) {
                    System.out.println("Please enter a number >= " + minValue + ".");
                    System.out.println("--------------------------------------------------");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
                System.out.println("--------------------------------------------------");
            } catch (NoSuchElementException e) {
                System.out.println("No input received. Please try again.");
                System.out.println("--------------------------------------------------");
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("==================================================");
        System.out.println("      Welcome To The Train Reservation System     ");
        System.out.println("==================================================");
        System.out.println("Please select your role:");
        System.out.println("1. Admin");
        System.out.println("2. User");
        System.out.println("--------------------------------------------------");
        int choice = readInt(scanner, "Enter your choice: ", 1, 2);
        System.out.println("--------------------------------------------------");

        if (choice == 1) {
            System.out.println("                Admin Login               ");
            System.out.println("--------------------------------------------------");
            String adminName = "admin";
            String adminPassword = "123";

            String enteredName = readNonEmpty(scanner, "Enter Admin Name: ");
            String enteredPassword = readNonEmpty(scanner, "Enter Admin Password: ");

            if (adminName.equals(enteredName) && adminPassword.equals(enteredPassword)) {

                adminMenu(scanner);
            }
        } else if (choice == 2) {
            System.out.println("==================================================");
            System.out.println("                User Section                ");
            System.out.println("==================================================");
            System.out.println("1. Sign Up");
            System.out.println("2. Log In");
            System.out.println("--------------------------------------------------");
            int userChoice = readInt(scanner, "Enter your choice: ", 1, 2);

            if (userChoice == 1) {
                signUp(scanner);
                displayUserMenu(scanner);
            } else if (userChoice == 2) {

                if (logIn(scanner)) {
                    displayUserMenu(scanner);
                } else {
                    System.out.println("--------------------------------------------------");
                    System.out.println("Invalid credentials. Please try again.");
                    System.out.println("--------------------------------------------------");
                }
            } else {
                System.out.println("--------------------------------------------------");
                System.out.println("Invalid choice. Please select either 1 or 2.");
                System.out.println("--------------------------------------------------");
            }
        } else {
            System.out.println("--------------------------------------------------");
            System.out.println("Invalid choice. Please select either 1 or 2.");
            System.out.println("--------------------------------------------------");
        }
    }

    private static void signUp(Scanner scanner) {
        System.out.println("==================================================");
        System.out.println("               User Registration                  ");
        System.out.println("==================================================");
        String username = readNonEmpty(scanner, "Enter your username: ");

        if (isUserExists(username)) {
            System.out.println("--------------------------------------------------");
            System.out.println("Username already exists. Please try a different one.");
            System.out.println("--------------------------------------------------");
        } else {
            String password = readNonEmpty(scanner, "Enter your password: ");
            saveUserToDatabase(username, password);
            System.out.println("--------------------------------------------------");
            System.out.println("Sign-up successful! Welcome, " + username + "!");
            System.out.println("--------------------------------------------------");
        }
    }

    private static boolean logIn(Scanner scanner) {
        System.out.println("==================================================");
        System.out.println("                 User Login                       ");
        System.out.println("==================================================");
        String username = readNonEmpty(scanner, "Enter your username: ");

        System.out.print("Enter your password: ");
        String password = scanner.next();

        boolean isAuthenticated = authenticateUser(username, password);

        if (isAuthenticated) {
            System.out.println("--------------------------------------------------");
            System.out.println("Login successful! Welcome back, " + username + "!");
            System.out.println("--------------------------------------------------");
        } else {
            System.out.println("--------------------------------------------------");
            System.out.println("Invalid credentials. Please try again.");
            System.out.println("--------------------------------------------------");
        }

        return isAuthenticated;
    }

    private static boolean isUserExists(String username) {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                PreparedStatement pstmt = conn.prepareStatement("SELECT username FROM users WHERE username = ?")) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            return rs.next(); // Return true if user exists, false otherwise
        } catch (SQLException e) {
            System.out.println("Database error while checking user existence.");
            System.out.println("SQLState: " + e.getSQLState() + ", ErrorCode: " + e.getErrorCode());
            System.out.println("Message: " + e.getMessage());
            System.out.println("--------------------------------------------------");
            return false;
        }
    }

    private static boolean authenticateUser(String username, String password) {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                PreparedStatement pstmt = conn
                        .prepareStatement("SELECT username FROM users WHERE username = ? AND password = ?")) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            return rs.next(); // Return true if credentials are valid, false otherwise
        } catch (SQLException e) {
            System.out.println("Database error while authenticating user.");
            System.out.println("SQLState: " + e.getSQLState() + ", ErrorCode: " + e.getErrorCode());
            System.out.println("Message: " + e.getMessage());
            System.out.println("--------------------------------------------------");
            return false;
        }
    }

    private static void saveUserToDatabase(String username, String password) {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                PreparedStatement pstmt = conn
                        .prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)")) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Failed to save user to database.");
            System.out.println("SQLState: " + e.getSQLState() + ", ErrorCode: " + e.getErrorCode());
            System.out.println("Message: " + e.getMessage());
            System.out.println("--------------------------------------------------");
        }
    }

    private static void displayUserMenu(Scanner scanner) {
        while (true) {
            System.out.println("==================================================");
            System.out.println("                     User Menu                    ");
            System.out.println("==================================================");
            System.out.println("1. Train Search");
            System.out.println("2. Book Train");
            System.out.println("3. Exit");
            System.out.println("--------------------------------------------------");
            int userAction = readInt(scanner, "Please select an option (1-3): ", 1, 3);
            System.out.println("--------------------------------------------------");
            if (userAction == 1) {
                trainSearch(scanner);
            } else if (userAction == 2) {
                bookTrainMenu(scanner);
            } else if (userAction == 3) {
                System.out.println("Thank you for using the Train Reservation System. Goodbye!");
                System.out.println("==================================================");
                return; // Exit the loop and method, ending the program
            } else {
                System.out.println("Invalid choice. Please try again.");
                System.out.println("--------------------------------------------------");
            }
        }
    }

    // Define the methods trainSearch, bookTrainMenu, and other methods as needed...
    private static void trainSearch(Scanner scanner) {
        System.out.println("==================================================");
        System.out.println("                  Train Search                    ");
        System.out.println("==================================================");
        System.out.print("Enter departure station: ");
        String fromStation = scanner.next();

        System.out.print("Enter arrival station: ");
        String toStation = scanner.next();

        System.out.print("Enter date (YYYY-MM-DD): ");
        String date = scanner.next();
        System.out.println("--------------------------------------------------");

        LinkedList<Train> availableTrains = new LinkedList<>();

        try (Connection connection = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD)) {
            // Query to fetch available trains
            String query = "SELECT Train_No, name, date, FromStation, ToStation, DepartureTime, ArrivalTime, available_seat, Price "
                    +
                    "FROM train " +
                    "WHERE FromStation = ? AND ToStation = ? AND date = ?";

            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, fromStation);
                statement.setString(2, toStation);
                statement.setString(3, date);

                ResultSet resultSet = statement.executeQuery();

                System.out.println("Available Trains:");
                boolean trainFound = false;
                while (resultSet.next()) {
                    int trainNo = resultSet.getInt("Train_No");
                    String name = resultSet.getString("name");
                    String trainDate = resultSet.getString("date");
                    String from = resultSet.getString("FromStation");
                    String to = resultSet.getString("ToStation");
                    String departureTime = resultSet.getString("DepartureTime");
                    String arrivalTime = resultSet.getString("ArrivalTime");
                    int availableSeats = resultSet.getInt("available_seat");
                    double price = resultSet.getDouble("Price");

                    // Create a Train object and add it to the LinkedList
                    Train train = new Train(trainNo, name, trainDate, from, to, departureTime, arrivalTime,
                            availableSeats, price);
                    availableTrains.add(train);

                    trainFound = true;
                }

                if (!trainFound) {
                    System.out.println("--------------------------------------------------");
                    System.out.println("No trains available for the given criteria.");
                    System.out.println("--------------------------------------------------");
                } else {
                    // Display all available trains
                    System.out.println("--------------------------------------------------");
                    for (Train train : availableTrains) {
                        System.out.println(train);
                    }
                    System.out.println("--------------------------------------------------");

                    // Ask for train number
                    int selectedTrainNo = readInt(scanner, "Enter the Train No you want to select: ", 1, Integer.MAX_VALUE);

                    // Find the selected train from the LinkedList
                    Train selectedTrain = null;
                    for (Train train : availableTrains) {
                        if (train.trainNo == selectedTrainNo) {
                            selectedTrain = train;
                            break;
                        }
                    }

                    if (selectedTrain != null) {
                        System.out.println("You selected Train: " + selectedTrain);
                        // Further logic for booking can be implemented here...
                    } else {
                        System.out.println("Invalid Train No selected.");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error while searching trains.");
            System.out.println("SQLState: " + e.getSQLState() + ", ErrorCode: " + e.getErrorCode());
            System.out.println("Message: " + e.getMessage());
            System.out.println("--------------------------------------------------");
        }
        System.out.println("==================================================");
    }

    private static void bookTrainMenu(Scanner scanner) {
        LinkedList<Passenger> passengers = new LinkedList<>();

        while (true) {
            System.out.println("==================================================");
            System.out.println("                 Booking Menu                       ");
            System.out.println("==================================================  ");

            System.out.println("1. Add Passenger");
            System.out.println("2. Select Train and Proceed to Book");
            System.out.println("3. Cancel Ticket");
            System.out.println("4. Exit");
            System.out.println("--------------------------------------------------");
            int bookingAction = readInt(scanner, "Please select an option (1-4): ", 1, 4);
            System.out.println("--------------------------------------------------");

            switch (bookingAction) {
                case 1:
                    addPassenger(scanner, passengers);
                    break;
                case 2:
                    selectTrainAndBook(scanner, passengers);
                    break;
                case 3:
                    cancelTicket(scanner);
                    break;
                case 4:
                    System.out.println("Exiting Booking Menu.");
                    return; // Exit back to the main menu
                default:
                    System.out.println("--------------------------------------------------");
                    System.out.println("Invalid choice. Please try again.");
                    System.out.println("--------------------------------------------------");

            }
        }
    }

    LinkedList<Passenger> passengerList = new LinkedList<>();

    private static void addPassenger(Scanner scanner, LinkedList<Passenger> passengers) {

        System.out.print("Enter the number of passengers you want to add: ");
        int numPassengers = scanner.nextInt();
        System.out.println("Enter train number:");
        int trainNo = scanner.nextInt();
        int a = getAvailableSeatsForTrain(trainNo);
        // Initialize availability based on the train number
        // initializeAvailability(availableSeats);
        for (int i = 0; i < numPassengers; i++) {
            int seat = 0;
            System.out.print("Enter name: ");
            String name = scanner.next();

            pName.add(name);
            System.out.print("Enter gender (M/F): ");
            String gender = scanner.next();
            while (!gender.equalsIgnoreCase("M") && !gender.equalsIgnoreCase("F")) {
                System.out.print("Invalid input. Please enter gender (M/F): ");
                gender = scanner.next();
            }

            // Get age
            System.out.print("Enter age: ");
            while (!scanner.hasNextInt()) {
                System.out.print("Invalid age. Please enter a valid age: ");
                scanner.next();
            }
            int age = scanner.nextInt();

            System.out.print("Enter phone number: ");
            String phoneNumber = scanner.next();

            if (isValidPhoneNumber(phoneNumber)) {
                System.out.println("Valid phone number.");

            } else {

                System.out.println("Invalid phone number.");
            }

            // Generate Passenger ID (PID) automatically
            int pid = generatePassengerID();

            System.out.println("Available Seats Pattern:");

            int seatNumber = displaySeatPattern(a, 0);// Display seating pattern based on availability

            // System.out.print("Select seat number: ");
            // int seatNumber = scanner.nextInt();
            // seat=seatNumber;
            // seatList.add(seat);
            // Check if seat is available
            if (isSeatAvailable(seatNumber)) {

                passengers.add(new Passenger(pid, name, gender, age, phoneNumber, seatNumber,
                        trainNo));
                System.out.println("Passenger added successfully! PID: " + pid);
            } else {
                System.out.println("Seat already booked. Please select another seat.");
            }
        }
    }

    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber.matches("[789]\\d{9}")) {
            System.out.println("Valid phone number.");
        } else {
            System.out.println("Invalid phone number. It should be 10 digits and start with 7, 8, or 9.");
        }
        return phoneNumber.length() == 10 && phoneNumber.matches("\\d{10}");
    }

    // Method to insert passenger details into confirm_pass
    private static void insertConfirmPassDetails(List<Passenger> passengers, int trainNo, String pm) {
        String sql = "INSERT INTO confirm_pass (Name, Train_No, SeatNumber, PaymentMethod, PhoneNumber) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (Passenger passenger : passengers) {
                pstmt.setString(1, passenger.getName());
                pstmt.setInt(2, trainNo);
                pstmt.setInt(3, passenger.getSeatNumber());
                pstmt.setString(4, pm); // Example payment method, replace with actual value
                // pstmt.setString(5, "Paid");
                pstmt.setString(5, passenger.getPhoneNumber());

                pstmt.addBatch();
            }

            pstmt.executeBatch();
            System.out.println("Passenger details successfully added to confirm_pass.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Main method to handle train booking and payment
    private static void selectTrainAndBook(Scanner scanner, LinkedList<Passenger> passengers) {
        String pm = "";
        System.out.print("Enter Train No: ");
        int trainNo = scanner.nextInt();

        // Check if train is available
        if (!isTrainAvailable(trainNo)) {
            System.out.println("Train not available. Please select another train.");
            return;
        }

        System.out.println("Enter the number of PIDs you want to add: ");
        int numPIDs = scanner.nextInt();

        double totalAmount = 0.0;
        List<Passenger> selectedPassengers = new ArrayList<>();
        for (int i = 0; i < numPIDs; i++) {
            System.out.print("Enter PID: ");
            int pid = scanner.nextInt();

            // Find passenger details from the LinkedList
            Passenger passenger = findPassengerByPID(passengers, pid);
            if (passenger != null) {
                totalAmount += calculateTicketPrice(trainNo, numPIDs);
                selectedPassengers.add(passenger);
            } else {
                System.out.println("Invalid PID.");
                return;
            }

        }

        System.out.println("Total Amount: " + totalAmount);
        System.out.print("Do you want to proceed with the payment? (yes/no): ");
        String proceed = scanner.next();

        if (proceed.equalsIgnoreCase("yes")) {
            pm = handlePayment(scanner, totalAmount);
            insertConfirmPassDetails(selectedPassengers, trainNo, pm);
            logPaymentTransaction(trainNo, totalAmount, pm);
            displayTicketDetails(trainNo, selectedPassengers);
        } else {
            System.out.println("Booking cancelled.");
        }
    }

    // Method to display ticket details (dummy implementation)
    private static void displayTicketDetails(int trainNo, List<Passenger> passengers) {
        System.out.println("============================================================");
        System.out.println("Displaying ticket details for Train No: " + trainNo);
        for (Passenger passenger : passengers) {
            System.out.println("PID: " + passenger.getPid() + ", Name: " + passenger.getName() +
                    ", Seat: " + passenger.getSeatNumber());
        }
        System.out.println("=============================================================");
        System.out.println(" ");
    }

    private static void logPaymentTransaction(int trainNo, double amount, String paymentMethod) {
        String insertSQL = "INSERT INTO transaction (Train_No, Amount, Payment_Method, Timestamp) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {

            pstmt.setInt(1, trainNo);
            pstmt.setDouble(2, amount);
            pstmt.setString(3, paymentMethod);
            pstmt.setTimestamp(4, new Timestamp(System.currentTimeMillis()));

            pstmt.executeUpdate();
            System.out.println("Payment transaction logged successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void cancelTicket(Scanner scanner) {
        System.out.print("Enter Train No: ");
        int trainNo = scanner.nextInt();
        System.out.print("Enter Seat No: ");
        int seatNo = scanner.nextInt();
        System.out.print("Enter PID: ");
        int pid = scanner.nextInt();

        System.out.print("Do you want to cancel the ticket? (yes/no): ");
        String confirm = scanner.next();

        if (confirm.equalsIgnoreCase("yes")) {
            if (!cancel(trainNo, seatNo, pid)) {
                System.out.println("Booking cancelled successfully.");
            } else {
                System.out.println("Failed to cancel booking.");
            }
        } else {
            System.out.println("Booking is safe.");
        }
    }

    public static int generatePassengerID() {
        // Generate a unique PID
        return (int) (Math.random() * 100000); // Ensure uniqueness as needed
    }

    // private static int availability; // Total number of available seats
    private static Set<Integer> seatList = new HashSet<>(); // List of booked seats
    private static List<Integer> sNo = new ArrayList<>(); // Selected seat numbers
    private static int person; // Number of persons
    private static Scanner sc = new Scanner(System.in); // Scanner for user input
    private static Map<Integer, String> bookingDetails = new HashMap<>(); // Booking details
    private static List<String> pName = new ArrayList<>(); // List of passenger names

    // Method to check if a seat is available
    private static boolean isSeatAvailable(int seatNumber) {
        // // Implementation to check if a seat is available
        return !seatList.contains(seatNumber);
    }

    // Example method to initialize 'availability'
    private static int getAvailableSeatsForTrain(int trainNo) {
        int availableSeats = 0;

        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD)) {
            String sql = "SELECT available_seat FROM train WHERE Train_No = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, trainNo);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    availableSeats = rs.getInt("available_seat");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return availableSeats;
    }

    // Your existing method to display seat pattern
    private static int displaySeatPattern(int availability, int h) {
        int seatpre = 0;
        int number = availability / 6;
        int k = h;
        char ch = 'A';
        for (int i = 1; i <= number; i++) {
            System.out.print(ch + "  ");
            for (int j = 1; j <= 8; j++) {
                if ((j == 4) || (j == 5)) {
                    System.out.print("   ");
                } else {
                    if (seatList.contains(k)) {
                        if (availability > 99) {
                            System.out.print("--- ");
                        } else {
                            System.out.print("-- ");
                        }
                    } else {
                        if (availability > 99) {
                            System.out.print(String.format("%03d", k));
                        } else {
                            System.out.print(String.format("%02d", k));
                        }
                        System.out.print(" ");
                    }
                    k++;
                }
            }
            ch++;
            System.out.println();
        }
        // sc.nextLine();
        for (int i = 0; i < 1; i++) {
            boolean check = true;
            while (check) {

                System.out.println("\nSelect seat for Person ");
                int seat = sc.nextInt();
                seatpre = seat;
                check = false;
                if (seatList.contains(seat)) {
                    System.out.println("Seat is already booked");
                    i--;

                } else if (sNo.contains(seat)) {
                    System.out.println("You have already selected this seat. Please choose another seat");
                    i--;

                } else if (seat <= 0 || seat > availability) {
                    System.out.println("Seat number is out of range. Please enter carefully.");
                    i--;

                } else {
                    sNo.add(seat);
                    bookingDetails.put(seat, pName.get(i));

                }
            }
        }
        return seatpre;

    }

    private static boolean cancel(int trainNo, int seatNo, int pid) {

        String deleteSQL = "DELETE FROM confirm_pass WHERE Train_No = ? AND SeatNumber = ? AND PID = ?";

        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                PreparedStatement pstmt = conn.prepareStatement(deleteSQL)) {

            pstmt.setInt(1, trainNo);
            pstmt.setInt(2, seatNo);
            pstmt.setInt(3, pid);

            int rowsAffected = pstmt.executeUpdate();

            // If rowsAffected is greater than 0, the deletion was successful
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Helper methods to handle the booking process

    private static boolean isTrainAvailable(int trainNo) {
        // Check if the train is available in the database
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                PreparedStatement pstmt = conn.prepareStatement("SELECT Train_No FROM Train WHERE Train_No = ?")) {

            pstmt.setInt(1, trainNo);
            ResultSet rs = pstmt.executeQuery();

            return rs.next(); // Return true if train exists
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static Passenger findPassengerByPID(LinkedList<Passenger> passengers, int pid) {
        for (Passenger passenger : passengers) {
            if (passenger.getPid() == pid) {
                return passenger;
            }
        }
        return null;
    }

    public static double getPrice(int trainno) {
        String sql = "SELECT Price FROM train WHERE Train_No = ?";
        double pr = 0.0;
        try (Connection connection = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                PreparedStatement statement = connection.prepareStatement(sql)) {

            // Set the value for the name parameter
            statement.setInt(1, trainno);

            // Execute the query
            ResultSet resultSet = statement.executeQuery();

            // Process the result
            if (resultSet.next()) {
                pr = resultSet.getInt("Price");
                return (double) pr;
            } else {
                System.out.println("User not found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pr;
    }

    private static double calculateTicketPrice(int trainNo, int totalp) {
        double p = getPrice(trainNo);
        return p;
    }

    private static String handlePayment(Scanner scanner, double totalAmount) {
        PaymentManager paymentManager = new PaymentManager();
        String paymentMethod = "";
        while (true) {
            System.out.println("\nPayment Menu:");
            System.out.println("1. Add Payment");
            System.out.println("2. Proceed Remaining Payment");
            // System.out.println("3. Check Payment Status");
            System.out.println("3. Display All Paid Payments");
            System.out.println("4. Exit");
            System.out.print("Select an option: ");
            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter  ID: ");
                    int bookingId = scanner.nextInt();
                    System.out.print("Enter Amount: ");
                    double amount = scanner.nextDouble();
                    while (!(paymentMethod.equalsIgnoreCase("Credit Card") || paymentMethod.equalsIgnoreCase("UPI")
                            || paymentMethod.equalsIgnoreCase("Debit card"))) {
                        System.out
                                .print("Enter Payment Method (Only 'Credit Card' or 'Debit Card' or 'UPI' is valid): ");
                        // scanner.nextLine(); // Clear newline left-over
                        paymentMethod = scanner.nextLine().toUpperCase();
                        if (!(paymentMethod.equalsIgnoreCase("Credit Card") || paymentMethod.equalsIgnoreCase("UPI")
                                || paymentMethod.equalsIgnoreCase("Debit card"))) {
                            System.out.println(
                                    "Invalid payment method. Please enter 'Credit Card' or 'Debit Card' or 'UPI'.");
                        }
                    }
                    paymentManager.addPayment(bookingId, amount, paymentMethod);
                    break;

                case 2:
                    System.out.print("Enter Payment ID to proceed: ");
                    int paymentId = scanner.nextInt();
                    if (paymentManager.markPaymentAsPaid(paymentId, paymentMethod)) {
                        System.out.println("Payment marked as paid.");
                        Payment payment = paymentManager.checkPaymentStatus(paymentId);
                        return paymentMethod;

                    } else {
                        System.out.println("Payment ID not found.");
                    }

                    break;

                case 3:
                    paymentManager.displayPayments();
                    break;

                case 4:
                    System.out.println("Exiting...");
                    // scanner.close();
                    bookTrainMenu(scanner);

                default:
                    System.out.println("Invalid option. Please try again.");
            }

        }

    }

    // System.out.println("Payment of " + totalAmount + " successful!");

    // private static void displayTicketDetails(int trainNo, LinkedList<Passenger>
    // passengers) {
    // System.out.println("Ticket Details:");
    // for (Passenger passenger : passengers) {
    // System.out.println("Train No: " + trainNo + ", PID: " + passenger.getPid() +
    // ", Seat: " + passenger.getSeatNumber());
    // }
    // }

    private static void adminMenu(Scanner scanner) {
        while (true) {
            System.out.println("Admin Menu:");
            System.out.println("1. Add Train");
            System.out.println("2. Remove Train");
            System.out.println("3. Show Available Trains");
            System.out.println("4. Get Transactions for Specific Date");
            System.out.println("5. Exit");

            int adminAction = scanner.nextInt();
            switch (adminAction) {
                case 1:
                    addTrain(scanner);
                    break;
                case 2:
                    removeTrain(scanner);
                    break;
                case 3:
                    showAvailableTrains(scanner);
                    break;
                case 4:
                    getTransactionsForDate(scanner);
                    break;
                case 5:
                    System.out.println("Exiting to Main Menu.");
                    return; // Exit back to the main menu
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void addTrain(Scanner scanner) {
        System.out.println("Enter Train details:");

        System.out.print("Train No: ");
        int trainNo = scanner.nextInt();

        System.out.print("Name: ");
        String name = scanner.next();

        LocalDate date = null;
        LocalDate today = LocalDate.now();

        try {
            boolean x = true;
            while (x) {
                System.out.print("Date (yyyy-MM-dd): ");
                date = LocalDate.parse(scanner.next(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));

                if (!date.isBefore(today)) {
                    System.out.println("your date is valide");
                    x = false;
                } else {
                    System.out.println("Entered date's formate is wrong or you entered date is in past");

                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }

        System.out.print("From Station: ");
        String fromStation = scanner.next();

        System.out.print("To Station: ");
        String toStation = scanner.next();

        System.out.print("Departure Time (HH:mm:ss): ");
        Time departureTime = Time.valueOf(scanner.next());

        System.out.print("Arrival Time (HH:mm:ss): ");
        Time arrivalTime = Time.valueOf(scanner.next());

        System.out.print("Available Seats: ");
        int availableSeats = scanner.nextInt();

        System.out.print("Price: ");
        int price = scanner.nextInt();
        Train t = new Train(trainNo, name, name, fromStation, toStation, fromStation, toStation, availableSeats, price);
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                PreparedStatement pstmt = conn.prepareStatement(
                        "INSERT INTO Train (Train_No, name, date, FromStation, ToStation, DepartureTime, ArrivalTime, available_seat, Price) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {

            pstmt.setInt(1, trainNo);
            pstmt.setString(2, name);
            pstmt.setDate(3, Date.valueOf(date));
            pstmt.setString(4, fromStation);
            pstmt.setString(5, toStation);
            pstmt.setTime(6, departureTime);
            pstmt.setTime(7, arrivalTime);
            pstmt.setInt(8, availableSeats);
            pstmt.setInt(9, price);
            pstmt.executeUpdate();

            System.out.println("Train added successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void removeTrain(Scanner scanner) {
        System.out.println("Enter the Train No you want to remove: ");
        int trainNo = scanner.nextInt();

        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Train WHERE Train_No = ?")) {

            pstmt.setInt(1, trainNo);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Train removed successfully!");
            } else {
                System.out.println("No train found with the given Train No.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void showAvailableTrains(Scanner scanner) {
        System.out.println("Available Trains:");

        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM Train");
                ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int trainNo = rs.getInt("Train_No");
                String name = rs.getString("name");
                Date date = rs.getDate("date");
                String fromStation = rs.getString("FromStation");
                String toStation = rs.getString("ToStation");
                Time departureTime = rs.getTime("DepartureTime");
                Time arrivalTime = rs.getTime("ArrivalTime");
                int availableSeats = rs.getInt("available_seat");
                int price1 = rs.getInt("Price");

                System.out.println("Train No: " + trainNo);
                System.out.println("Name: " + name);
                System.out.println("Date: " + date);
                System.out.println("From Station: " + fromStation);
                System.out.println("To Station: " + toStation);
                System.out.println("Departure Time: " + departureTime);
                System.out.println("Arrival Time: " + arrivalTime);
                System.out.println("Available Seats: " + availableSeats);
                System.out.println("Price: " + price1);
                System.out.println("---------------------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void getTransactionsForDate(Scanner scanner) {
        System.out.println("Enter date (yyyy-MM-dd) to get transactions: ");
        String dateInput = scanner.next();

        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
                CallableStatement stmt = conn.prepareCall("{CALL GetTransactionsByTimeStamp(?)}")) {

            LocalDate date = LocalDate.parse(dateInput, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            Timestamp timestamp = Timestamp.valueOf(date.atStartOfDay());

            stmt.setTimestamp(1, timestamp);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {

                    int trainId = rs.getInt("Train_No");
                    double amount = rs.getDouble("amount");
                    String method = rs.getString("Payment_Method");

                    Timestamp ts = rs.getTimestamp("timestamp");

                    System.out.println("Train No: " + trainId);
                    System.out.println("Amount: " + amount);
                    System.out.println("Payment Method: " + method);

                    System.out.println("Timestamp: " + ts);
                    System.out.println("---------------------------");
                }
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}

class PaymentManager extends rms {
    private LinkedList<Payment> payments = new LinkedList<>();
    private static int paymentCounter = 1;
    Scanner sc = new Scanner(System.in);

    // Add a payment
    public void addPayment(int bookingId, double amount, String paymentMethod) {
        Payment payment = new Payment(paymentCounter++, bookingId, amount, paymentMethod, "Not Paid");
        payments.add(payment);
        System.out.println("Payment added: " + payment);
        System.out.println("Your PaymentID:" + payment.getPaymentId());
    }

    // Mark a payment as paid
    public boolean markPaymentAsPaid(int paymentId, String paymentMethod) {
        if (paymentMethod.equals("UPI")) {
            System.out.println("Enter valid phone number to proceed payment by UPI:");
            String ph = sc.next();
            if (isValidPhoneNumber(ph)) {
                System.out.println("Valid phone number.");
                System.out.println("5-digit passcode will be sent!");
                int passcode = generatePassengerID();
                System.out.println("---" + passcode + "---");
                System.out.println("Enter passcode:");
                int pass = sc.nextInt();
                if (passcode == pass) {
                    for (Payment payment : payments) {
                        if (payment.getPaymentId() == paymentId) {
                            payment.setPaymentStatus("Paid");
                            System.out.println("Payment updated: " + payment);
                            return true;
                        }
                    }
                }
            } else {
                System.out.println("Invalid phone number.");
                markPaymentAsPaid(paymentId, paymentMethod);
            }
        } else {
            for (Payment payment : payments) {
                if (payment.getPaymentId() == paymentId) {
                    payment.setPaymentStatus("Paid");
                    System.out.println("Payment updated: " + payment);
                    return true;
                }
            }
        }

        return false;
    }

    // Check payment status
    public Payment checkPaymentStatus(int paymentId) {
        for (Payment payment : payments) {
            if (payment.getPaymentId() == paymentId) {
                return payment;
            }
        }
        return null;
    }

    // Display all payments
    public void displayPayments() {
        if (payments.isEmpty()) {
            System.out.println("No payments available.");
        } else {
            for (Payment payment : payments) {
                System.out.println(payment);
            }
        }
    }
}

class Train {
    int trainNo;
    String name;
    String date;
    String fromStation;
    String toStation;
    String departureTime;
    String arrivalTime;
    int availableSeats;
    static double price;

    public Train(int trainNo, String name, String date, String fromStation, String toStation, String departureTime,
            String arrivalTime, int availableSeats, double price) {
        this.trainNo = trainNo;
        this.name = name;
        this.date = date;
        this.fromStation = fromStation;
        this.toStation = toStation;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.availableSeats = availableSeats;
        this.price = price;
    }

    @Override
    public String toString() {
        return String.format(
                "Train No: %d, Name: %s, Date: %s, From: %s, To: %s, Departure: %s, Arrival: %s, Available Seats: %d, Price: %.2f",
                trainNo, name, date, fromStation, toStation, departureTime, arrivalTime, availableSeats, price);
    }

}

class Payment {
    private int paymentId;
    private int bookingId;
    private double amount;
    private String paymentMethod;
    private String paymentStatus; // "Paid" or "Not Paid"

    // Constructor
    public Payment(int paymentId, int bookingId, double amount, String paymentMethod, String paymentStatus) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    // Getters and Setters
    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    @Override
    public String toString() {
        return "PaymentId: " + paymentId + ", BookingId: " + bookingId + ", Amount: " + amount +
                ", PaymentMethod: " + paymentMethod + ", Status: " + paymentStatus;
    }
}

class Passenger {
    private int pid;
    private String name;
    private String gender;
    private int age;
    private String phoneNumber;
    private int seatNumber;
    private int trainNo;

    // Constructor
    public Passenger(int pid, String name, String gender, int age, String phoneNumber, int seatNumber, int trainNo) {
        this.pid = pid;
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.phoneNumber = phoneNumber;
        this.seatNumber = seatNumber;
        this.trainNo = trainNo;
    }

    // Getters
    public int getPid() {
        return pid;
    }

    public String getName() {
        return name;
    }

    public String getGender() {
        return gender;
    }

    public int getAge() {
        return age;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public int getTrainNo() {
        return trainNo;
    }

    // Optionally, you can override toString() for easier debugging
    @Override
    public String toString() {
        return "Passenger{" +
                "pid=" + pid +
                ", name='" + name + '\'' +
                ", gender='" + gender + '\'' +
                ", age=" + age +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", seatNumber=" + seatNumber +
                ", trainNo=" + trainNo +
                '}';
    }
}