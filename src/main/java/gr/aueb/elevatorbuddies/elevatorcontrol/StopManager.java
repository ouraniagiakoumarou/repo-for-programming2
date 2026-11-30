package gr.aueb.elevatorbuddies.elevatorcontrol;

import java.util.ArrayList;
import java.util.List;

/**
 * Η κλάση StopManager κρατάει τις στάσεις (όροφους) που πρέπει να εξυπηρετήσει 
 * ένας ανελκυστήρας και λέει στον ElevatorSimulator ποια είναι η επόμενη.
 *
 * Οι μέθοδοι είναι synchronized γιατί ο ElevatorController (REST) θα προσθέτει
 * στάσεις, ενώ ο ElevatorSimulator θα τις διαβάζει από άλλο thread. 
 */
public class StopManager {
    private final Elevator elevator; //για να γνωρίζουν σε ποιον όροφο είναι, προς τα πού πάει και ποια είναι τα όρια τπυ κτηρίου
    private final List<Integer>stops = new ArrayList<>(); //στάσεις που περιμένουν
    private final int minFloor;
    private final int maxFloor;

    public StopManager(Elevator elevator, int minFloor, int maxFloor) {
        this.elevator = elevator;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
    }

    //Προστίθεται μια στάση. Επιστρέφει true αν προστέθηκε,
    // false αν ο όροφος είναι εκτός ορίων ή υπάρχει ήδη στη λίστα.
    public synchronized boolean addStop(int floor) {
        if (floor < minFloor || floor > maxFloor) {
            return false;
        }
        if (stops.contains(floor)) {
            return false;
        }
        stops.add(floor);
        return true;
    }

    //Επιστρέφει true αν υπάρχουν στάσεις που περιμένουν
    public synchronized boolean hasPendingStops() {
        return !stops.isEmpty();
    }

    // Επιστρέφει την επόμενη στάση ή null αν δεν υπάρχει καμία
    // Κανόνας: αν ο ανελκυστήρας έχει ξεκινήσει να πηγαίνει προς τα πάνω συνεχίζει προς τα πάνω
    // (στη χαμηλότερη στάση που είναι πάνω ή στον ίδιο όροφο).
    // Αν πηγαίνει κάτω, συνεχίζει να πηγαίνει προς τα κάτω. Αν δεν υπάρχει στάση προς
    // την κατεύθυνση του ή δεν κινείται, πηγαίνει στην πλησιέστερη στάση.
    public synchronized Integer getNextStop() {
        if (stops.isEmpty()) {
            return null;
        }

        int current = elevator.getCurrentFloor();
        Elevator.Direction direction = elevator.getDirection();
        Integer best = null;

        if (direction == Elevator.Direction.UP) {
            for (int stop : stops) {
                if (stop >= current && (best == null || stop < best)) {
                    best = stop;
                }
            }
        } else if (direction == Elevator.Direction.DOWN) {
            for (int stop : stops) {
                if (stop <= current && (best == null || stop > best)) {
                    best = stop;
                }
            }
        }

        // Αν δεν βρέθηκε στάση προς την κατεύθυνση, παίρνουμε την πλησιέστερη
        if (best == null) {
            for (int stop : stops) {
                if (best == null || Math.abs(stop - current) < Math.abs(best - current)) {
                    best = stop;
                }
            }
        }
        return  best;
    }

    // Σβήνει μια στάση που εξυπηρετήθηκε
    public synchronized void completeStop(int floor) {
        // Integer.valueOf: αλλιώς η remove(int) απλά θα έσβηνε τη θέση στη λίστα και όχι τον όροφο
        stops.remove(Integer.valueOf(floor));
    }

    // Επιστρέφει αντίγραφο της λίστας (π.χ. για να τη δείξει ο controller στο Central System)
    public synchronized List<Integer>getStops() {
        return new ArrayList<>(stops);
    }
}


 