package np_project;

import java.io.*;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Scanner;



public class Client {

    Scanner input = new Scanner(System.in);

    // Method to display the welcome menu and send the choice to the server
    int Welcome(ObjectOutputStream dout) {
        System.out.println("Welcome To Medical Platform \n\nYou Are? \n 1.Doctor\n 2.Patient\n\n");
        int choice = input.nextInt();
        input.nextLine(); // Consume newline

        try {
            // Send the choice to the server
            dout.writeInt(choice);
            dout.flush();
        } catch (IOException ex) {
            ex.printStackTrace(); // Handle any errors
        }
        return choice;
    }

    // Method to handle the registration process
    void Register(ObjectOutputStream dout, ObjectInputStream din, Socket socket) {
        System.out.println("Enter Your Name:");
        String name = input.nextLine();
        System.out.println("Enter Your Username:");
        String username = input.nextLine();
        System.out.println("Enter Your Password:");
        String password = input.nextLine();

        try {
            // Send registration details to the server
            dout.writeUTF(name);
            dout.writeUTF(username);
            dout.writeUTF(password);
            dout.flush();
        } catch (IOException ex) {
            ex.printStackTrace(); // Handle any errors
        }

        System.out.println("Waiting for server approval...");

        try {
            // Check if the registration is accepted
            boolean accept = din.readBoolean();
            if (accept) {
                System.out.println("Enter Your Experience:");
                int years = input.nextInt();
                input.nextLine(); // Consume newline
                System.out.println("Enter Your Specialty:");
                String specialty = input.nextLine();

                // Send additional details to the server
                dout.writeInt(years);
                dout.writeUTF(specialty);
                dout.flush();
            } else {
                System.out.println("The server rejected your request.");
            }
        } catch (IOException ex) {
            ex.printStackTrace(); // Handle any errors
        }
    }

    // Method to handle the login process
    Doctor Login(ObjectOutputStream dout, ObjectInputStream din) {
        Doctor doctor = null;
        System.out.println("Enter username and password:");
        String username = input.nextLine();
        String password = input.nextLine();

        try {
            // Send login details to the server
            dout.writeUTF(username);
            dout.writeUTF(password);
            dout.flush();

            // Check if login is successful
            if (din.readBoolean()) {
                doctor = (Doctor) din.readObject(); // Receive the Doctor object
            } else {
                System.out.println("No user with the entered name, or wrong password.");
            }
        } catch (IOException | ClassNotFoundException ex) {
            ex.printStackTrace(); // Handle any errors
        }
        return doctor;
    }

    // Method to display the doctor's main menu
    int DoctorMenu() {
        System.out.println("Doctor’s main menu\n " +
                "1.Browse my tickets\n " +
                "2.Browse general tickets\n " +
                "3.Next ticket\n " +
                "4.Log-off");

        int choice = input.nextInt();
        input.nextLine(); // Consume newline
        return choice;
    }

    // Method to print the list of tickets
    public void PrintTicketsList(ArrayList<Ticket> TicketsList) {
        for (Ticket ticket : TicketsList) {
            System.out.println("------------------------------\n" +
                    "ID: " + ticket.ID +
                    "\nName: " + ticket.name +
                    "\nAge: " + ticket.age +
                    "\nQuestion: " + ticket.question +
                    "\n------------------------------");
        }
    }
    
    public void browseTickets(ObjectOutputStream dout, ObjectInputStream din, Doctor doctor , int choice ) throws IOException, ClassNotFoundException {
        
        do {
            ArrayList<Ticket> tickets = (ArrayList<Ticket>) din.readObject();
            PrintTicketsList(tickets);

            System.out.println("Please Enter ID ticket to respond to it, or 0 to Exit");
            int id = input.nextInt();
            input.nextLine(); // Consume newline

            dout.writeInt(id);
            dout.flush();

            if (id == 0) break; // Exit loop if ID is 0

            // Send response for the ticket
            System.out.println("Doctor " + doctor.name + "\n Please enter your response:");
            String response = input.nextLine();
            dout.writeUTF(response);
            dout.writeInt(choice);
            dout.flush();
            
            
        } while (true);
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        
        Socket socket = new Socket(InetAddress.getLoopbackAddress(), 5001); // Connect to the server
        Scanner input = new Scanner(System.in);
        Client client = new Client();

        // Set up input and output streams
        ObjectOutputStream dout = new ObjectOutputStream(socket.getOutputStream());
        ObjectInputStream din = new ObjectInputStream(socket.getInputStream());

        // Display the welcome menu and get the user choice
        int choice = client.Welcome(dout);

        if (choice == 1) { // If the user is a doctor
            Doctor doctor = null;
            for (;;) {
                if (doctor == null) {
                    System.out.println("Want to?\n 1.Register\n 2.Log in");
                    choice = input.nextInt();
                    input.nextLine(); // Consume newline

                    // Send the choice to the server
                    dout.writeInt(choice);
                    dout.flush();
                } else {
                    System.out.println("Welcome Doctor " + doctor.name);
                    choice = client.DoctorMenu() + 2; // Adjust menu choice

                    dout.writeInt(choice);
                    dout.flush();
                }

                switch (choice) {
                    case 1: // Register
                        client.Register(dout, din, socket);
                        break;

                    case 2: // Log in
                        doctor = client.Login(dout, din);
                        break;

                    case 3: // Browse my tickets
                        for (;;) {
                            doctor = (Doctor) din.readObject(); // Receive updated doctor object
                            doctor.PrintTicketList();

                            System.out.println("Please Enter ID ticket to respond to it, or 0 to Exit");
                            int id = input.nextInt();
                            input.nextLine(); // Consume newline

                            dout.writeInt(id);
                            dout.flush();

                            if (id == 0) break; // Exit loop if ID is 0

                            // Send response for the ticket
                            System.out.println("Doctor " + doctor.name + "\n Please enter your response:");
                            String response = input.nextLine();
                            dout.writeUTF(response);
                            dout.flush();
                            dout.writeInt(choice);
                            dout.flush();
                        }
                        break; 

                    case 4: // Browse general tickets
                        client.browseTickets(dout, din, doctor,choice);
                        break; 

                    case 5: // Next ticket
                        doctor = (Doctor) din.readObject(); // Receive updated doctor object
                        Ticket ticket = doctor.DoctorTicket.poll(); // Get the next ticket

                        if (ticket == null) {
                            dout.writeInt(0);
                            dout.flush();
                            System.out.println("There is no patient waiting for you.");
                            break;
                        } else {
                            dout.writeInt(ticket.ID);
                            dout.flush();
                        }

                        System.out.println("------------------------------\n" +
                                "ID: " + ticket.ID +
                                "\nName: " + ticket.name +
                                "\nAge: " + ticket.age +
                                "\nQuestion: " + ticket.question +
                                "\n------------------------------");

                        // Send response for the ticket
                        System.out.println("\nDoctor " + doctor.name + "\n Please enter your response:");
                        String response = input.nextLine();
                        dout.writeUTF(response);
                        dout.flush();
                        break;

                    case 6: // Log-off
                        dout.writeUTF(doctor.username);
                        dout.flush();
                        
                        doctor = null; // Reset doctor object
                        
                }
            }
        } else if (choice == 2) { // If the user is a patient
            // Patient code goes here
            Patient patient = new Patient(socket , din , dout);
            patient.start();
            
            
        }
    }
}
