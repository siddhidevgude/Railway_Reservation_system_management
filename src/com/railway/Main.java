package com.railway;

import java.util.List;
import java.util.Scanner;

public class Main {

    
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

      
        UserService userService = new UserService();
        TrainService trainService = new TrainService();
        BookingService bookingService = new BookingService();

        while (true) {
            System.out.println("\n=== Railway Reservation System ===");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    handleRegister(sc, userService);
                    break;
                case "2":
                    User user = handleLogin(sc, userService);
                    if (user != null) 
                    {
                        userMenu(sc, user, trainService, bookingService);
                    }
                    break;
                case "3":
                    if (handleAdminLogin(sc)) {
                        adminMenu(sc, trainService, bookingService);
                    } else {
                        System.out.println(" Invalid admin credentials.");
                    }
                    break;
                case "4":
                    System.out.println(" Thank you for using Railway Reservation System!");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    // ---------- Registration ----------
    private static void handleRegister(Scanner sc, UserService userService)
    {
        System.out.println("\n--- Register ---");
        System.out.print("Full name: ");
        String fullname = sc.nextLine().trim();
        System.out.print("Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine().trim();

        boolean ok = userService.register(username, password, fullname);
        System.out.println(ok ? "Registration successful. You can now login." : "Registration failed.");
    }

    // ---------- Login ----------
    private static User handleLogin(Scanner sc, UserService userService) {
        System.out.println("\n--- Login ---");
        System.out.print("Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine().trim();

        // Call login, not register
        User user = userService.login(username, password);

        if (user == null) {
            System.out.println("❌ Login failed. Check credentials.");
        } else {
            System.out.println("✅ Welcome " + user.getFullname() + "!");
        }

        return user;
    }


    // ---------- Admin Login ----------
    private static boolean handleAdminLogin(Scanner sc) {
        System.out.println("\n--- Admin Login ---");
        System.out.print("Admin username: ");
        String u = sc.nextLine();
        System.out.print("Admin password: ");
        String p = sc.nextLine().trim();
        return ADMIN_USERNAME.equals(u) && ADMIN_PASSWORD.equals(p);
    }

    // ---------- User Menu ----------
    private static void userMenu(Scanner sc, User user, TrainService trainService, BookingService bookingService) {
        while (true) {
            System.out.println("\n--- User Menu ---");
            System.out.println("1. Search Trains");
            System.out.println("2. Book Ticket");
            System.out.println("3. Cancel Ticket");
            System.out.println("4. View My Bookings");
            System.out.println("5. Logout");
            System.out.print("Choose: ");
            String c = sc.nextLine().trim();

            switch (c) {
                case "1":
                    System.out.print("Source: ");
                    String src = sc.nextLine().trim();
                    System.out.print("Destination: ");
                    String dst = sc.nextLine().trim();
                    List<Train> found = trainService.searchTrains(src, dst);
                    if (found.isEmpty()) System.out.println("No trains found.");
                    else found.forEach(System.out::println);
                    break;

                case "2":
                    System.out.print("Enter train id to book: ");
                    int trainId = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Seats to book: ");
                    int seats = Integer.parseInt(sc.nextLine().trim());
                    int bookingId = bookingService.bookTicket(user.getUserId(), trainId, seats);
                    if (bookingId > 0) System.out.println("Booking successful. Booking ID: " + bookingId);
                    else System.out.println("Booking failed.");
                    break;

                case "3":
                    System.out.print("Booking ID to cancel: ");
                    int bId = Integer.parseInt(sc.nextLine().trim());
                    boolean cancelled = bookingService.cancelBooking(bId, user.getUserId());
                    System.out.println(cancelled ? "Canceled successfully." : "Cancel failed.");
                    break;

                case "4":
                    List<Booking> myBookings = bookingService.getBookingsByUser(user.getUserId());
                    if (myBookings.isEmpty()) System.out.println(" No bookings yet.");
                    else myBookings.forEach(System.out::println);
                    break;

                case "5":
                    System.out.println("Logging out...");
                    return;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }
    

    // ---------- Admin Menu ----------
    private static void adminMenu(Scanner sc, TrainService trainService, BookingService bookingService) {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Add Train");
            System.out.println("2. View All Trains");
            System.out.println("3. Update Train");
            System.out.println("4. Delete Train");
            System.out.println("5. View All Bookings");
            System.out.println("6. Logout");
            System.out.print("Choose: ");
            String c = sc.nextLine().trim();

            switch (c) {
                case "1":
                    System.out.print("Train name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Source: ");
                    String source = sc.nextLine().trim();
                    System.out.print("Destination: ");
                    String dest = sc.nextLine().trim();
                    System.out.print("Total seats: ");
                    int total = Integer.parseInt(sc.nextLine().trim());
                    Train newTrain = new Train(name, source, dest, total, total);
                    boolean added = trainService.addTrain(newTrain);
                    System.out.println(added ? "✅ Train added." : " Add failed.");
                    break;

                case "2":
                    List<Train> trains = trainService.listAllTrains();
                    if (trains.isEmpty()) System.out.println(" No trains.");
                    else trains.forEach(System.out::println);
                    break;

                case "3":
                    System.out.print("Train id to update: ");
                    int tId = Integer.parseInt(sc.nextLine().trim());
                    Train t = trainService.getTrainById(tId);
                    if (t == null) {
                        System.out.println(" Train not found.");
                        break;
                    }
                    System.out.println("Current: " + t);
                    System.out.print("New name (enter to keep): ");
                    String nm = sc.nextLine().trim();
                    if (!nm.isEmpty()) t.setTrainName(nm);
                    System.out.print("New source (enter to keep): ");
                    String ns = sc.nextLine().trim();
                    if (!ns.isEmpty()) t.setSource(ns);
                    System.out.print("New destination (enter to keep): ");
                    String nd = sc.nextLine().trim();
                    if (!nd.isEmpty()) t.setDestination(nd);
                    System.out.print("New total seats (enter to keep): ");
                    String totStr = sc.nextLine().trim();
                    if (!totStr.isEmpty()) {
                        int totNew = Integer.parseInt(totStr);
                        int booked = t.getTotalSeats() - t.getAvailableSeats();
                        t.setTotalSeats(totNew);
                        t.setAvailableSeats(Math.max(0, totNew - booked));
                    }
                    boolean updated = trainService.updateTrain(t);
                    System.out.println(updated ? " Train updated." : "Update failed.");
                    break;

                case "4":
                    System.out.print("Train id to delete: ");
                    int delId = Integer.parseInt(sc.nextLine().trim());
                    boolean deleted = trainService.deleteTrain(delId);
                    System.out.println(deleted ? " Deleted." : " Delete failed.");
                    break;

                case "5":
                    List<Booking> all = bookingService.getAllBookings();
                    if (all.isEmpty()) System.out.println("No bookings.");
                    else all.forEach(System.out::println);
                    break;

                case "6":
                    System.out.println("Admin logout.");
                    return;

                default:
                    System.out.println(" Invalid option.");
            }
        }
    }
}
