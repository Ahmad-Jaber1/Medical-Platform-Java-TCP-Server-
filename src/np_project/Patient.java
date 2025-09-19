package np_project;
import java.io.*;
import java.net.Socket;
import java.util.*;
import java.net.*;


public class Patient {
    
    static Scanner scanner = new Scanner(System.in);
    Socket socket ;
    ObjectInputStream in ;
    ObjectOutputStream out ;
    
    public Patient(Socket socket, ObjectInputStream in, ObjectOutputStream out) {
        this.socket = socket;
        this.in = in;
        this.out = out;
    }
    
    private static void browseOnlineDoctors( ObjectInputStream in, ObjectOutputStream out , Socket socket) throws ClassNotFoundException {
        try {
            System.out.println("1. Show all online doctors");
            System.out.println("2. Show doctors of specific specialty");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            out.writeInt(choice);
            out.flush();
            
            
            if (choice == 2) {
                String[] specialties = {
            "Dermatology",
            "Cardiology",
            "Gynecology and Obstetrics",
            "Neurology",
            "Family Medicine",
            "Gastroenterology",
            "Ophthalmology",
            "Pediatrics",
            "Orthopedic",
            "Nephrology",
            "Hematology",
            "General Surgery",
            "Endocrinology",
            "Medical Laboratory Scientist (MLS)"
        };
                
                System.out.println("Choose a specialty by entering its number:");
            for (int i = 0; i < specialties.length; i++) {
                System.out.println(i+1 +". "+specialties[i]);
            }

            System.out.print("Enter your choice (1-" + specialties.length + "): ");
            int specialty = scanner.nextInt();
            scanner.nextLine();
            
            
                
                out.writeInt(specialty);
                out.flush();
            }
            //BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            //String doctorsList = reader.readLine();
            ArrayList<Doctor> OnlineDoctor = (ArrayList<Doctor>) in.readObject();
            System.out.println("Online doctors:");
            //System.out.println(doctorsList);
            for (Doctor doctor : OnlineDoctor) {
                System.out.println("------------------------------\n" +
                    "ID: " + doctor.ID +
                    "\nName: " + doctor.name +
                    "\nSpecialty: " + doctor.specialty +
                    "\n------------------------------\n");
            
            }
            System.out.print("Enter ID of the doctor you want to submit a ticket to or 0 to Exit: ");
            int doctorID = scanner.nextInt();
            scanner.nextLine();

            out.writeInt(doctorID);
            out.flush();
            if(doctorID !=  0)
            submitTicket(in, out, socket);
            
            return ; 

        } catch (IOException e) {
            System.out.println("Error: Failed to browse online doctors. Please try again.");
        }
    }

    private  static void submitTicket( ObjectInputStream in, ObjectOutputStream out , Socket socket) {
        try {
            System.out.print("Enter your name: ");
            String name = scanner.nextLine();
            System.out.print("Enter your age: ");
            int age = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Enter your question/consultation: ");
            String question = scanner.nextLine();

            out.writeUTF(name);
            out.writeInt(age);
            out.writeUTF(question);
            out.flush();

            //recive the ticket id created . 
            int ticketID = in.readInt();
            
            if (ticketID == 0 )
            {
                System.out.println("Sorry, the doctor has 5 patients waiting for him.");
            }
            else {
            

            // Set the socket timeout for 5 minutes (300,000 milliseconds).
            
            socket.setSoTimeout(5*60 *1000);
            boolean keepWaiting = true;
            while (keepWaiting) {
                try {
                    System.out.println("Waiting for the doctor's response...");
                     
                     
                    // Attempt to read the response from the server.
                    String response = in.readUTF();

                    if (response != null){
                    keepWaiting = false; 
                    
                        System.out.println(response);
                    }
                    
                } catch (SocketTimeoutException e) {
                    // Handle timeout and ask the user if they want to keep waiting.
                    System.out.println("No response from the doctor within 5 minutes.");

                    System.out.print("Do you want to continue waiting? \n1.Yes\n2.No ");
                    int userResponse = scanner.nextInt();
                    
                    //send to server 
                    out.writeInt(userResponse);
                    out.flush();

                    if (userResponse == 2) {
                        keepWaiting = false;
                        System.out.println("You chose to stop waiting. Exiting...");
                        
                        //delete the ticket
                    } else if (userResponse == 1) {
                        System.out.println("Continuing to wait for another 5 minutes...");
                        
                    } 
                }
            }
        }
    } catch (IOException e) {
        System.out.println("Error: " + e.getMessage());
    }
    }

    private  static void submitGeneralTicket( ObjectInputStream in, ObjectOutputStream out,Socket socket) {
        submitTicket( in, out , socket);
    }

    private static void exit(ObjectOutputStream out) {
        try {
            out.writeInt(3);
            out.flush();
            System.out.println("Connection closed.");
        } catch (IOException e) {
            System.out.println("Error: Failed to exit properly.");
        }
    }
    
    public void start() throws ClassNotFoundException, IOException {
        
        
            //Socket socket = new Socket("localhost", 5001);

            //ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            //ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());

            Scanner scanner = new Scanner(System.in);
            
            while (true) {
                System.out.println("1. Browse online doctors");
                System.out.println("2. Submit a general ticket");
                System.out.println("3. Exit");
                System.out.print("Enter your choice: ");
                int choice = scanner.nextInt();
                scanner.nextLine();
                
                out.writeInt(choice);
                out.flush();

                switch (choice) {
                    case 1:
                        browseOnlineDoctors(in, out , socket);
                        break;
                    case 2:
                        submitGeneralTicket(in, out , socket);
                        break;
                    case 3:
                        exit(out);
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        
    }

    
}
