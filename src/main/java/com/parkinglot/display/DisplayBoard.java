package com.parkinglot.display;

import com.parkinglot.model.SpotType;

import java.util.Map;

/**
 * Display board that shows real-time availability of parking spots.
 * Implements the Observer pattern -- notified whenever availability changes.
 */
public class DisplayBoard implements ParkingObserver {

    private final String boardName;

    public DisplayBoard(String boardName) {
        this.boardName = boardName;
    }

    @Override
    public void update(Map<SpotType, Integer> availability) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n+-------------------------------------+\n");
        sb.append(String.format("|  [i] %-32s|%n", boardName));
        sb.append("+-------------------------------------+\n");
        for (Map.Entry<SpotType, Integer> entry : availability.entrySet()) {
            sb.append(String.format("|  %-12s : %-4d spots available |%n", entry.getKey(), entry.getValue()));
        }
        sb.append("+-------------------------------------+");
        System.out.println(sb);
    }
}
