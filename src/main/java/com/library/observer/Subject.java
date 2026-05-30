package com.library.observer;

/**
 * Subject side of the Observer pattern. A subject keeps a list of observers
 * and notifies them when its state changes.
 */
public interface Subject {
    void addObserver(Observer observer);

    void removeObserver(Observer observer);

    void notifyObservers();
}
