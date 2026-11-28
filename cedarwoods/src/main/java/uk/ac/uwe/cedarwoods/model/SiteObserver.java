package uk.ac.uwe.cedarwoods.model;

/**
 * Observer pattern: anything that shows site data (the GUI table, the area
 * statistics) registers here and is told whenever an accommodation changes,
 * so check-in, check-out and status updates refresh every view automatically.
 */
@FunctionalInterface
public interface SiteObserver {
    void accommodationChanged(Area area, Accommodation accommodation);
}
