package io.github.jtrigoura.geometry.apps;

import java.awt.event.HierarchyEvent;
import javax.swing.JComponent;
import javax.swing.Timer;

/** Small Swing helpers. */
final class Windows {

    private Windows() {}

    /** Runs the timer only while the component is on screen. */
    static void runWhileVisible(JComponent component, Timer timer) {
        component.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (component.isShowing()) {
                    timer.start();
                } else {
                    timer.stop();
                }
            }
        });
    }
}
