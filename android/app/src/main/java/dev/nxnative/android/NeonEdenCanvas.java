package dev.nxnative.android;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

import java.util.Locale;

/**
 * First playable NEON EDEN vertical slice prototype.
 *
 * This is a deliberately isolated Canvas renderer: it does not touch the
 * Switch Native SurfaceView, JNI renderer, input pipeline or save folders.
 * Art in this first prototype is vector-drawn placeholder art, not final art.
 */
public final class NeonEdenCanvas extends View {
    private static final float WORLD_W = 4200f;
    private static final float WORLD_H = 1800f;
    private static final float WALK_SPEED = 285f;
    private static final float PLAYER_RADIUS = 26f;
    private static final int SAVE_VERSION = 1;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SharedPreferences save;
    private final float density;

    private float playerX = 260f;
    private float playerY = 1050f;
    private float velocityX;
    private float velocityY;
    private float cameraX;
    private float cameraY;
    private float stickX;
    private float stickY;
    private float stickDownX;
    private float stickDownY;
    private float lastFrameMs;
    private float droneHealth = 100f;
    private int questStage;
    private boolean running;
    private boolean joystickActive;
    private int joystickPointer = -1;
    private String dialogue = "雨聲蓋過了廣播。先找街角的情報跑者，自己查出第七分鐘去了哪裡。";
    private long dialogueUntil;
    private String toast = "手動探索 · 靠近人物或終端後按互動";
    private long toastUntil;

    private float screenW;
    private float screenH;

    public NeonEdenCanvas(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        save = context.getSharedPreferences("neon_eden_local_demo", Context.MODE_PRIVATE);
        setFocusable(true);
        setFocusableInTouchMode(true);
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
        loadProgress();
    }

    public void resumeGame() {
        running = true;
        lastFrameMs = SystemClock.uptimeMillis();
        postInvalidateOnAnimation();
    }

    public void pauseGame() {
        running = false;
        saveProgress();
    }

    public void dispose() {
        running = false;
        saveProgress();
    }

    private void loadProgress() {
        if (save.getInt("version", 0) != SAVE_VERSION) return;
        playerX = save.getFloat("x", playerX);
        playerY = save.getFloat("y", playerY);
        questStage = Math.max(0, Math.min(2, save.getInt("quest", 0)));
        droneHealth = save.getFloat("drone", 100f);
        if (droneHealth < 0f) droneHealth = 0f;
    }

    private void saveProgress() {
        save.edit()
                .putInt("version", SAVE_VERSION)
                .putFloat("x", playerX)
                .putFloat("y", playerY)
                .putInt("quest", questStage)
                .putFloat("drone", droneHealth)
                .apply();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        screenW = getWidth() / density;
        screenH = getHeight() / density;
        if (screenW <= 0 || screenH <= 0) return;

        float now = SystemClock.uptimeMillis();
        float dt = Math.min(0.05f, Math.max(0f, (now - lastFrameMs) / 1000f));
        lastFrameMs = now;
        if (running) update(dt);

        canvas.save();
        canvas.scale(density, density);
        updateCamera();
        drawWorld(canvas);
        canvas.restore();

        canvas.save();
        canvas.scale(density, density);
        drawHud(canvas);
        canvas.restore();

        if (running) postInvalidateOnAnimation();
    }

    private void update(float dt) {
        float ix = stickX;
        float iy = stickY;
        if (Math.abs(ix) < 0.08f) ix = 0f;
        if (Math.abs(iy) < 0.08f) iy = 0f;
        float len = (float) Math.sqrt(ix * ix + iy * iy);
        if (len > 1f) { ix /= len; iy /= len; }

        velocityX = ix * WALK_SPEED;
        velocityY = iy * WALK_SPEED;
        float nx = playerX + velocityX * dt;
        float ny = playerY + velocityY * dt;

        // A simple walkable street belt. Building blocks are solid boundaries.
        nx = clamp(nx, 74f, WORLD_W - 74f);
        ny = clamp(ny, 760f, 1435f);
        if (!insideBuilding(nx, ny)) {
            playerX = nx;
            playerY = ny;
        }

        if (SystemClock.uptimeMillis() > dialogueUntil) dialogue = "";
    }

