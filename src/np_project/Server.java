package np_project;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;


 



public class Server {
    Scanner input = new Scanner(System.in);
    
    ArrayList<Doctor> Doctors = new ArrayList<>();
    HashMap<String, Doctor> DoctorsLoginInfo = new HashMap<>();
    HashMap<Integer, Doctor> IdDoctor = new HashMap<>();
    ArrayList<Doctor> OnlineDoctors = new ArrayList<>();
    ArrayList<Ticket> GeneralTickets = new ArrayList<>();
    //IdTicket
    HashMap<Integer, String> Responses = new HashMap<>();
    HashMap<Integer, Ticket> IdTicket = new HashMap<>();
    
    // Method to accept or reject doctor registration
    boolean AcceptRegister(String name, String username, String password) {
        System.out.println("A doctor is trying to register, \nName: " + name +
                           "\nUsername: " + username + "\nPassword: " + password +
                           "\nDo you want to allow them to continue registering?\n1. YES\n2. NO");
        
        int choice = input.nextInt();
        input.nextLine();  // Consume newline

        return choice == 1;
    }

    // Method to add a new doctor to the system
    //for testing
    synchronized void AddNewDoctor(String name, String username, String password, String specialty, int yearsOfExperience) {
        Doctor doctor = new Doctor(name, username, password, specialty, yearsOfExperience);
        Doctors.add(doctor);
        DoctorsLoginInfo.put(username, doctor);
        IdDoctor.put(doctor.ID , doctor);
    }

    // Method to handle doctor login, returns the Doctor if successful, else returns null
    synchronized Doctor Login(String username, String password) {
        Doctor doctor = DoctorsLoginInfo.get(username);
        if (doctor != null && doctor.password.equals(password)) {
            doctor.isLogin = true;
            OnlineDoctors.add(doctor);
            return doctor;
        }
        return null;
    }

    // Method to log off a doctor, removing them from the online list and clearing their tickets
    synchronized void Logoff(Doctor doctor) {
        
        OnlineDoctors.remove(doctor);
        
        doctor.isLogin = false;
        
        // Notify patients that the doctor has logged off
        for (Ticket ticket : doctor.DoctorTicket) {
            String response = "Sorry, doctor " + doctor.name + " left before answering you!";
            Responses.put(ticket.ID, response);
        }
    }

    // Method to add a general ticket to the system, returns ID of ticket 
    synchronized int AddGeneralTicket(String name, int age, String question) {
        Ticket ticket = new Ticket(name, age, question);
        GeneralTickets.add(ticket);
        IdTicket.put(ticket.ID, ticket);
        
        return ticket.ID;
    }

    // Method to add a specific ticket to a doctor's queue, returns the ticket id , 0 if the doctor already has 5 tickets
    synchronized int AddSpecificTicket(String name, int age, String question, Doctor doctor) {
        if (doctor.DoctorTicket.size() < 5) {
            Ticket ticket = new Ticket(name, age, question);
            doctor.DoctorTicket.add(ticket);
            
            synchronized(IdTicket){
            IdTicket.put(ticket.ID, ticket);
            }
            return ticket.ID;
        }
        return 0;
    }
    
    ArrayList<Doctor> OnlineDoctorsSpecificSpecialty(int specialty){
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
        
        ArrayList<Doctor> OnlineDoctorsSpecificSpecialty = new ArrayList<>();
        
        synchronized(OnlineDoctors){
        for(Doctor doctor : OnlineDoctors){
            if(doctor.specialty.equals(specialties[specialty - 1 ])){
                OnlineDoctorsSpecificSpecialty.add(doctor);
            }
        }}
        
        return OnlineDoctorsSpecificSpecialty ;
        
    }

