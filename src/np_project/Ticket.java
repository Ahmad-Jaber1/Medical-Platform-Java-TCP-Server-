
package np_project;

import java.io.Serializable;

class Ticket implements Serializable {
    static int counter = 0;
    int ID;
    String name;
    int age;
    String question;

    public Ticket(String name, int age, String question) {
        this.ID = ++counter;
        this.name = name;
        this.age = age;
        this.question = question;
    }
}