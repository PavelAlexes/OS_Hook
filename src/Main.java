

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;

import java.awt.*;

public class Main implements NativeKeyListener {

    private Robot robot;
    private int count;
    private int flag = 1;

    // Размеры экрана
    private int screenWidth;
    private int screenHeight;

    // Зона разрешённого движения
    private double zoneMinX, zoneMaxX, zoneMinY, zoneMaxY;

    // Скорости
    private static final int SPEED_NORMAL = 10;
    private static final int SPEED_FAST = 30;
    private static final int SPEED_SLOW = 3;

    private boolean controlEnabled = true;

    public Main() {
        try {
            robot = new Robot();
        } catch (AWTException e) {
            throw new RuntimeException("Robot creation failed", e);
        }

        Dimension size = Toolkit.getDefaultToolkit().getScreenSize();
        screenWidth = size.width;
        screenHeight = size.height;

        // Центральная зона = 50%
        int zoneWidth = screenWidth / 2;
        int zoneHeight = screenHeight / 2;

        zoneMinX = (screenWidth - zoneWidth) / 2;
        zoneMaxX = zoneMinX + zoneWidth;
        zoneMinY = (screenHeight - zoneHeight) / 2;
        zoneMaxY = zoneMinY + zoneHeight;

        teleportToCenter();
    }

    public static void main(String[] args) {
        try {
            GlobalScreen.registerNativeHook();
        } catch (NativeHookException e) {
            throw new RuntimeException(e);
        }

        GlobalScreen.addNativeKeyListener(new Main());
    }

    // --- Управление ---

    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {
        int code = e.getKeyCode();


        switch (code) {
            case NativeKeyEvent.VC_ESCAPE:
                shutdown();
                return;

            case NativeKeyEvent.VC_P:
                controlEnabled = !controlEnabled;
                System.out.println("Control: " + (controlEnabled ? "ON" : "OFF"));
                return;

            case NativeKeyEvent.VC_SPACE:
                teleportToCenter();
                System.out.println("→ Центр");
                return;

            case NativeKeyEvent.VC_S:
                System.out.println("Количество нажатий = " + count);
                return;

            case NativeKeyEvent.VC_Z:
                System.out.println();
                if(flag == 0){
                    // Центральная зона = 50%
                    teleportToCenter();
                    int zoneWidth = screenWidth / 2;
                    int zoneHeight = screenHeight / 2;

                    zoneMinX = (screenWidth - zoneWidth) / 2;
                    zoneMaxX = zoneMinX + zoneWidth;
                    zoneMinY = (screenHeight - zoneHeight) / 2;
                    zoneMaxY = zoneMinY + zoneHeight;
                    System.out.println("Зона 50%");
                    System.out.println();
                    flag++;
                }else if(flag == 1){
                    // Центральная зона = 75%
                    teleportToCenter();
                    double zoneWidth = screenWidth / 1.5;
                    double zoneHeight = screenHeight / 1.5;

                    zoneMinX = (screenWidth - zoneWidth) / 2;
                    zoneMaxX = zoneMinX + zoneWidth;
                    zoneMinY = (screenHeight - zoneHeight) / 2;
                    zoneMaxY = zoneMinY + zoneHeight;
                    System.out.println("Зона 75%");
                    System.out.println();
                    flag++;
                }else if(flag == 2){
                    // Центральная зона = 25%
                    teleportToCenter();
                    int zoneWidth = screenWidth / 4;
                    int zoneHeight = screenHeight / 4;

                    zoneMinX = (screenWidth - zoneWidth) / 2;
                    zoneMaxX = zoneMinX + zoneWidth;
                    zoneMinY = (screenHeight - zoneHeight) / 2;
                    zoneMaxY = zoneMinY + zoneHeight;
                    System.out.println("Зона 25%");
                    flag = 0;
                    System.out.println();
                }
            return;
        }

        if (!controlEnabled) return;

        int speed = SPEED_NORMAL;
        boolean shift = (e.getModifiers() & NativeKeyEvent.SHIFT_MASK) != 0;
        boolean ctrl = (e.getModifiers() & NativeKeyEvent.CTRL_MASK) != 0;

        if (shift) speed = SPEED_FAST;
        if (ctrl) speed = SPEED_SLOW;

        switch (code) {
            case NativeKeyEvent.VC_UP:
                moveCursor(0, -speed);
                count++;
                break;
            case NativeKeyEvent.VC_DOWN:
                moveCursor(0, speed);
                count++;
                break;
            case NativeKeyEvent.VC_LEFT:
                moveCursor(-speed, 0);
                count++;
                break;
            case NativeKeyEvent.VC_RIGHT:
                moveCursor(speed, 0);
                count++;
                break;
        }
    }

    @Override public void nativeKeyReleased(NativeKeyEvent e) {}
    @Override public void nativeKeyTyped(NativeKeyEvent e) {}

    // --- Движение ---

    private void moveCursor(int dx, int dy) {
        Point p = MouseInfo.getPointerInfo().getLocation();
        double x = Math.max(zoneMinX, Math.min(p.x - dx, zoneMaxX));
        double y = Math.max(zoneMinY, Math.min(p.y - dy, zoneMaxY));
        robot.mouseMove((int)x, (int) y);
    }

    private void teleportToCenter() {
        double cx = (zoneMinX + zoneMaxX) / 2;
        double cy = (zoneMinY + zoneMaxY) / 2;
        robot.mouseMove((int)cx, (int)cy);
    }

    private void shutdown() {
        try {
            GlobalScreen.unregisterNativeHook();
        } catch (NativeHookException ignored) {}
        System.exit(0);
    }
}