    // Main server method to handle client connections
    public static void main(String args[]) {
        Server server = new Server();
        
        server.AddNewDoctor("ahmad", "ahmad", "ahmad", "ahmad", 2);
        
        try {
            ServerSocket socket = new ServerSocket(5001);

            while (true) {
            Socket nextClient = socket.accept();
            new Thread(new ClientHandler(nextClient, server)).start();
    }
        } catch (IOException ex) {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    // Method to handle doctor-specific actions
      void handleDoctor(ObjectInputStream din, ObjectOutputStream dout, Server server) throws IOException {
        Doctor doctor = null;

        while (true) {
            int choice = din.readInt(); // Doctor's action choice

            switch (choice) {
                case 1: // Register
                    registerDoctor(din, dout, server);
                    break;
                case 2: // Login
                    doctor = loginDoctor(din, dout, server);
                    break;
                case 3: // Browse my tickets
                    browseMyTickets(din, dout, server, doctor);
                    break;
                case 4: // Browse general tickets
                    browseGeneralTickets(din, dout, server, doctor);
                    break;
                case 5: // Next ticket
                    nextTicket(din, dout, server, doctor);
                    break;
                case 6: // Log off
                    server.Logoff(doctor);
                    doctor = null; // Reset doctor object
                    
            }
        }
    }

    // Method to handle patient-specific actions (if any)
      void handlePatient(ObjectInputStream din, ObjectOutputStream dout, Server server ,Socket nextClient) throws IOException {
        // Implement patient-related logic here
        
        while(true){
            
            
            int choice = din.readInt();
            
            switch(choice){
                //1. Browse online doctors
                case 1:
                    browseOnlineDoctors(din, dout, server);
                    break; 
                    
                    //Submit a general ticket
                case 2:
                    
                    SubmitGeneralTicket(din, dout, server);
                    break;
                case 3:
                    din.close();
                    dout.close();
                    nextClient.close();
                     
            }
            if(choice == 3 )
                break;
            
        }
    }

    // Helper methods for doctor actions
    private static void registerDoctor(ObjectInputStream din, ObjectOutputStream dout, Server server) throws IOException {
        String name = din.readUTF();
        String username = din.readUTF();
        String password = din.readUTF();
        boolean isAccept = server.AcceptRegister(name, username, password);

        dout.writeBoolean(isAccept);
        dout.flush();

        if (isAccept) {
            int experience = din.readInt();
            String specialty = din.readUTF();
            server.AddNewDoctor(name, username, password, specialty, experience);
        }
    }

    private static Doctor loginDoctor(ObjectInputStream din, ObjectOutputStream dout, Server server) throws IOException {
        String username = din.readUTF();
        String password = din.readUTF();
        Doctor doctor = server.Login(username, password);

        if (doctor == null) {
            dout.writeBoolean(false);
            dout.flush();
        } else {
            dout.writeBoolean(true);
            dout.reset();
            dout.writeObject(doctor);
            dout.flush();
        }
        return doctor;
    }

    private static void browseMyTickets(ObjectInputStream din, ObjectOutputStream dout, Server server, Doctor doctor) throws IOException {
        dout.reset();
        dout.writeObject(doctor);
        dout.flush();

        //ID ticket
        int id = din.readInt();
        if (id != 0) {
            String response = "Doctor's Name: " + doctor.name + "\nSpecialty: " + doctor.specialty + "\nResponse: " + din.readUTF();
            synchronized(server){
            server.Responses.put(id, response);

            // Remove ticket from doctor's ticket list
            Ticket removeTicket = server.IdTicket.get(id);
            doctor.DoctorTicket.remove(removeTicket);
            }
        }
    }

    private synchronized static void browseGeneralTickets(ObjectInputStream din, ObjectOutputStream dout, Server server, Doctor doctor) throws IOException {
        dout.reset();
        dout.writeObject(server.GeneralTickets);
        dout.flush();

        
        int id = din.readInt();
        if (id != 0) {
            String response = "Doctor's Name: " + doctor.name + "\nSpecialty: " + doctor.specialty + "\nResponse: " + din.readUTF();
            synchronized(server){
            server.Responses.put(id, response);

            // Remove ticket from the general tickets list
            Ticket removeTicket = server.IdTicket.get(id);
            server.GeneralTickets.remove(removeTicket);
        }}
    }

    private static void nextTicket(ObjectInputStream din, ObjectOutputStream dout, Server server, Doctor doctor) throws IOException {
        dout.reset();
        dout.writeObject(doctor);
        dout.flush();

        int id = din.readInt();
        if (id != 0) {
            
            String response = "Doctor's Name: " + doctor.name + "\nSpecialty: " + doctor.specialty + "\nResponse: " + din.readUTF();
            synchronized(server){
            server.Responses.put(id, response);

            // Remove ticket from doctor's ticket list
            Ticket removeTicket = server.IdTicket.get(id);
            doctor.DoctorTicket.remove(removeTicket);
            }
        }
    }
    
    
    
    private static void  browseOnlineDoctors (ObjectInputStream din, ObjectOutputStream dout , Server server) throws IOException{
        
        
        int choice = din.readInt(); //online or specific doctors 
        
        ArrayList<Doctor> OnlineDoctor = null; 
        //Online doctors 
        if(choice == 1){
            synchronized(server){
            OnlineDoctor = server.OnlineDoctors ;
            }
        }
        // Doctors with specific specialty
        else if(choice == 2){
            int specialty = din.readInt();
            
             OnlineDoctor =server.OnlineDoctorsSpecificSpecialty(specialty);
            
        }
        
        
            dout.reset();
            dout.writeObject(OnlineDoctor);
            dout.flush();
        
        int doctorID = din.readInt();
        if (doctorID == 0 )
            return ;
        
            Doctor doctor = server.IdDoctor.get(doctorID);
        
            String name = din.readUTF();
            int age = din.readInt();
            String question = din.readUTF();
            
            int ticketID = server.AddSpecificTicket(name, choice, question, doctor);
            
            dout.writeInt(ticketID);
            dout.flush();
        
            
            if(ticketID != 0 ){
                //loop check the response if recive , and send it to patient 
                String response = null ;
                long startTime = System.currentTimeMillis();
                boolean keepWaiting = true;
                
                while(response == null && keepWaiting){
                    
                     
                     response  = server.Responses.get(ticketID);
                     
                     long currentTime = System.currentTimeMillis();
                    if (response == null && currentTime - startTime >= 5*60  * 1000) {
                    

                    int PatientChoice = din.readInt();

                        
                    if(PatientChoice == 2){
                     keepWaiting =false ; 
                     doctor.DoctorTicket.remove(server.IdTicket.get(ticketID));
                     return ; 
                       
                }

                    // Reset start time for the next 5-minute interval
                    startTime = System.currentTimeMillis();
                }
                
                
            }
                //send the respone
                
                dout.reset();
                dout.writeUTF(response);
                dout.flush();
    }
    }
    
    
    
    private static void SubmitGeneralTicket(ObjectInputStream din, ObjectOutputStream dout , Server server) throws IOException{
        
        
        String name = din.readUTF();
        int age = din.readInt();
        String question = din.readUTF();
        
        int ticketID  = server.AddGeneralTicket(name, age, question);
        dout.writeInt(ticketID);
            dout.flush();
            
            if(ticketID != 0 ){
                //loop check the response if recive , and send it to patient 
                String response = null ;
                long startTime = System.currentTimeMillis();
                boolean keepWaiting = true;
                while(response == null && keepWaiting){
                    
                     
                     response  = server.Responses.get(ticketID);
                     
                     long currentTime = System.currentTimeMillis();
                    if (response == null && currentTime - startTime >= 5 * 60 * 1000) {
                    
                    int PatientChoice = din.readInt();

                    
                    if(PatientChoice == 2){
                     keepWaiting =false ; 
                     server.GeneralTickets.remove(server.IdTicket.get(ticketID));
                     return ; 
                       
                }

                    // Reset start time for the next 5-minute interval
                    startTime = System.currentTimeMillis();
                }
                
                
            }
                
                //send the respone
                dout.reset();
                dout.writeUTF(response);
                dout.flush();
    }
    }
    
}