    private boolean insideBuilding(float x, float y) {
        return (x > 1080f && x < 1370f && y < 930f)
                || (x > 1880f && x < 2180f && y > 1240f)
                || (x > 2930f && x < 3220f && y < 925f);
    }

    private void updateCamera() {
        cameraX = clamp(playerX - screenW * 0.45f, 0f, Math.max(0f, WORLD_W - screenW));
        cameraY = clamp(playerY - screenH * 0.58f, 0f, Math.max(0f, WORLD_H - screenH));
    }

    private void drawWorld(Canvas c) {
        c.drawColor(Color.rgb(6, 12, 25));
        drawSkyline(c);

        c.save();
        c.translate(-cameraX * 0.35f, -cameraY * 0.22f);
        drawDistantSigns(c);
        c.restore();

        c.save();
        c.translate(-cameraX, -cameraY);

        // Wet asphalt and the main street.
        fill(c, 0, 650, WORLD_W, 1560, Color.rgb(13, 25, 39));
        fill(c, 0, 905, WORLD_W, 1285, Color.rgb(21, 37, 51));
        fill(c, 0, 1092, WORLD_W, 1100, Color.rgb(34, 52, 65));
        fill(c, 0, 1090, WORLD_W, 1095, Color.rgb(0, 220, 210));
        fill(c, 0, 1275, WORLD_W, 1279, Color.rgb(0, 220, 210));

        drawBuildings(c);
        drawStreetDetails(c);
        drawNpc(c, 690, 990, "霧雀", Color.rgb(196, 93, 255));
        drawNpc(c, 1680, 1000, "季衡", Color.rgb(255, 183, 81));
        drawTerminal(c, 2350, 980);
        drawDrone(c, 3240, 1000);
        drawPlayer(c);

        c.restore();

        // Rain is drawn in screen space so the city keeps moving beneath it.
        p.setStrokeWidth(1.2f);
        p.setColor(0x5544bde8);
        for (int i = 0; i < 72; i++) {
            float x = (i * 83f + (SystemClock.uptimeMillis() * 0.055f)) % (screenW + 40f);
            float y = (i * 47f + (SystemClock.uptimeMillis() * 0.19f)) % (screenH + 30f);
            c.drawLine(x, y, x - 7f, y + 24f, p);
        }
    }

    private void drawSkyline(Canvas c) {
        fill(c, 0, 0, WORLD_W, WORLD_H, Color.rgb(7, 13, 27));
        for (int i = 0; i < 35; i++) {
            float x = i * 132f;
            float h = 170f + (i * 71 % 210);
            fill(c, x, 505f - h, x + 108f, 520f, (i % 3 == 0) ? 0xff17293d : 0xff101f34);
            p.setColor((i % 4 == 0) ? 0x8845d8ef : 0x665f4db8);
            for (int w = 0; w < 3; w++) {
                for (int k = 0; k < 5; k++) {
                    c.drawRect(x + 15 + w * 28, 480f - h + k * 32, x + 22 + w * 28, 492f - h + k * 32, p);
                }
            }
        }
    }

    private void drawDistantSigns(Canvas c) {
        neonText(c, "VESPER / LOWER RAINPORT", 150, 390, 31, 0xff31f1dc);
        neonText(c, "夜港補給", 1720, 510, 38, 0xffffbb61);
        neonText(c, "NO SIGNAL", 3020, 420, 32, 0xffc27cff);
    }

