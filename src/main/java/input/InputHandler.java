package input;

import render.Camera;
import render.math.Vector3f;
import util.Raycast;
import world.Block;
import world.World;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

public class InputHandler implements KeyListener, MouseListener, MouseMotionListener {
    private Camera camera;
    private World world;

    // 按键状态
    private boolean w, a, s, d;
    private boolean space, shift;


    public Raycast.RayResult currentHit = null;
    private float mouseSensitivityY = 0.0005f; // 降低了原来的3/4

    private float moveSpeed = 0.15f;

    private boolean isMouseLocked = false;
    private Component context;
    private Robot robot;
    private int centerX, centerY;
    // 低Y轴(Pitch)，符合人眼对垂直运动更敏感的习惯
    private float mouseSensitivityX = 0.0010f; // 降低了一半

    public InputHandler(Camera camera, World world) {
        this.camera = camera;
        this.world = world;
        try {
            this.robot = new Robot();
        } catch (AWTException e) {
            e.printStackTrace();
        }
    }

    public void initMouseLock(Component component) {
        this.context = component;
        if (component.isShowing()) {
            updateCenterPoint();
            setMouseLocked(true);
        }
    }

    private void updateCenterPoint() {
        if (context == null) return;
        Point loc = context.getLocationOnScreen();
        centerX = loc.x + context.getWidth() / 2;
        centerY = loc.y + context.getHeight() / 2;
    }

    private void setMouseLocked(boolean locked) {
        this.isMouseLocked = locked;
        if (locked) {
            Toolkit toolkit = Toolkit.getDefaultToolkit();
            BufferedImage cursorImg = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            Cursor blankCursor = toolkit.createCustomCursor(cursorImg, new Point(0, 0), "blank cursor");
            context.setCursor(blankCursor);
            centerMouse();
        } else {
            context.setCursor(Cursor.getDefaultCursor());
        }
    }

    private void centerMouse() {
        if (context == null || !context.isShowing()) return;
        robot.mouseMove(centerX, centerY);
    }

    public void update() {
        float dx = 0;
        float dz = 0;
        float dy = 0;

        currentHit = Raycast.cast(camera, world);

        // 获取当前 Yaw
        float yaw = camera.getRotation().y;

        //-sin(yaw) 反转X轴分量以适配摄像机矩阵

        float sin = (float) Math.sin(yaw);
        float cos = (float) Math.cos(yaw);

        // 前方(Forward)计算
        // 0度(Z轴)取决于 cos
        // 90度(X轴)取决于 sin
        Vector3f dir = camera.getDirection();

        // 投影到地面进行移动计算 (忽略 Y 轴分量并归一化)
        float xVal = dir.x;
        float zVal = dir.z;
        float len = (float) Math.sqrt(xVal * xVal + zVal * zVal);

        if (len > 0) {
            xVal /= len; // 归一化后的 forward X
            zVal /= len; // 归一化后的 forward Z
        }

        float forwardX = xVal;
        float forwardZ = zVal;

        // 计算右向向量 (Z, -X) 也就是旋转90度
        float rightX = -zVal;
        float rightZ = xVal;


        // 这里的 WASD 逻辑本身不需要变，只需要上面算出的基准向量是对的
        if (w) {
            dx += forwardX * moveSpeed;
            dz += forwardZ * moveSpeed;
        }
        if (s) {
            dx -= forwardX * moveSpeed;
            dz -= forwardZ * moveSpeed;
        }

        if (d) {
            dx += rightX * moveSpeed;
            dz += rightZ * moveSpeed;
        }
        if (a) {
            dx -= rightX * moveSpeed;
            dz -= rightZ * moveSpeed;
        }

        if (space) dy += moveSpeed;
        if (shift) dy -= moveSpeed;

        if (dx != 0 || dy != 0 || dz != 0) {
            camera.moveWithCollision(dx, dy, dz, world);
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        if (isMouseLocked && context.isFocusOwner()) {
            // 这里不调用 updateCenterPoint 以优化性能，假定窗口位置不移动
            // 如果窗口频繁移动，请把 updateCenterPoint() 加回来

            int currentX = e.getXOnScreen();
            int currentY = e.getYOnScreen();

            int deltaX = currentX - centerX;
            int deltaY = currentY - centerY;

            // 防止 robot 回中时的微小抖动
            if (deltaX == 0 && deltaY == 0) return;
            float rotY = -deltaX * mouseSensitivityX;

            float rotX = -deltaY * mouseSensitivityY;

            camera.rotate(rotX, rotY, 0);

            centerMouse();
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W -> w = true;
            case KeyEvent.VK_S -> s = true;
            case KeyEvent.VK_A -> a = true;
            case KeyEvent.VK_D -> d = true;
            case KeyEvent.VK_SPACE -> space = true;
            case KeyEvent.VK_SHIFT -> shift = true;
            case KeyEvent.VK_ESCAPE -> setMouseLocked(false);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W -> w = false;
            case KeyEvent.VK_S -> s = false;
            case KeyEvent.VK_A -> a = false;
            case KeyEvent.VK_D -> d = false;
            case KeyEvent.VK_SPACE -> space = false;
            case KeyEvent.VK_SHIFT -> shift = false;
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        // 1. 如果鼠标还没锁，点击任何键都是先锁住鼠标
        if (!isMouseLocked) {
            initMouseLock(e.getComponent());
            return;
        }

        // 2. 如果鼠标已锁，则处理游戏逻辑
        // 执行射线投射
        Raycast.RayResult res = this.currentHit;

        if (res != null && res.hasHit) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                // 左键：破坏方块 (设置为 AIR)
                //System.out.println("Break: " + res.x + "," + res.y + "," + res.z); // Debug
                world.setBlock(res.x, res.y, res.z, Block.AIR);
            } else if (SwingUtilities.isRightMouseButton(e)) {
                // 右键：放置方块
                // 确保我们不会把自己卡死 (不放置在玩家正占据的坐标)
                Vector3f camPos = camera.getPosition();
                // 简单的防卡死检查：如果目标位置离相机太近(1格内)，则不放置
                float distSq = (res.preX - camPos.x) * (res.preX - camPos.x) +
                        (res.preY - camPos.y) * (res.preY - camPos.y) +
                        (res.preZ - camPos.z) * (res.preZ - camPos.z);

                if (distSq > 1.5f) {
                    // 放置石头或者其他方块，为了好看我们可以轮换，这里先放石头
                    world.setBlock(res.preX, res.preY, res.preZ, Block.STONE);
                }
            }
        }
    }

    // --- 空实现 ---
    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }
}