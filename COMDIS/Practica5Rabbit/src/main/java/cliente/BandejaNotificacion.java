// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package cliente;

import java.awt.*;
import java.awt.image.BufferedImage;

public class BandejaNotificacion {
    private TrayIcon trayIcon;
    private boolean ready;

    public BandejaNotificacion() {
        ready = SystemTray.isSupported();
        if (!ready) return;

        try {
            SystemTray tray = SystemTray.getSystemTray();
            Image icon = buildIcon();
            trayIcon = new TrayIcon(icon, "Alertas Financieras");
            trayIcon.setImageAutoSize(true);
            tray.add(trayIcon);
        } catch (Exception e) {
            ready = false;
            e.printStackTrace();
        }
    }

    public void notify(String title, String message) {
        if (ready && trayIcon != null) {
            try {
                trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
                return;
            } catch (Exception ignore) {
            }
        }
        Toolkit.getDefaultToolkit().beep();
    }

    private Image buildIcon() {
        int size = 16;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0x1F6FEB));
        g.fillOval(0, 0, size - 1, size - 1);
        g.setColor(Color.WHITE);
        g.drawString("A", 4, 12);
        g.dispose();
        return img;
    }
}