    private void drawBuildings(Canvas c) {
        building(c, 40, 620, 520, 860, "霓虹夜食", 0xff1a3447, 0xff00dfd1);
        building(c, 870, 620, 1060, 900, "地下診所", 0xff203244, 0xffc16fff);
        building(c, 1100, 520, 1340, 930, "封鎖住宅", 0xff1b2d40, 0xffffb65f);
        building(c, 1910, 1200, 2160, 1515, "貨運平台", 0xff283343, 0xff42bcf5);
        building(c, 2910, 590, 3200, 875, "訊號塔", 0xff1e2b43, 0xffc67cff);
        building(c, 3500, 610, 4000, 870, "舊地鐵", 0xff253146, 0xff47dbd0);
    }

    private void building(Canvas c, float l, float t, float r, float b, String name, int base, int neon) {
        p.setColor(base);
        c.drawRoundRect(l, t, r, b, 12, 12, p);
        p.setColor(0xff33495d);
        c.drawRect(l + 13, t + 18, r - 13, t + 26, p);
        p.setColor(neon);
        c.drawRect(l + 16, t + 42, r - 16, t + 45, p);
        p.setTextSize(23);
        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        p.setColor(neon);
        c.drawText(name, l + 22, t + 86, p);
        p.setColor(0xff30495e);
        for (float y = t + 112; y < b - 18; y += 62) {
            for (float x = l + 20; x < r - 25; x += 58) {
                c.drawRoundRect(x, y, x + 29, y + 22, 3, 3, p);
            }
        }
    }

    private void drawStreetDetails(Canvas c) {
        p.setColor(0x663caccb);
        for (int i = 0; i < 18; i++) {
            float x = 90 + i * 230;
            c.drawRoundRect(x, 1330, x + 95, 1344, 7, 7, p);
            c.drawRect(x + 20, 1380, x + 23, 1418, p);
        }
        neonText(c, "SAFE ZONE", 120, 1490, 20, 0xff6fece4);
        neonText(c, "DANGER: SIGNAL UNKNOWN", 3170, 1485, 19, 0xffff9d65);
    }

    private void drawNpc(Canvas c, float x, float y, String name, int color) {
        c.save();
        c.translate(x, y);
        p.setColor(0x6636d9dc);
        c.drawOval(-25, 30, 25, 42, p);
        p.setColor(color);
        c.drawRoundRect(-18, -20, 18, 31, 8, 8, p);
        p.setColor(0xffdbe8f3);
        c.drawCircle(0, -36, 13, p);
        p.setColor(0xff17253a);
        c.drawRect(-4, -42, 6, -29, p);
        p.setTextSize(17);
        p.setTextAlign(Paint.Align.CENTER);
        p.setColor(Color.WHITE);
        c.drawText(name, 0, 62, p);
        c.restore();
    }

    private void drawTerminal(Canvas c, float x, float y) {
        p.setColor(0xff142a3c);
        c.drawRoundRect(x - 36, y - 62, x + 36, y + 42, 7, 7, p);
        p.setColor(0xff00dfd1);
        c.drawRoundRect(x - 27, y - 49, x + 27, y - 4, 4, 4, p);
        p.setColor(0xff06131d);
        c.drawRect(x - 21, y - 42, x + 21, y - 12, p);
        p.setColor(0xff3df5df);
        c.drawRect(x - 17, y + 10, x + 17, y + 14, p);
        neonText(c, "資料終端", x - 32, y + 72, 17, 0xff6fece4);
    }

    private void drawDrone(Canvas c, float x, float y) {
        if (droneHealth <= 0f) {
            p.setColor(0xff53616c);
            c.drawRoundRect(x - 35, y + 20, x + 35, y + 36, 5, 5, p);
            neonText(c, "DRONE DISABLED", x - 82, y + 64, 15, 0xffa8bac6);
            return;
        }
        p.setColor(0xff6a315e);
        c.drawRoundRect(x - 31, y - 18, x + 31, y + 23, 12, 12, p);
        p.setColor(0xffff5b8b);
        c.drawCircle(0 + x, y + 2, 8, p);
        p.setColor(0xffb7d8ed);
        c.drawRect(x - 48, y - 3, x - 31, y + 4, p);
        c.drawRect(x + 31, y - 3, x + 48, y + 4, p);
        p.setColor(0xff34475b);
        c.drawRect(x - 35, y - 42, x + 35, y - 35, p);
        p.setColor(0xffff617d);
        c.drawRect(x - 32, y - 41, x - 32 + 64 * droneHealth / 100f, y - 36, p);
        neonText(c, "巡邏機械", x - 39, y + 53, 16, 0xffff8bac);
    }

