import java.io.*;
import java.util.*;

class Room {
    int roomId;
    String category;
    double price;
    boolean available;

    Room(int roomId, String category, double price) {
        this.roomId = roomId;
        this.category = category;
        this.price = price;
        this.available = true;
    }

    void displayRoom() {
        String status = available ? "Available" : "Booked";
        System.out.println("Room ID: " + roomId + " | " + category + " | Price: ₹" + price + " | " + status);
    }
}

class Customer {
    String name;
    String phone;
    String email;

    Customer(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }
}

class Reservation {
    int reservationId;
    Customer customer;
    Room room;
    String checkIn;
    String checkOut;
    String paymentStatus;

    Reservation(int reservationId, Customer customer, Room room, String checkIn, String checkOut, String paymentStatus) {
        this.reservationId = reservationId;
        this.customer = customer;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.paymentStatus = paymentStatus;
    }

    void displayReservation() {
        System.out.println("\nReservation ID: " + reservationId);
        System.out.println("Customer: " + customer.name);
        System.out.println("Room: " + room.roomId + " (" + room.category + ")");
        System.out.println("Check-in: " + checkIn);
        System.out.println("Check-out: " + checkOut);
        System.out.println("Payment: " + paymentStatus);
    }
}

public class HotelReservationSystem {

    static List<Room> rooms = new ArrayList<>();
    static List<Reservation> reservations = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);
    static String fileName = "reservations.txt";

    public static void main(String[] args) {

        rooms.add(new Room(101, "Standard", 2000));
        rooms.add(new Room(102, "Standard", 2000));
        rooms.add(new Room(201, "Deluxe", 3500));
        rooms.add(new Room(202, "Deluxe", 3500));
        rooms.add(new Room(301, "Suite", 6000));

        loadReservations();

        while (true) {

            System.out.println("\n--- Hotel Reservation System ---");
            System.out.println("1. Search Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. View Reservations");
            System.out.println("5. Exit");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    searchRooms();
                    break;

                case 2:
                    bookRoom();
                    break;

                case 3:
                    cancelReservation();
                    break;

                case 4:
                    viewReservations();
                    break;

                case 5:
                    saveReservations();
                    System.out.println("Exiting...");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    static void searchRooms() {
        System.out.print("Enter room category (Standard/Deluxe/Suite): ");
        String category = sc.nextLine();

        for (Room r : rooms) {
            if (r.category.equalsIgnoreCase(category) && r.available) {
                r.displayRoom();
            }
        }
    }

    static void bookRoom() {

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Phone: ");
        String phone = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        Customer customer = new Customer(name, phone, email);

        System.out.print("Enter Room ID: ");
        int roomId = sc.nextInt();
        sc.nextLine();

        System.out.print("Check-in Date: ");
        String checkIn = sc.nextLine();

        System.out.print("Check-out Date: ");
        String checkOut = sc.nextLine();

        for (Room r : rooms) {
            if (r.roomId == roomId && r.available) {

                System.out.println("Processing payment of ₹" + r.price);
                System.out.println("Payment Successful!");

                r.available = false;

                int resId = reservations.size() + 1;

                Reservation res = new Reservation(resId, customer, r, checkIn, checkOut, "Paid");
                reservations.add(res);

                System.out.println("Room booked successfully!");
                res.displayReservation();

                return;
            }
        }

        System.out.println("Room not available.");
    }

    static void cancelReservation() {

        System.out.print("Enter Reservation ID: ");
        int id = sc.nextInt();

        Iterator<Reservation> iterator = reservations.iterator();

        while (iterator.hasNext()) {
            Reservation r = iterator.next();

            if (r.reservationId == id) {
                r.room.available = true;
                iterator.remove();
                System.out.println("Reservation cancelled.");
                return;
            }
        }

        System.out.println("Reservation not found.");
    }

    static void viewReservations() {

        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }

        for (Reservation r : reservations) {
            r.displayReservation();
        }
    }

    static void saveReservations() {

        try {
            PrintWriter pw = new PrintWriter(new FileWriter(fileName));

            for (Reservation r : reservations) {
                pw.println(r.reservationId + "," +
                        r.customer.name + "," +
                        r.room.roomId + "," +
                        r.room.category + "," +
                        r.checkIn + "," +
                        r.checkOut + "," +
                        r.paymentStatus);
            }

            pw.close();

        } catch (IOException e) {
            System.out.println("Error saving file.");
        }
    }

    static void loadReservations() {

        try {

            File file = new File(fileName);

            if (!file.exists())
                return;

            Scanner fileScanner = new Scanner(file);

            while (fileScanner.hasNextLine()) {

                String[] data = fileScanner.nextLine().split(",");

                int resId = Integer.parseInt(data[0]);
                String name = data[1];
                int roomId = Integer.parseInt(data[2]);
                String category = data[3];
                String checkIn = data[4];
                String checkOut = data[5];
                String payment = data[6];

                Customer customer = new Customer(name, "", "");

                for (Room r : rooms) {
                    if (r.roomId == roomId) {
                        r.available = false;
                        Reservation res = new Reservation(resId, customer, r, checkIn, checkOut, payment);
                        reservations.add(res);
                    }
                }
            }

            fileScanner.close();

        } catch (Exception e) {
            System.out.println("Error loading reservations.");
        }
    }
}
