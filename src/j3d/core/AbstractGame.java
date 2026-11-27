package j3d.core;

import j3d.enums.RenderType;
import j3d.factory.RenderFactory;
import j3d.factory.WindowFactory;
import j3d.geometry.Mesh;
import j3d.input.InputManager;
import j3d.render.IRenderer;
import j3d.window.IGameWindow;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALCCapabilities;
import java.awt.Color;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.nio.ByteBuffer;
import java.util.List;
import static org.lwjgl.openal.ALC10.*;

public abstract class AbstractGame implements Runnable {

    protected IGameWindow window;
    protected IRenderer renderer;
    protected boolean running = true;
    protected int width;
    protected int height;
    protected int targetFps = 240;
    protected List<GameObject> objects;
    protected InputManager input;

    // FPS Counters
    protected int fps = 0;
    protected int windowCenterX;
    protected int windowCenterY;

    // Audio context resources
    private long audioDevice;
    private long audioContext;

    public AbstractGame(String title, int width, int height, RenderType type) {
        this.width = width;
        this.height = height;
        this.windowCenterX = width / 2;
        this.windowCenterY = height / 2;

        // 1. Initialize Renderer and Window via Factories
        this.renderer = RenderFactory.createRenderer(type, width, height);
        this.window = WindowFactory.createWindow(type, title, width, height);

        // 2. Release context from Main Thread (critical for OpenGL)
        try {
            window.releaseContext();
        } catch (RuntimeException | Error failure) {
            try (Cleanup destroyWindow = window::destroy) {
                throw failure;
            }
        }
    }

    @Override
    public void run() {
        try (Cleanup destroyWindow = window::destroy; Cleanup closeAudio = this::closeAudio) {
            window.makeContextCurrent();
            renderer.init();
            initAudio();

            try (Cleanup shutdownGame = this::shutdown) {
                init();
                runLoop();
            }
        }
    }

    private void initAudio() {
        audioDevice = alcOpenDevice((ByteBuffer) null);
        if (audioDevice == 0) {
            throw new IllegalStateException("Unable to open the OpenAL device");
        }
        ALCCapabilities deviceCaps = ALC.createCapabilities(audioDevice);
        audioContext = alcCreateContext(audioDevice, (int[]) null);
        if (audioContext == 0) {
            throw new IllegalStateException("Unable to create the OpenAL context");
        }
        if (!alcMakeContextCurrent(audioContext)) {
            throw new IllegalStateException("Unable to activate the OpenAL context");
        }
        AL.createCapabilities(deviceCaps);
    }

    private void closeAudio() {
        try {
            if (audioContext != 0) {
                if (alcGetCurrentContext() == audioContext) {
                    alcMakeContextCurrent(0L);
                }
                alcDestroyContext(audioContext);
                audioContext = 0;
            }
        } finally {
            if (audioDevice != 0) {
                alcCloseDevice(audioDevice);
                audioDevice = 0;
            }
        }
    }

    @FunctionalInterface
    private interface Cleanup extends AutoCloseable {
        @Override
        void close();
    }

    private void runLoop() {
        final double nsPerTick = 1000000000.0 / targetFps;
        long lastTime = System.nanoTime();
        double delta = 0;
        long timer = System.currentTimeMillis();
        int framesCount = 0;

        gameLoop: while (running && !window.shouldClose()) {
            long now = System.nanoTime();
            delta += (now - lastTime) / nsPerTick;
            lastTime = now;

            // "Spiral of Death" protection
            if (delta > 10)
                delta = 10;

            boolean shouldRender = false;
            // 1. Fixed Update (UPS - Updates Per Second)
            while (delta >= 1) {
                input();
                if (!running) {
                    break gameLoop;
                }
                update(1.0 / targetFps);
                delta--;
                shouldRender = true;
            }

            // 2. Capped Render: Only renders if a tick occurred
            if (shouldRender) {
                render();
                window.update(renderer.getFrameBuffer());
                framesCount++;
            } else {
                Thread.onSpinWait();
            }

            // FPS Timer
            if (System.currentTimeMillis() - timer >= 1000) {
                fps = framesCount;
                framesCount = 0;
                timer += 1000;

                // Recalculate center if window moved
                if (window.isFocused()) {
                    Point loc = window.getLocationOnScreen();
                    windowCenterX = loc.x + window.getWidth() / 2;
                    windowCenterY = loc.y + window.getHeight() / 2;
                }
            }
        }
    }

    // --- Abstract Methods (To be implemented by Game) ---
    public abstract void init();

    public abstract void input();

    public abstract void update(double deltaTime);

    public abstract void render();

    /**
     * Releases game resources, including any that were loaded before init() failed.
     */
    public abstract void shutdown();

    // --- Helper Methods ---

    public IGameWindow getWindow() {
        return window;
    }

    public IRenderer getRenderer() {
        return renderer;
    }

    /**
     * Helper to create solid blocks (Walls, Floors, Steps).
     * Uses standard cube and adjusts scale and position.
     */
    protected GameObject createBlock(double x, double y, double z, double sX, double sY, double sZ, Color color) {
        // Creates base cube
        Mesh m = Mesh.createCube();

        if (color != null) {
            for (j3d.geometry.Triangle t : m.triangles) {
                t.baseColor = color;
            }
        }

        GameObject obj = new GameObject(m);
        obj.transform.x = x;
        obj.transform.y = y;
        obj.transform.z = z;
        obj.transform.scaleX = sX;
        obj.transform.scaleY = sY;
        obj.transform.scaleZ = sZ;

        objects.add(obj);
        return obj;
    }

    /**
     * Helper to create inclined ramps (Wedges).
     */
    protected GameObject createRamp(double x, double y, double z, double sX, double sY, double sZ, Color color) {
        Mesh m = Mesh.createWedge();

        if (color != null) {
            for (j3d.geometry.Triangle t : m.triangles) {
                t.baseColor = color;
            }
        }

        GameObject obj = new GameObject(m);
        obj.transform.x = x;
        obj.transform.y = y;
        obj.transform.z = z;
        obj.transform.scaleX = sX;
        obj.transform.scaleY = sY;
        obj.transform.scaleZ = sZ;

        objects.add(obj);
        return obj;
    }

    protected boolean isKeyHeld(int keyCode) {
        return window.isKeyDown(input, keyCode);
    }

    protected boolean isKeyPressed(int keyCode) {
        return window.isKeyPressedOnce(input, keyCode);
    }

    protected boolean isSprintActive() {
        return (window.isKeyDown(Toolkit.getDefaultToolkit(), KeyEvent.VK_CAPS_LOCK));
    }
}