    private void drawPlayer(Canvas c) {
        c.save();
        c.translate(playerX, playerY);
        p.setColor(0x8856e8dc);
        c.drawOval(-28, 25, 28, 42, p);
        p.setColor(0xff20d8ca);
        c.drawRoundRect(-19, -22, 19, 28, 9, 9, p);
        p.setColor(0xffe6f3fa);
        c.drawCircle(0, -39, 14, p);
        p.setColor(0xff151e38);
        c.drawRoundRect(-15, -47, 15, -33, 7, 7, p);
        p.setColor(0xffbd73ff);
        c.drawRect(-23, -8, -17, 16, p);
        c.drawRect(17, -8, 23, 16, p);
        c.restore();
    }

    private void drawHud(Canvas c) {
        float w = screenW, h = screenH;

        p.setColor(0xdd091523);
        c.drawRoundRect(18, 15, w - 18, 93, 15, 15, p);
        p.setTextAlign(Paint.Align.LEFT);
        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        p.setTextSize(17);
        p.setColor(0xff7af3e8);
        c.drawText("NEON EDEN : AFTERLIGHT", 34, 40, p);
        p.setTextSize(12);
        p.setColor(0xffb5c7d7);
        c.drawText("VESPER / 雨港下層  ·  G1 原生 2D 可玩原型", 34, 62, p);
        p.setColor(0xfff2ba6c);
        c.drawText("第七分鐘失蹤", 34, 81, p);

        p.setColor(0xff172f41);
        c.drawRoundRect(w - 154, 34, w - 35, 44, 5, 5, p);
        p.setColor(0xfff06d89);
        c.drawRoundRect(w - 154, 34, w - 154 + 119 * 0.92f, 44, 5, 5, p);
        p.setColor(0xffc8d9e6);
        p.setTextSize(10);
        c.drawText("VITAL 92%", w - 153, 59, p);

        // Current objective.
        p.setColor(0xcc0b1827);
        c.drawRoundRect(18, 106, Math.min(w - 18, 370), 166, 10, 10, p);
        p.setTextSize(11);
        p.setColor(0xff73e9df);
        c.drawText("目前線索", 31, 126, p);
        p.setTextSize(13);
        p.setColor(Color.WHITE);
        String objective = questStage == 0 ? "尋找街角的情報跑者" : questStage == 1 ? "調查貨櫃旁的資料終端" : "追查失訊訊號源";
        c.drawText(objective, 31, 149, p);

        // Bottom-left manual movement pad.
        float baseX = 92, baseY = h - 90;
        p.setColor(0x88405a74);
        c.drawCircle(baseX, baseY, 55, p);
        p.setColor(0x6657e5d7);
        c.drawCircle(baseX, baseY, 36, p);
        float knobX = baseX + stickX * 27;
        float knobY = baseY + stickY * 27;
        p.setColor(0xff54e7d7);
        c.drawCircle(knobX, knobY, 18, p);
        p.setColor(0xff09202c);
        c.drawCircle(knobX, knobY, 7, p);

        // Right-side manual actions.
        drawAction(c, w - 88, h - 86, 42, "互動", 0xffecb35d);
        drawAction(c, w - 190, h - 70, 34, "攻擊", 0xfffa648a);
        p.setTextSize(10);
        p.setColor(0xffc5d5df);
        c.drawText("手動移動 / 靠近後互動", Math.max(190, w * 0.34f), h - 30, p);

        if (dialogueUntil > SystemClock.uptimeMillis() && !dialogue.isEmpty()) {
            p.setColor(0xf0101d30);
            c.drawRoundRect(18, h - 202, w - 18, h - 133, 12, 12, p);
            p.setTextSize(13);
            p.setColor(0xfff0f6fb);
            drawWrapped(c, dialogue, 33, h - 175, w - 66, 18);
        } else if (toastUntil > SystemClock.uptimeMillis()) {
            p.setColor(0xdd0c1c2c);
            c.drawRoundRect(18, h - 154, w - 18, h - 117, 9, 9, p);
            p.setTextSize(12);
            p.setColor(0xffaeece3);
            c.drawText(toast, 30, h - 131, p);
        }
    }

