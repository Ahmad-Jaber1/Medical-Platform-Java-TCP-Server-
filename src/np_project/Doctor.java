
package np_project;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.Queue;

class Doctor implements Serializable {
    static int counter = 0;
    int ID;
    String name;
    String username;
    String password;
    String specialty;
    int yearsOfExperience;
    Queue<Ticket> DoctorTicket = new LinkedList<>();
    boolean isLogin = false;

    public Doctor(String name, String username, String password, 
                  String specialty, int yearsOfExperience) {
        this.ID = ++counter ; 
        this.name = name;
        this.username = username;
        this.password = password;
        this.specialty = specialty;
        this.yearsOfExperience = yearsOfExperience;
    }

    // Print the list of doctor's tickets
    public void PrintTicketList() {
        for (Ticket ticket : DoctorTicket) {
            System.out.println("ID: " + ticket.ID +
                               "\nName: " + ticket.name +
                               "\nAge: " + ticket.age +
                               "\nQuestion: " + ticket.question +
                               "\n------------------------------");
        }
    }
}
