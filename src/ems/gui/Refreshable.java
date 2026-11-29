package ems.gui;

/** A screen whose data must be current whenever it becomes visible. */
public interface Refreshable {

    void refresh();
}