    private void drawAction(Canvas c, float x, float y, float r, String label, int color) {
        p.setColor(0x99364b60);
        c.drawCircle(x, y, r + 5, p);
        p.setColor(color);
        c.drawCircle(x, y, r, p);
        p.setColor(0xff122035);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        p.setTextSize(12);
        c.drawText(label, x, y + 4, p);
        p.setTextAlign(Paint.Align.LEFT);
    }

    private void drawWrapped(Canvas c, String text, float x, float y, float maxWidth, float lineHeight) {
        String[] parts = text.split(" ");
        StringBuilder line = new StringBuilder();
        float yy = y;
        for (String part : parts) {
            String candidate = line.length() == 0 ? part : line + " " + part;
            if (p.measureText(candidate) > maxWidth && line.length() > 0) {
                c.drawText(line.toString(), x, yy, p);
                line.setLength(0);
                line.append(part);
                yy += lineHeight;
            } else {
                if (line.length() > 0) line.append(' ');
                line.append(part);
            }
        }
        if (line.length() > 0) c.drawText(line.toString(), x, yy, p);
    }

    private void interact() {
        long now = SystemClock.uptimeMillis();
        float dWhisper = distance(playerX, playerY, 690, 990);
        float dMerchant = distance(playerX, playerY, 1680, 1000);
        float dTerminal = distance(playerX, playerY, 2350, 980);
        if (dWhisper < 180f) {
            if (questStage == 0) {
                questStage = 1;
                showDialogue("霧雀：你的身份紀錄每天都會缺失七分鐘。去查貨櫃旁的資料終端，別相信官方時間戳。");
                showToast("取得線索：七分鐘缺口");
            } else {
                showDialogue("霧雀：訊號不是從網路外面進來的，而是從城市自己的記憶層滲出。");
            }
            saveProgress();
        } else if (dMerchant < 180f) {
            showDialogue("季衡：雨港補給攤。藥劑、彈藥、交通票和商隊委託都在這裡。這是早期互動原型，商店經濟尚未接入。");
        } else if (dTerminal < 190f) {
            if (questStage >= 1) {
                questStage = 2;
                showDialogue("資料終端：找到一段被覆寫的七分鐘記錄。來源座標指向失訊地下網。主線線索已更新。");
                showToast("主線更新：追查失訊訊號源");
            } else {
                showDialogue("終端需要情報授權。先和街角的情報跑者交談。");
            }
            saveProgress();
        } else {
            showDialogue("附近沒有可互動目標。觀察招牌、人物和環境線索，自己尋找路線。");
        }
    }

    private void attack() {
        if (droneHealth <= 0f) {
            showToast("這台巡邏機械已停止運作。");
            return;
        }
        if (distance(playerX, playerY, 3240, 1000) > 240f) {
            showToast("目標不在近戰範圍。靠近巡邏機械再攻擊。");
            return;
        }
        droneHealth = Math.max(0f, droneHealth - 34f);
        if (droneHealth <= 0f) {
            showDialogue("巡邏機械失去動力。你取得一份損壞的感測模組（原型掉落，尚不可交易）。");
            showToast("敵人已擊敗 · 原型素材取得");
        } else {
            showToast("命中巡邏機械 · 剩餘結構完整度 " + Math.round(droneHealth) + "%");
        }
        saveProgress();
    }

