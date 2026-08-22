package day3;

//package examples;

import java.util.*;

/*
 * EXAM-STYLE TASK:
 *
 * A weather station measures the temperature and needs to notify several
 * displays whenever a new reading comes in. Implement the Observer pattern:
 *
 *   - a Subject (WeatherStation) that keeps a list of observers and can
 *     register/unregister them and notify them of new data
 *   - an Observer interface with an update(...) method
 *   - at least two concrete observers that react differently to the same
 *     update (e.g. a PhoneDisplay that just prints the value, and an
 *     AlertDisplay that only prints a warning when the temperature is high)
 *
 * The key idea: the subject does NOT know the concrete type of its
 * observers, only the Observer interface -> new observers can be added
 * later without changing WeatherStation at all.
 */

/* ===================== 1. OBSERVER INTERFACE ===================== */

interface WeatherObserver {
    void update(double temperature);
}

/* ===================== 2. SUBJECT ===================== */

class WeatherStation {
    private final List<WeatherObserver> observers = new ArrayList<>();

    public void subscribe(WeatherObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(WeatherObserver observer) {
        observers.remove(observer);
    }

    // called whenever a new reading arrives -> pushes it to every subscriber
    public void setTemperature(double temperature) {
        System.out.println("\n[station] new reading: " + temperature + "C");
        for (WeatherObserver observer : observers) {
            observer.update(temperature);
        }
    }
}

/* ===================== 3. CONCRETE OBSERVERS ===================== */

class PhoneDisplay implements WeatherObserver {
    @Override
    public void update(double temperature) {
        System.out.println("[phone] current temperature: " + temperature + "C");
    }
}

class AlertDisplay implements WeatherObserver {
    private final double threshold;

    public AlertDisplay(double threshold) {
        this.threshold = threshold;
    }

    @Override
    public void update(double temperature) {
        if (temperature >= threshold) {
            System.out.println("[alert] WARNING: temperature reached " + temperature + "C");
        }
    }
}

/* ===================== MAIN: everything in action ===================== */

public class ObserverExample {
    public static void main(String[] args) {
        WeatherStation station = new WeatherStation();

        WeatherObserver phone = new PhoneDisplay();
        WeatherObserver alert = new AlertDisplay(30.0);

        station.subscribe(phone);
        station.subscribe(alert);

        station.setTemperature(22.5); // only the phone display prints
        station.setTemperature(31.0); // both react, alert also fires

        // observers can be removed at any time -> station keeps working with whoever is left
        station.unsubscribe(phone);
        station.setTemperature(35.0);
    }
}

