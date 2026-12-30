package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.ui.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Base class for every MDI child window (JInternalFrame).
 * Provides consistent size, title, and closable/maximizable/resizable behavior.
 */
public abstract class BaseInternalFrame extends JInternalFrame {

    protected BaseInternalFrame(String title, int width, int height) {
        super(title, true, true, true, true);
        setSize(width, height);
        setMinimumSize(new Dimension(520, 340));
        getContentPane().setBackground(Theme.BG_PANEL);
        setDefaultCloseOperation(JInternalFrame.DISPOSE_ON_CLOSE);
    }

    /** Optional hook called when the user clicks "Refresh from MySQL" in the main MDI menu. */
    public void refreshData() {}
}