    private void showDialogue(String text) {
        dialogue = text;
        dialogueUntil = SystemClock.uptimeMillis() + 6500;
        invalidate();
    }

    private void showToast(String text) {
        toast = text;
        toastUntil = SystemClock.uptimeMillis() + 3200;
        invalidate();
    }

    public boolean handleGameKey(KeyEvent e) {
        int code = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        if (code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_A) { stickX = down ? -1f : 0f; return true; }
        if (code == KeyEvent.KEYCODE_DPAD_RIGHT || code == KeyEvent.KEYCODE_D) { stickX = down ? 1f : 0f; return true; }
        if (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_W) { stickY = down ? -1f : 0f; return true; }
        if (code == KeyEvent.KEYCODE_DPAD_DOWN || code == KeyEvent.KEYCODE_S) { stickY = down ? 1f : 0f; return true; }
        if (down && (code == KeyEvent.KEYCODE_BUTTON_A || code == KeyEvent.KEYCODE_ENTER)) { interact(); return true; }
        if (down && (code == KeyEvent.KEYCODE_BUTTON_B || code == KeyEvent.KEYCODE_SPACE)) { attack(); return true; }
        return false;
    }

    @Override public boolean onGenericMotionEvent(MotionEvent e) {
        if ((e.getSource() & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
                && e.getAction() == MotionEvent.ACTION_MOVE) {
            float x = e.getAxisValue(MotionEvent.AXIS_X);
            float y = e.getAxisValue(MotionEvent.AXIS_Y);
            stickX = Math.abs(x) > 0.16f ? x : 0f;
            stickY = Math.abs(y) > 0.16f ? y : 0f;
            return true;
        }
        return super.onGenericMotionEvent(e);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX() / density;
        float y = e.getY() / density;
        int action = e.getActionMasked();

        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            int index = e.getActionIndex();
            int id = e.getPointerId(index);
            x = e.getX(index) / density;
            y = e.getY(index) / density;
            if (x < screenW * 0.46f && y > screenH * 0.53f && joystickPointer == -1) {
                joystickActive = true;
                joystickPointer = id;
                stickDownX = x;
                stickDownY = y;
                updateStick(x, y);
                return true;
            }
            if (hitCircle(x, y, screenW - 88, screenH - 86, 54)) { interact(); return true; }
            if (hitCircle(x, y, screenW - 190, screenH - 70, 48)) { attack(); return true; }
            return true;
        }

        if (action == MotionEvent.ACTION_MOVE && joystickActive) {
            for (int i = 0; i < e.getPointerCount(); i++) {
                if (e.getPointerId(i) == joystickPointer) {
                    updateStick(e.getX(i) / density, e.getY(i) / density);
                    break;
                }
            }
            return true;
        }

        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP
                || action == MotionEvent.ACTION_CANCEL) {
            int id = action == MotionEvent.ACTION_CANCEL ? joystickPointer : e.getPointerId(e.getActionIndex());
            if (id == joystickPointer || action == MotionEvent.ACTION_CANCEL) {
                joystickActive = false;
                joystickPointer = -1;
                stickX = 0f;
                stickY = 0f;
            }
            return true;
        }
        return true;
    }

    private void updateStick(float x, float y) {
        stickX = clamp((x - stickDownX) / 43f, -1f, 1f);
        stickY = clamp((y - stickDownY) / 43f, -1f, 1f);
    }

    private boolean hitCircle(float x, float y, float cx, float cy, float radius) {
        return distance(x, y, cx, cy) <= radius;
    }

    private void neonText(Canvas c, String text, float x, float y, float size, int color) {
        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        p.setTextSize(size);
        p.setColor(0x4420dce0);
        c.drawText(text, x + 2, y + 2, p);
        p.setColor(color);
        c.drawText(text, x, y, p);
    }

    private void fill(Canvas c, float l, float t, float r, float b, int color) {
        p.setColor(color);
        c.drawRect(l, t, r, b, p);
    }

    private static float distance(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2, dy = y1 - y2;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
