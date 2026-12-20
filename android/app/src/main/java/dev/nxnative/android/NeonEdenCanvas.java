package dev.nxnative.android;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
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
    private static final float PLATFORM09_W = 2700f;
    private static final float PLATFORM09_H = 1300f;
    private static final float WALK_SPEED = 285f;
    private static final float PLAYER_RADIUS = 26f;
    private static final int SAVE_VERSION = 5;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SharedPreferences legacySave;
    private long gameSaveSequence;
    private boolean gameSaveLocked;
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
    private float playerHealth = 92f;
    private int questStage;
    private int sideQuestStage;
    private boolean mainRewardClaimed;
    private int credits = 120;
    private int medkits;
    private int ammo = 8;
    private int transitTickets;
    private int shopMedkitStock = 4;
    private int shopAmmoStock = 6;
    private int shopTicketStock = 2;
    private boolean shopOpen;
    private boolean dispatchOpen;
    private boolean mainMenuOpen;
    private int mainMenuPage;
    private int mainMenuSelection;
    private boolean endingChoiceOpen;
    private int endingSelection;
    private int shopSelection;
    private int dispatchSelection;
    private boolean fishingActive;
    private boolean fishingBiteReady;
    private long fishingBiteAt;
    private long fishingBiteExpiresAt;
    private LocalDispatchLedger dispatchLedger;
    private boolean dispatchLocked;
    private RainportMissingSevenMission rainportMission = new RainportMissingSevenMission();
    private Platform09InteriorPuzzle platform09Puzzle = new Platform09InteriorPuzzle();
    private boolean inPlatform09;
    private float returnWorldX = 3740f;
    private float returnWorldY = 915f;
    private String dispatchLockMessage = "";
    private long lastAttackAt;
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
        legacySave = context.getSharedPreferences("neon_eden_local_demo", Context.MODE_PRIVATE);
        setFocusable(true);
        setFocusableInTouchMode(true);
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
        loadProgress();
        loadLocalDispatch();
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
        try {
            byte[] encrypted = AndroidLocalSaveVault.load(getContext(), "story_world");
            if (encrypted != null) {
                decodeEncryptedProgress(encrypted);
                return;
            }
        } catch (Exception failure) {
            // Never fall back to editable SharedPreferences after an encrypted-save failure.
            gameSaveLocked = true;
            toast = "本地存檔驗證失敗，遊戲進度保存已鎖定。";
            toastUntil = SystemClock.uptimeMillis() + 6000L;
            return;
        }

        int legacyVersion = legacySave.getInt("version", 0);
        if (legacyVersion < 1) return;
        playerX = legacySave.getFloat("x", playerX);
        playerY = legacySave.getFloat("y", playerY);
        questStage = Math.max(0, Math.min(2, legacySave.getInt("quest", 0)));
        droneHealth = clamp(legacySave.getFloat("drone", 100f), 0f, 100f);
        if (legacyVersion >= 2) {
            playerHealth = clamp(legacySave.getFloat("playerHealth", playerHealth), 1f, 100f);
            sideQuestStage = Math.max(0, Math.min(2, legacySave.getInt("sideQuest", 0)));
            mainRewardClaimed = legacySave.getBoolean("mainRewardClaimed", false);
            credits = Math.max(0, legacySave.getInt("credits", credits));
            medkits = Math.max(0, legacySave.getInt("medkits", medkits));
            ammo = Math.max(0, legacySave.getInt("ammo", ammo));
            transitTickets = Math.max(0, legacySave.getInt("tickets", transitTickets));
            shopMedkitStock = Math.max(0, legacySave.getInt("shopMedkitStock", shopMedkitStock));
            shopAmmoStock = Math.max(0, legacySave.getInt("shopAmmoStock", shopAmmoStock));
            shopTicketStock = Math.max(0, legacySave.getInt("shopTicketStock", shopTicketStock));
        }
        // Migrate the old plaintext prototype save only after the encrypted write succeeds.
        saveProgress();
        if (!gameSaveLocked) legacySave.edit().clear().commit();
    }

    private void decodeEncryptedProgress(byte[] encoded) throws IOException {
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(encoded));
        int version = in.readInt();
        if (version < 3 || version > SAVE_VERSION) {
            throw new IOException("Unsupported local game save version");
        }
        long sequence = in.readLong();
        float nextX = in.readFloat();
        float nextY = in.readFloat();
        int nextQuest = in.readInt();
        float nextDrone = in.readFloat();
        float nextHealth = in.readFloat();
        int nextSideQuest = in.readInt();
        boolean nextRewardClaimed = in.readBoolean();
        int nextCredits = in.readInt();
        int nextMedkits = in.readInt();
        int nextAmmo = in.readInt();
        int nextTickets = in.readInt();
        int nextMedkitStock = in.readInt();
        int nextAmmoStock = in.readInt();
        int nextTicketStock = in.readInt();
        RainportMissingSevenMission nextRainportMission = new RainportMissingSevenMission();
        if (version >= 4) {
            int missionLength = in.readInt();
            if (missionLength < 10 || missionLength > 16384 || missionLength > in.available()) {
                throw new IOException("Invalid Rainport mission save length");
            }
            byte[] missionBytes = new byte[missionLength];
            in.readFully(missionBytes);
            nextRainportMission = RainportMissingSevenMission.decode(missionBytes);
        }
        Platform09InteriorPuzzle nextPlatformPuzzle = new Platform09InteriorPuzzle();
        boolean nextInPlatform09 = false;
        float nextReturnWorldX = 3740f;
        float nextReturnWorldY = 915f;
        if (version >= 5) {
            int puzzleLength = in.readInt();
            if (puzzleLength < 11 || puzzleLength > 1024 || puzzleLength > in.available()) {
                throw new IOException("Invalid Platform 09 puzzle save length");
            }
            byte[] puzzleBytes = new byte[puzzleLength];
            in.readFully(puzzleBytes);
            nextPlatformPuzzle = Platform09InteriorPuzzle.decode(puzzleBytes);
            nextInPlatform09 = in.readBoolean();
            nextReturnWorldX = in.readFloat();
            nextReturnWorldY = in.readFloat();
        }
        float activeWorldW = nextInPlatform09 ? PLATFORM09_W : WORLD_W;
        float activeWorldH = nextInPlatform09 ? PLATFORM09_H : WORLD_H;
        if (in.available() != 0 || sequence < 1L
                || !Float.isFinite(nextX) || !Float.isFinite(nextY)
                || !Float.isFinite(nextDrone) || !Float.isFinite(nextHealth)
                || !Float.isFinite(nextReturnWorldX) || !Float.isFinite(nextReturnWorldY)
                || nextX < 0f || nextX > activeWorldW || nextY < 0f || nextY > activeWorldH
                || nextReturnWorldX < 0f || nextReturnWorldX > WORLD_W
                || nextReturnWorldY < 0f || nextReturnWorldY > WORLD_H
                || nextQuest < 0 || nextQuest > 2
                || nextSideQuest < 0 || nextSideQuest > 2
                || nextDrone < 0f || nextDrone > 100f
                || nextHealth < 1f || nextHealth > 100f
                || nextCredits < 0 || nextMedkits < 0 || nextAmmo < 0 || nextTickets < 0
                || nextMedkitStock < 0 || nextAmmoStock < 0 || nextTicketStock < 0) {
            throw new IOException("Local game save contains invalid values");
        }
        gameSaveSequence = sequence;
        playerX = nextX;
        playerY = nextY;
        questStage = nextQuest;
        droneHealth = nextDrone;
        playerHealth = nextHealth;
        sideQuestStage = nextSideQuest;
        mainRewardClaimed = nextRewardClaimed;
        credits = nextCredits;
        medkits = nextMedkits;
        ammo = nextAmmo;
        transitTickets = nextTickets;
        shopMedkitStock = nextMedkitStock;
        shopAmmoStock = nextAmmoStock;
        shopTicketStock = nextTicketStock;
        rainportMission = nextRainportMission;
        platform09Puzzle = nextPlatformPuzzle;
        inPlatform09 = nextInPlatform09;
        returnWorldX = nextReturnWorldX;
        returnWorldY = nextReturnWorldY;
    }

    private void saveProgress() {
        if (gameSaveLocked) return;
        long nextSequence = gameSaveSequence + 1L;
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeInt(SAVE_VERSION);
            out.writeLong(nextSequence);
            out.writeFloat(playerX);
            out.writeFloat(playerY);
            out.writeInt(questStage);
            out.writeFloat(droneHealth);
            out.writeFloat(playerHealth);
            out.writeInt(sideQuestStage);
            out.writeBoolean(mainRewardClaimed);
            out.writeInt(credits);
            out.writeInt(medkits);
            out.writeInt(ammo);
            out.writeInt(transitTickets);
            out.writeInt(shopMedkitStock);
            out.writeInt(shopAmmoStock);
            out.writeInt(shopTicketStock);
            byte[] missionBytes = rainportMission.encode();
            out.writeInt(missionBytes.length);
            out.write(missionBytes);
            byte[] platformBytes = platform09Puzzle.encode();
            out.writeInt(platformBytes.length);
            out.write(platformBytes);
            out.writeBoolean(inPlatform09);
            out.writeFloat(returnWorldX);
            out.writeFloat(returnWorldY);
            out.flush();
            AndroidLocalSaveVault.save(
                    getContext(), "story_world", bytes.toByteArray(), nextSequence);
            gameSaveSequence = nextSequence;
        } catch (Exception failure) {
            gameSaveLocked = true;
            toast = "加密存檔寫入失敗；為避免覆蓋資料，保存功能已鎖定。";
            toastUntil = SystemClock.uptimeMillis() + 6000L;
        }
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
        long now = SystemClock.uptimeMillis();
        if (fishingActive && !fishingBiteReady && now >= fishingBiteAt) {
            fishingBiteReady = true;
            fishingBiteExpiresAt = now + 2200L;
            showToast("魚咬鉤了！按互動收竿。");
        } else if (fishingActive && fishingBiteReady && now > fishingBiteExpiresAt) {
            fishingActive = false;
            fishingBiteReady = false;
            showToast("魚脫鉤了。水面又恢復平靜。");
        }
        if (shopOpen || dispatchOpen || mainMenuOpen || endingChoiceOpen) {
            velocityX = 0f;
            velocityY = 0f;
            if (SystemClock.uptimeMillis() > dialogueUntil) dialogue = "";
            return;
        }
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

        if (inPlatform09) {
            nx = clamp(nx, 90f, PLATFORM09_W - 90f);
            ny = clamp(ny, 430f, PLATFORM09_H - 90f);
            // Until the three station systems align, the entire carriage shell blocks entry.
            // Collision follows all four sides, so the player cannot walk around the sealed door.
            if (!platform09Puzzle.isTrainDoorUnlocked()
                    && nx > 1780f && nx < 2635f && ny > 555f && ny < 1000f) {
                nx = playerX;
                ny = playerY;
            }
            playerX = nx;
            playerY = ny;
        } else {
            // A simple walkable street belt. Building blocks are solid boundaries.
            nx = clamp(nx, 74f, WORLD_W - 74f);
            ny = clamp(ny, 760f, 1435f);
            if (!insideBuilding(nx, ny)) {
                playerX = nx;
                playerY = ny;
            }
        }

        if (SystemClock.uptimeMillis() > dialogueUntil) dialogue = "";
    }

    private boolean insideBuilding(float x, float y) {
        return (x > 1080f && x < 1370f && y < 930f)
                || (x > 1880f && x < 2180f && y > 1240f)
                || (x > 2930f && x < 3220f && y < 925f);
    }

    private void updateCamera() {
        float activeWorldW = inPlatform09 ? PLATFORM09_W : WORLD_W;
        float activeWorldH = inPlatform09 ? PLATFORM09_H : WORLD_H;
        cameraX = clamp(playerX - screenW * 0.45f, 0f, Math.max(0f, activeWorldW - screenW));
        cameraY = clamp(playerY - screenH * 0.58f, 0f, Math.max(0f, activeWorldH - screenH));
    }

    /**
     * Physical controllers take priority over on-screen controls.
     * Virtual Android devices are ignored so emulator-internal devices
     * do not accidentally hide touch controls.
     */
    private boolean hasPhysicalController() {
        int[] deviceIds = InputDevice.getDeviceIds();
        for (int deviceId : deviceIds) {
            InputDevice device = InputDevice.getDevice(deviceId);
            if (device == null || device.isVirtual()) continue;
            int sources = device.getSources();
            boolean gamepad = (sources & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD;
            boolean joystick = (sources & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK;
            if (gamepad || joystick) return true;
        }
        return false;
    }

    private void drawWorld(Canvas c) {
        if (inPlatform09) {
            drawPlatform09(c);
        } else {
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
            drawNpc(c, 1120, 1000, "黎醫師", Color.rgb(89, 198, 244));
            drawTerminal(c, 2350, 980);
            drawFishingSpot(c, 2680, 1390);
            drawStationEntrance(c, 3740, 915);
            drawDrone(c, 3240, 1000);
            drawPlayer(c);

            c.restore();
        }

        // Rain is drawn in screen space so both areas keep their atmosphere.
        p.setStrokeWidth(1.2f);
        p.setColor(inPlatform09 ? 0x3329b7d8 : 0x5544bde8);
        for (int i = 0; i < 72; i++) {
            float x = (i * 83f + (SystemClock.uptimeMillis() * 0.055f)) % (screenW + 40f);
            float y = (i * 47f + (SystemClock.uptimeMillis() * 0.19f)) % (screenH + 30f);
            c.drawLine(x, y, x - 7f, y + 24f, p);
        }
    }

    private void drawPlatform09(Canvas c) {
        c.drawColor(Color.rgb(5, 10, 20));
        c.save();
        c.translate(-cameraX, -cameraY);

        fill(c, 0, 0, PLATFORM09_W, PLATFORM09_H, 0xff0a1422);
        fill(c, 0, 210, PLATFORM09_W, 470, 0xff111e2c);
        fill(c, 0, 455, PLATFORM09_W, 1190, 0xff1b2936);
        fill(c, 0, 465, PLATFORM09_W, 469, 0xff36b8b1);

        // Repeated floor plates and the wet rail bed establish an explorable station interior.
        for (int x = 0; x < PLATFORM09_W; x += 120) {
            p.setColor((x / 120) % 2 == 0 ? 0xff243747 : 0xff1e3040);
            c.drawRect(x + 3, 485, x + 116, 1160, p);
            p.setColor(0x3347d7d0);
            c.drawRect(x + 3, 490, x + 116, 493, p);
        }
        fill(c, 0, 915, PLATFORM09_W, 1060, 0xff0c1723);
        fill(c, 0, 936, PLATFORM09_W, 942, 0xff718b96);
        fill(c, 0, 1028, PLATFORM09_W, 1034, 0xff718b96);
        for (int x = 40; x < PLATFORM09_W; x += 110) {
            fill(c, x, 928, x + 28, 1040, 0xff253744);
        }

        // Ceiling ribs, dark glass and warm service lamps.
        for (int x = 80; x < PLATFORM09_W; x += 240) {
            fill(c, x, 185, x + 16, 462, 0xff334859);
            fill(c, x + 16, 215, x + 180, 228, 0xff263a4a);
            p.setColor(0x553ee7df);
            c.drawRect(x + 26, 245, x + 174, 249, p);
            p.setColor(0x66ffb56a);
            c.drawCircle(x + 90, 295, 7, p);
        }
        fill(c, 0, 180, PLATFORM09_W, 194, 0xff3a5361);
        neonText(c, "PLATFORM 09  /  RAINPORT MEMORY TRANSFER", 420, 154, 26, 0xff66e4db);
        neonText(c, "列車停駛七分鐘 · 記錄仍在車廂深處", 540, 395, 18, 0xffb7c9d4);

        // Exit hatch and the sealed train carriage.
        p.setColor(0xff314657);
        c.drawRoundRect(105, 650, 280, 875, 18, 18, p);
        p.setColor(0xff55d7cc);
        c.drawRoundRect(125, 672, 260, 855, 13, 13, p);
        p.setColor(0xff10202c);
        c.drawRoundRect(139, 686, 246, 840, 9, 9, p);
        neonText(c, "出口", 159, 630, 18, 0xff82f0e5);

        // The carriage is a walkable continuation of the station, not just a choice popup.
        p.setColor(0xff253746);
        c.drawRoundRect(1780, 555, 2635, 1000, 38, 38, p);
        p.setColor(0xff496271);
        c.drawRoundRect(1800, 575, 2615, 980, 30, 30, p);
        p.setColor(0xff132433);
        c.drawRoundRect(1820, 595, 2595, 960, 24, 24, p);
        for (int x = 1840; x < 2580; x += 125) {
            p.setColor(0xff2a4d5d);
            c.drawRoundRect(x, 618, x + 96, 700, 8, 8, p);
            p.setColor(0xff405b6a);
            c.drawRoundRect(x + 8, 782, x + 104, 860, 11, 11, p);
            p.setColor(0xff273d4d);
            c.drawRoundRect(x + 15, 862, x + 97, 901, 7, 7, p);
        }
        p.setColor(0xff58d7cb);
        c.drawRect(1800, 740, 1810, 900, p);
        p.setColor(platform09Puzzle.isTrainDoorUnlocked() ? 0xff45e3d0 : 0xff526b78);
        if (platform09Puzzle.isTrainDoorUnlocked()) {
            c.drawRect(1697, 760, 1712, 900, p);
            c.drawRect(1808, 760, 1823, 900, p);
            neonText(c, "車門已開", 1690, 540, 16, 0xff78f2df);
        } else {
            c.drawRoundRect(1697, 742, 1823, 908, 12, 12, p);
            neonText(c, "車廂封鎖", 1700, 540, 17, 0xff91a6b4);
        }
        neonText(c, "失蹤乘客座位", 1980, 735, 19, 0xffa8d2d8);
        neonText(c, "被刪除的身份仍留在座椅上", 1910, 928, 15, 0xff9db4c0);
        drawTerminal(c, 2460, 820);
        neonText(c, "最終記憶核心", 2390, 940, 17, 0xff7de9df);

        drawPlatformRelay(c, 520, 690, 0);
        drawPlatformRelay(c, 730, 690, 1);
        drawPlatformRelay(c, 940, 690, 2);

        // The wall chronometer carries the clue: restore the missing seven minutes.
        p.setColor(0xff142b3a);
        c.drawRoundRect(1110, 560, 1295, 795, 14, 14, p);
        p.setColor(0xff4d6876);
        c.drawRoundRect(1122, 572, 1283, 783, 10, 10, p);
        p.setColor(0xff091724);
        c.drawCircle(1202, 666, 64, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(5f);
        p.setColor(0xff53dcd0);
        c.drawCircle(1202, 666, 58, p);
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(28f);
        p.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        p.setColor(0xffd7f4f1);
        c.drawText(String.format(Locale.ROOT, "00:%02d", platform09Puzzle.getClockMinute()), 1202, 675, p);
        p.setTextAlign(Paint.Align.LEFT);
        neonText(c, "七分鐘校準器", 1136, 828, 16, 0xff7de9df);

        drawPlatformMemoryNode(c, 1130, 1000, 0);
        drawPlatformMemoryNode(c, 1370, 1000, 1);
        drawPlatformMemoryNode(c, 1500, 520, 2);

        p.setColor(0xff274052);
        c.drawRoundRect(330, 1010, 920, 1100, 13, 13, p);
        neonText(c, "舊時刻表：00:00  →  00:07", 365, 1065, 20, 0xffffbd73);
        neonText(c, "把電力、時間與三段記憶重新接起來", 360, 1138, 16, 0xffb7ccd7);
        drawPlayer(c);
        c.restore();
    }

    private void drawPlatformRelay(Canvas c, float x, float y, int index) {
        boolean on = (platform09Puzzle.getRelayMask() & (1 << index)) != 0;
        p.setColor(0xff152a3a);
        c.drawRoundRect(x - 62, y - 82, x + 62, y + 86, 12, 12, p);
        p.setColor(0xff385363);
        c.drawRoundRect(x - 51, y - 71, x + 51, y + 75, 8, 8, p);
        p.setColor(on ? 0xff56e2c9 : 0xff31414a);
        c.drawRoundRect(x - 33, y - 48, x + 33, y + 8, 9, 9, p);
        p.setColor(on ? 0xfff3fffb : 0xff8a9da7);
        c.drawCircle(x, y - 20, 11, p);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(15f);
        p.setColor(0xffe5f1f4);
        c.drawText("電源 " + (char) ('A' + index), x, y + 35, p);
        p.setTextSize(12f);
        p.setColor(on ? 0xff79f0dc : 0xff9aaeb9);
        c.drawText(on ? "ON" : "OFF", x, y + 58, p);
        p.setTextAlign(Paint.Align.LEFT);
    }

    private void drawPlatformMemoryNode(Canvas c, float x, float y, int index) {
        boolean collected = platform09Puzzle.hasMemoryFragment(index);
        p.setColor(0xff142a3a);
        c.drawRoundRect(x - 50, y - 56, x + 50, y + 62, 10, 10, p);
        p.setColor(0xff365365);
        c.drawRoundRect(x - 40, y - 45, x + 40, y + 50, 8, 8, p);
        p.setColor(collected ? 0xff5ce2cb : 0xff9a73dc);
        c.drawCircle(x, y - 4, 18, p);
        p.setColor(0xff132230);
        c.drawCircle(x, y - 4, 8, p);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(13f);
        p.setColor(0xffe6f1f4);
        c.drawText("記憶 " + (index + 1), x, y + 36, p);
        p.setTextSize(10f);
        p.setColor(collected ? 0xff70eedc : 0xffb8c9d4);
        c.drawText(collected ? "已取回" : "未讀取", x, y + 52, p);
        p.setTextAlign(Paint.Align.LEFT);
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

    private void drawFishingSpot(Canvas c, float x, float y) {
        p.setColor(0xff0b2b40);
        c.drawRoundRect(x + 58f, y + 18f, x + 375f, y + 184f, 16f, 16f, p);
        p.setColor(0xff164c62);
        for (int i = 0; i < 5; i++) {
            float waveY = y + 46f + i * 25f;
            c.drawLine(x + 92f + i * 7f, waveY, x + 330f - i * 9f, waveY, p);
        }
        p.setColor(0xff263b49);
        c.drawRoundRect(x - 92f, y - 18f, x + 92f, y + 28f, 5f, 5f, p);
        p.setColor(0xff8b684c);
        for (int i = 0; i < 7; i++) {
            c.drawRect(x - 82f + i * 25f, y - 14f, x - 78f + i * 25f, y + 24f, p);
        }
        p.setColor(0xff4ab6c3);
        c.drawLine(x - 18f, y - 22f, x + 30f, y - 74f, p);
        c.drawLine(x + 30f, y - 74f, x + 66f, y - 90f, p);
        p.setColor(0xff6be7d6);
        c.drawCircle(x + 68f, y - 90f, 4f, p);
        p.setColor(0x8849b9c9);
        c.drawOval(x + 34f, y + 34f, x + 120f, y + 49f, p);
        c.drawOval(x + 52f, y + 54f, x + 144f, y + 68f, p);
        neonText(c, "舊港釣點", x - 43f, y - 34f, 16f, 0xff74d9d3);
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
        boolean controllerConnected = hasPhysicalController();

        // Exploration HUD: one compact health readout, nothing else.
        p.setColor(0x99071320);
        c.drawRoundRect(18f, 17f, 150f, 43f, 9f, 9f, p);
        p.setColor(0xff344958);
        c.drawRoundRect(25f, 25f, 124f, 33f, 4f, 4f, p);
        p.setColor(playerHealth > 35f ? 0xff55d9c6 : 0xffef7189);
        c.drawRoundRect(25f, 25f, 25f + 99f * playerHealth / 100f, 33f, 4f, 4f, p);
        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        p.setTextSize(10f);
        p.setTextAlign(Paint.Align.RIGHT);
        p.setColor(0xffe6f2f7);
        c.drawText(Math.round(playerHealth) + "%", 141f, 33f, p);
        p.setTextAlign(Paint.Align.LEFT);
        if (inPlatform09) {
            p.setTextSize(11f);
            p.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            p.setColor(0xff8debe2);
            c.drawText("PLATFORM 09", 18f, 62f, p);
        }

        // Touch controls are only rendered when no physical controller is attached.
        if (!controllerConnected && !shopOpen && !dispatchOpen && !mainMenuOpen) {
            float baseX = 84f, baseY = h - 78f;
            p.setColor(0x554a6478);
            c.drawCircle(baseX, baseY, 47f, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.4f);
            p.setColor(0x8873d9d2);
            c.drawCircle(baseX, baseY, 31f, p);
            p.setStyle(Paint.Style.FILL);
            float knobX = baseX + stickX * 23f;
            float knobY = baseY + stickY * 23f;
            p.setColor(0xb844d8cb);
            c.drawCircle(knobX, knobY, 13f, p);

            drawAction(c, w - 64f, h - 70f, 32f, "A", 0);
            drawAction(c, w - 145f, h - 55f, 27f, "B", 0);
            drawAction(c, w - 220f, h - 55f, 25f, "X", 0);
            drawAction(c, w - 282f, h - 55f, 23f, "Y", 0);

            // One small life-menu affordance; dispatch lives inside this menu.
            p.setColor(0x88304458);
            c.drawCircle(w - 34f, 34f, 18f, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.5f);
            p.setColor(0xffa9c9d5);
            for (int i = 0; i < 3; i++) {
                float yy = 28f + i * 6f;
                c.drawLine(w - 42f, yy, w - 26f, yy, p);
            }
            p.setStyle(Paint.Style.FILL);
        }

        if (shopOpen) drawShop(c);
        if (dispatchOpen) drawDispatchPanel(c);
        if (mainMenuOpen) drawMainMenu(c);
        if (endingChoiceOpen) drawEndingChoices(c);

        // Dialogues are shown only after the player actively interacts.
        if (!shopOpen && !dispatchOpen && !mainMenuOpen && !endingChoiceOpen
                && dialogueUntil > SystemClock.uptimeMillis() && !dialogue.isEmpty()) {
            p.setColor(0xe6101d30);
            c.drawRoundRect(18f, h - 118f, w - 18f, h - 22f, 12f, 12f, p);
            p.setTextSize(13f);
            p.setColor(0xfff0f6fb);
            drawWrapped(c, dialogue, 33f, h - 85f, w - 66f, 19f);
        } else if (!shopOpen && !dispatchOpen && toastUntil > SystemClock.uptimeMillis()) {
            p.setColor(0xd90c1c2c);
            c.drawRoundRect(18f, h - 62f, w - 18f, h - 24f, 9f, 9f, p);
            p.setTextSize(11f);
            p.setColor(0xffc4e8e3);
            c.drawText(toast, 30f, h - 39f, p);
        }
    }

    private void openMainMenu() {
        mainMenuOpen = true;
        mainMenuPage = 0;
        mainMenuSelection = 0;
        stickX = 0f;
        stickY = 0f;
        invalidate();
    }

    private void closeMainMenu() {
        mainMenuOpen = false;
        mainMenuPage = 0;
        mainMenuSelection = 0;
        stickX = 0f;
        stickY = 0f;
        invalidate();
    }

    private void drawStationEntrance(Canvas c, float x, float y) {
        p.setColor(0xff182737);
        c.drawRoundRect(x - 48f, y - 36f, x + 48f, y + 42f, 7f, 7f, p);
        p.setColor(0xff30485b);
        c.drawRoundRect(x - 34f, y - 28f, x + 34f, y + 36f, 5f, 5f, p);
        if (rainportMission.isPlatformRevealed()) {
            p.setColor(0xff153f52);
            c.drawRoundRect(x - 24f, y - 18f, x + 24f, y + 36f, 14f, 14f, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2f);
            p.setColor(0xff46d9d0);
            c.drawRoundRect(x - 23f, y - 18f, x + 23f, y + 36f, 14f, 14f, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xff8ef7e9);
            c.drawCircle(x, y + 8f, 4f, p);
            neonText(c, "09", x - 10f, y - 42f, 20f, 0xff78eee1);
        } else {
            p.setColor(0xff60717b);
            c.drawRect(x - 20f, y - 5f, x + 20f, y + 1f, p);
            p.setTextSize(12f);
            p.setColor(0xff9aaab2);
            c.drawText("停運", x - 13f, y - 42f, p);
        }
    }

    private void drawEndingChoices(Canvas c) {
        float left = screenW * 0.5f - 184f;
        float top = screenH * 0.5f - 118f;
        p.setColor(0xe9091521);
        c.drawRoundRect(left - 6f, top - 6f, left + 374f, top + 244f, 16f, 16f, p);
        p.setColor(0xf0132435);
        c.drawRoundRect(left, top, left + 368f, top + 238f, 12f, 12f, p);
        p.setTextSize(16f);
        p.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        p.setColor(0xff83eee1);
        c.drawText("第七分鐘失蹤", left + 18f, top + 27f, p);
        p.setTextSize(10.5f);
        p.setColor(0xffa9c1ce);
        c.drawText("你要如何處理第 09 號月台的記憶？", left + 18f, top + 47f, p);
        String[] labels = {
                "公開廣播｜讓整座街區知道真相",
                "交給診所｜先修復病患身份",
                "交給檔案商｜換取地下情報",
                "自行封存｜保留完整原始證據"
        };
        for (int i = 0; i < labels.length; i++) {
            float rowTop = top + 61f + i * 39f;
            p.setColor(i == endingSelection ? 0xff245466 : 0xff1a2f41);
            c.drawRoundRect(left + 12f, rowTop, left + 356f, rowTop + 32f, 7f, 7f, p);
            p.setTextSize(11.5f);
            p.setColor(i == endingSelection ? 0xfff2ffff : 0xffc5d8e3);
            c.drawText(labels[i], left + 22f, rowTop + 20f, p);
        }
        p.setTextSize(9f);
        p.setColor(0xff8ea8b8);
        c.drawText("搖桿方向選擇 · A 確認 · B 暫不決定", left + 18f, top + 222f, p);
    }

    private void resolveRainportEnding() {
        if (!endingChoiceOpen) return;
        RainportMissingSevenMission.Ending[] endings = RainportMissingSevenMission.Ending.values();
        if (endingSelection < 0 || endingSelection >= endings.length) return;
        rainportMission.resolve(endings[endingSelection]);
        endingChoiceOpen = false;
        switch (rainportMission.getEnding()) {
            case BROADCAST_TO_DISTRICT:
                showDialogue("你把七分鐘的記憶送上公共廣播。夜市的燈一盞盞亮起，居民開始認出那些被刪除的名字。");
                break;
            case HAND_TO_CLINIC:
                showDialogue("你把原始資料交給黎醫師。診所先替病患重建身份，這份信任也開啟了新的醫療調查。");
                break;
            case SELL_TO_UNDERGROUND_ARCHIVIST:
                showDialogue("地下檔案商收下資料副本，答應替你打開失訊層的情報網。雨港的黑市開始記住你的名字。");
                break;
            case KEEP_SEALED:
                showDialogue("你封存了完整記憶，沒有讓任何勢力取得原件。真相還在你手上，代價是暫時獨自承受它。");
                break;
        }
        saveProgress();
        invalidate();
    }

    private int mainMenuItemCount() {
        return mainMenuPage == 0 ? 2 : 3;
    }

    private float mainMenuRowHeight() {
        return Math.min(34f, Math.max(20f, (screenH - 92f - (mainMenuItemCount() - 1) * 6f)
                / mainMenuItemCount()));
    }

    private float mainMenuPanelHeight() {
        return 42f + mainMenuItemCount() * mainMenuRowHeight()
                + (mainMenuItemCount() - 1) * 6f + 24f;
    }

    private float mainMenuPanelTop() {
        return Math.max(6f, (screenH - mainMenuPanelHeight()) * 0.5f);
    }

    private float mainMenuRowTop(int index) {
        return mainMenuPanelTop() + 42f + index * (mainMenuRowHeight() + 6f);
    }

    private void drawMainMenu(Canvas c) {
        float left = screenW * 0.5f - 140f;
        float top = mainMenuPanelTop();
        float height = mainMenuPanelHeight();
        float rowHeight = mainMenuRowHeight();
        String[] labels = mainMenuPage == 0
                ? new String[] {"生活技能", "返回街區"}
                : new String[] {"24 小時工作委託", "Switch 遊戲工具箱", "返回上層"};
        p.setColor(0xb9071420);
        c.drawRoundRect(left - 7f, top - 6f, left + 287f, top + height + 5f, 15f, 15f, p);
        p.setColor(0xf0142232);
        c.drawRoundRect(left, top, left + 280f, top + height, 12f, 12f, p);
        p.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        p.setTextSize(16f);
        p.setColor(0xffd8efee);
        c.drawText(mainMenuPage == 0 ? "生活與城市" : "生活技能", left + 18f, top + 23f, p);
        p.setTextSize(9f);
        p.setColor(0xff9fb8c6);
        c.drawText(mainMenuPage == 0 ? "探索、成長與實用服務" : "遊戲是主體，工具是生活的一部分", left + 18f, top + 36f, p);
        for (int i = 0; i < labels.length; i++) {
            float rowTop = mainMenuRowTop(i);
            p.setColor(i == mainMenuSelection ? 0xff245065 : 0xff192d40);
            c.drawRoundRect(left + 10f, rowTop, left + 270f, rowTop + rowHeight, 7f, 7f, p);
            p.setTextSize(Math.min(13.5f, Math.max(10.5f, rowHeight * 0.42f)));
            p.setColor(i == mainMenuSelection ? 0xfff2ffff : 0xffc5d8e2);
            c.drawText(labels[i], left + 22f, rowTop + rowHeight * 0.68f, p);
        }
        p.setTextSize(8f);
        p.setColor(0xff8ea8b8);
        c.drawText("方向選擇 · A 確認 · B 返回", left + 18f, top + height - 8f, p);
    }

    private void performMainMenuSelection() {
        if (!mainMenuOpen) return;
        if (mainMenuPage == 0) {
            if (mainMenuSelection == 0) {
                mainMenuPage = 1;
                mainMenuSelection = 0;
                invalidate();
            } else {
                closeMainMenu();
            }
            return;
        }

        if (mainMenuSelection == 0) {
            closeMainMenu();
            openLocalDispatch();
        } else if (mainMenuSelection == 1) {
            closeMainMenu();
            openPracticalTools();
        } else {
            mainMenuPage = 0;
            mainMenuSelection = 0;
            invalidate();
        }
    }

    private void openPracticalTools() {
        Context context = getContext();
        if (!(context instanceof Activity)) {
            showToast("目前無法開啟實用工具箱。");
            invalidate();
            return;
        }
        Intent intent = new Intent(context, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra("open_life_tools", true);
        context.startActivity(intent);
        ((Activity) context).finish();
    }

    private void drawAction(Canvas c, float x, float y, float r, String label, int ignoredColor) {
        p.setColor(0x99324758);
        c.drawCircle(x, y, r + 3f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.4f);
        p.setColor(0xaa78dcd3);
        c.drawCircle(x, y, r, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xffe8f5f5);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        p.setTextSize(r * 0.62f);
        c.drawText(label, x, y + r * 0.22f, p);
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
        if (shopOpen) { shopOpen = false; showToast("已離開補給攤"); invalidate(); return; }
        if (inPlatform09) {
            interactPlatform09();
            return;
        }
        float dStation = distance(playerX, playerY, 3740, 915);
        if (dStation < 205f) {
            if (!rainportMission.isPlatformRevealed()) {
                showDialogue("舊地鐵已停運。封鎖門後只有潮濕的軌道聲；你還沒有足夠線索證明這裡曾經有第 09 號月台。");
            } else {
                enterPlatform09();
            }
            return;
        }
        float dFishing = distance(playerX, playerY, 2680, 1390);
        if (dFishing < 190f) {
            interactFishingSpot();
            return;
        }
        float dWhisper = distance(playerX, playerY, 690, 990);
        float dDoctor = distance(playerX, playerY, 1120, 1000);
        float dMerchant = distance(playerX, playerY, 1680, 1000);
        float dTerminal = distance(playerX, playerY, 2350, 980);
        if (dWhisper < 180f) {
            if (rainportMission.getEnding() == RainportMissingSevenMission.Ending.BROADCAST_TO_DISTRICT) {
                showDialogue("霧雀：整座夜市都聽見那段廣播了。至少這一次，城市沒能替所有人決定該記得什麼。");
            } else if (rainportMission.getEnding() == RainportMissingSevenMission.Ending.KEEP_SEALED) {
                showDialogue("霧雀：你把原件留在自己手上？小心，知道真相的人，有時比說出真相的人更危險。");
            } else if (questStage == 0) {
                questStage = 1;
                showDialogue("霧雀：你的身份紀錄每天都會缺失七分鐘。去查貨櫃旁的資料終端，別相信官方時間戳。");
                showToast("取得線索：七分鐘缺口");
            } else {
                showDialogue("霧雀：訊號不是從網路外面進來的，而是從城市自己的記憶層滲出。");
            }
            saveProgress();
        } else if (dDoctor < 180f) {
            if (rainportMission.getEnding()
                    == RainportMissingSevenMission.Ending.HAND_TO_CLINIC) {
                showDialogue("黎醫師：我們已經開始重建病患的身份索引。有人醒來後記得的第一件事，是自己原本有一個家。");
            } else if (sideQuestStage == 0) {
                sideQuestStage = 1;
                showDialogue("黎醫師：診所的急救藥包快用完了。季衡的攤位還有存貨，買一份帶回來，我會支付補給報酬。");
                showToast("支線接取：診所補給");
                saveProgress();
            } else if (sideQuestStage == 1 && medkits > 0) {
                medkits--;
                sideQuestStage = 2;
                credits += 55;
                showDialogue("黎醫師：這批藥包救了診所的急用。收下 55 CRED，記住，真正的補給線比武器更重要。");
                showToast("支線完成 · +55 CRED");
                saveProgress();
            } else if (sideQuestStage == 1) {
                showDialogue("黎醫師：先去找季衡購買一份醫療包，再帶回診所。缺貨的病患等不了太久。");
            } else if (questStage >= 1
                    && !rainportMission.hasEvidence(RainportMissingSevenMission.Evidence.PATIENT_RECORD)) {
                rainportMission.recordEvidence("rainport-clinic-monitor-v1",
                        RainportMissingSevenMission.Evidence.PATIENT_RECORD);
                showDialogue("黎醫師：病患監測紀錄顯示，七分鐘內仍有心跳，但身份資料被清空。我把錄音交給你保管。");
                showToast("取得證據：診所病患監測");
                saveProgress();
            } else {
                showDialogue("黎醫師：診所已收到補給。雨港這一帶還有很多人需要幫助。");
            }
        } else if (dMerchant < 180f) {
            if (rainportMission.getEnding()
                    == RainportMissingSevenMission.Ending.SELL_TO_UNDERGROUND_ARCHIVIST) {
                showDialogue("季衡：檔案商已經把你的名字放進地下名冊。往後有些貨，不會出現在公開貨單上。");
                return;
            }
            shopOpen = true;
            shopSelection = 0;
            dialogue = "";
            showToast("季衡的折疊補給攤 · 有限庫存");
            invalidate();
        } else if (dTerminal < 190f) {
            if (questStage >= 1) {
                questStage = 2;
                if (!rainportMission.hasEvidence(RainportMissingSevenMission.Evidence.RELAY_LOG)) {
                    rainportMission.recordEvidence("rainport-relay-terminal-v1",
                            RainportMissingSevenMission.Evidence.RELAY_LOG);
                }
                if (!mainRewardClaimed) {
                    credits += 80;
                    mainRewardClaimed = true;
                }
                showDialogue("資料終端：找到被覆寫的七分鐘記錄。時間戳指向不存在的第 09 號月台。已記錄技術證據，取得 80 CRED 調查報酬。");
                showToast("主線更新 · +80 CRED");
            } else {
                showDialogue("終端需要情報授權。先和街角的情報跑者交談。");
            }
            saveProgress();
        } else {
            showDialogue("附近沒有可互動目標。觀察招牌、人物和環境線索，自己尋找路線。");
        }
    }

    private void enterPlatform09() {
        returnWorldX = playerX;
        returnWorldY = playerY;
        inPlatform09 = true;
        // Spawn beyond the exit interaction radius so the first A press cannot eject the player.
        playerX = 400f;
        playerY = 780f;
        stickX = 0f;
        stickY = 0f;
        velocityX = 0f;
        velocityY = 0f;
        showDialogue("封鎖門在身後落下。雨聲消失了，只剩列車供電的低鳴。電源、時鐘和三段失落記憶，仍卡在這裡。");
        saveProgress();
        invalidate();
    }

    private void leavePlatform09() {
        inPlatform09 = false;
        playerX = returnWorldX;
        playerY = returnWorldY;
        stickX = 0f;
        stickY = 0f;
        velocityX = 0f;
        velocityY = 0f;
        showToast("已返回雨港街區。");
        saveProgress();
        invalidate();
    }

    private void backOrCancel() {
        if (inPlatform09) {
            leavePlatform09();
            return;
        }
        if (fishingActive) {
            fishingActive = false;
            fishingBiteReady = false;
            showToast("已收起魚線。");
            invalidate();
        }
    }

    private void interactPlatform09() {
        if (distance(playerX, playerY, 190f, 760f) < 155f) {
            leavePlatform09();
            return;
        }

        float[] relayX = {520f, 730f, 940f};
        int nearestRelay = -1;
        float nearestRelayDistance = Float.MAX_VALUE;
        for (int i = 0; i < relayX.length; i++) {
            float d = distance(playerX, playerY, relayX[i], 690f);
            if (d < nearestRelayDistance) { nearestRelayDistance = d; nearestRelay = i; }
        }
        if (nearestRelay >= 0 && nearestRelayDistance < 150f) {
            boolean aligned = platform09Puzzle.toggleRelay(nearestRelay);
            if (aligned) {
                showDialogue("三路電源回到正確相位。舊列車的車廂燈逐盞亮起。");
            } else {
                showToast("電源 " + (char) ('A' + nearestRelay) + " 已切換。牆上記號要求 A、C 接通，B 斷開。");
            }
            saveProgress();
            invalidate();
            return;
        }

        if (distance(playerX, playerY, 1202f, 666f) < 165f) {
            boolean aligned = platform09Puzzle.advanceClockDial();
            if (aligned) {
                showDialogue("時間校準完成：00:07。城市的時鐘終於承認，那七分鐘真的存在過。");
            } else {
                showToast("校準器目前是 00:" + String.format(Locale.ROOT, "%02d", platform09Puzzle.getClockMinute()) + "。線索指向 00:07。");
            }
            saveProgress();
            invalidate();
            return;
        }

        float[] memoryX = {1130f, 1370f, 1500f};
        float[] memoryY = {1000f, 1000f, 520f};
        int nearestMemory = -1;
        float nearestMemoryDistance = Float.MAX_VALUE;
        for (int i = 0; i < memoryX.length; i++) {
            float d = distance(playerX, playerY, memoryX[i], memoryY[i]);
            if (d < nearestMemoryDistance) { nearestMemoryDistance = d; nearestMemory = i; }
        }
        if (nearestMemory >= 0 && nearestMemoryDistance < 145f) {
            boolean collected = platform09Puzzle.collectMemoryFragment(nearestMemory);
            if (collected) {
                showDialogue("記憶片段 " + (nearestMemory + 1) + " 已取回。三段殘缺影像開始拼合成同一列車乘客名單。");
            } else {
                showToast("這段記憶已經收進你的本機檔案。");
            }
            saveProgress();
            invalidate();
            return;
        }

        if (distance(playerX, playerY, 1755f, 820f) < 190f) {
            if (!platform09Puzzle.isTrainDoorUnlocked()) {
                showDialogue("車廂封鎖尚未解除。電源相位、00:07 校準與三段乘客記憶，缺一不可。");
            } else {
                showToast("車門已開。走進車廂，看看那些被刪除的座位。");
            }
            invalidate();
            return;
        }

        if (distance(playerX, playerY, 2460f, 820f) < 190f) {
            if (!platform09Puzzle.isTrainDoorUnlocked()) {
                showDialogue("記憶核心沒有供電。先完成月台的三組修復。");
            } else if (rainportMission.getEnding() == null) {
                endingChoiceOpen = true;
                endingSelection = 0;
                stickX = 0f;
                stickY = 0f;
                dialogue = "";
                dialogueUntil = 0L;
            } else {
                showDialogue("你已經決定這段記憶的去向。座椅上的乘客殘像仍在慢慢淡去。");
            }
            invalidate();
            return;
        }

        showDialogue("沿著月台走，檢查三路電源、00:07 時鐘與記憶匣；車門打開後，親自走進列車深處。");
    }

    private void interactFishingSpot() {
        long now = SystemClock.uptimeMillis();
        if (!fishingActive) {
            fishingActive = true;
            fishingBiteReady = false;
            int positionSeed = Math.abs(((int) playerX * 31 + (int) playerY * 17) % 1800);
            fishingBiteAt = now + 3000L + positionSeed;
            fishingBiteExpiresAt = 0L;
            showToast("魚線入水……聽水聲等候魚訊。");
            return;
        }
        if (!fishingBiteReady) {
            showToast("魚線仍在水中，先等魚咬鉤。");
            return;
        }
        if (now > fishingBiteExpiresAt) {
            fishingActive = false;
            fishingBiteReady = false;
            showToast("太慢了，魚已脫鉤。");
            return;
        }

        fishingActive = false;
        fishingBiteReady = false;
        if (questStage >= 1
                && !rainportMission.hasEvidence(RainportMissingSevenMission.Evidence.FISHING_ID)) {
            rainportMission.recordEvidence("rainport-fishing-id-tag-v1",
                    RainportMissingSevenMission.Evidence.FISHING_ID);
            showDialogue("你從魚腹纏住的舊識別牌上讀到一個名字。這個人七分鐘前明明已被系統註銷，港區水流卻把他的身份牌帶回來。");
            showToast("釣獲成功 · 取得額外證據");
        } else {
            showDialogue("你拉起一尾港灣銀魚。雨停前，還有時間再試一次。");
            showToast("釣獲成功 · 港灣銀魚");
        }
        saveProgress();
    }

    private void attack() {
        if (droneHealth <= 0f) {
            showToast("這台巡邏機械已停止運作。");
            return;
        }
        float distance = distance(playerX, playerY, 3240, 1000);
        if (distance > 620f) {
            showToast("巡邏機械超出射程。靠近後再攻擊。");
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (now - lastAttackAt < 420L) return;
        lastAttackAt = now;
        int damage;
        if (distance > 220f) {
            if (ammo <= 0) { showToast("彈藥不足。到季衡的補給攤購買彈藥。"); return; }
            ammo--;
            damage = 28;
            showToast("脈衝射擊命中 · 彈藥 -1");
        } else {
            damage = 34;
            showToast("近距離電弧打擊命中");
        }
        droneHealth = Math.max(0f, droneHealth - damage);
        if (droneHealth <= 0f) {
            credits += 12;
            showDialogue("巡邏機械失去動力。回收感測模組，取得 12 CRED 殘骸回收報酬（原型掉落，不可交易）。");
            showToast("敵人已擊敗 · +12 CRED");
        } else {
            showToast("命中巡邏機械 · 剩餘結構完整度 " + Math.round(droneHealth) + "%");
        }
        saveProgress();
    }

    private void useMedkit() {
        if (playerHealth >= 100f) { showToast("生命值充足，不需要使用醫療包。"); return; }
        if (medkits <= 0) { showToast("沒有醫療包。可向季衡購買補給。"); return; }
        medkits--;
        playerHealth = Math.min(100f, playerHealth + 30f);
        showToast("使用醫療包 · 生命值 " + Math.round(playerHealth) + "%");
        saveProgress();
    }

    private void drawShop(Canvas c) {
        float left = screenW * 0.5f - 176f;
        float top = screenH * 0.5f - 126f;
        p.setColor(0xaa020914);
        c.drawRect(0, 0, screenW, screenH, p);
        p.setColor(0xf0112033);
        c.drawRoundRect(left, top, left + 352f, top + 252f, 15f, 15f, p);
        p.setColor(0xff40e4d5);
        p.setTextSize(18f);
        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        c.drawText("季衡的折疊補給攤", left + 18f, top + 28f, p);
        p.setTextSize(12f);
        p.setColor(0xffd7e6f2);
        c.drawText("CRED " + credits + "  ·  有限庫存，售完不會自動刷新", left + 18f, top + 49f, p);
        drawShopRow(c, left, top + 62f, 0, "急救醫療包", "35 CRED · 恢復 30 生命", shopMedkitStock, 35);
        drawShopRow(c, left, top + 116f, 1, "脈衝彈藥包", "25 CRED · 補充 8 發", shopAmmoStock, 25);
        drawShopRow(c, left, top + 170f, 2, "街區轉運票", "60 CRED · 已探索站點使用", shopTicketStock, 60);
        p.setTextSize(11f);
        p.setColor(0xffaac0d2);
        c.drawText("觸控選購 · 手把 A 購買 / B 關閉 · 點右上角離開", left + 18f, top + 239f, p);
        p.setColor(0xffeab36c);
        c.drawText("×", left + 322f, top + 29f, p);
    }

    private void drawShopRow(Canvas c, float left, float top, int index, String name, String desc, int stock, int price) {
        float rowTop = top;
        p.setColor(index == shopSelection ? 0xff24485a : 0xff182d41);
        c.drawRoundRect(left + 12f, rowTop, left + 340f, rowTop + 46f, 8f, 8f, p);
        p.setTextSize(14f);
        p.setColor(Color.WHITE);
        c.drawText(name, left + 22f, rowTop + 18f, p);
        p.setTextSize(10.5f);
        p.setColor(0xffb5c9d9);
        c.drawText(desc + " · 庫存 " + stock, left + 22f, rowTop + 36f, p);
        p.setTextSize(11f);
        p.setColor(credits >= price && stock > 0 ? 0xff70edc8 : 0xffff8d9d);
        c.drawText(stock <= 0 ? "售完" : "購買", left + 298f, rowTop + 27f, p);
    }

    private void purchaseMerchantItem(int index) {
        int price;
        boolean unlockedCargoEvidence = false;
        if (index == 0) {
            price = 35;
            if (shopMedkitStock <= 0) { showToast("醫療包已售完。"); return; }
            if (credits < price) { showToast("CRED 不足，還需要 " + (price - credits) + "。"); return; }
            shopMedkitStock--;
            medkits++;
        } else if (index == 1) {
            price = 25;
            if (shopAmmoStock <= 0) { showToast("彈藥包已售完。"); return; }
            if (credits < price) { showToast("CRED 不足，還需要 " + (price - credits) + "。"); return; }
            shopAmmoStock--;
            ammo += 8;
        } else {
            price = 60;
            if (shopTicketStock <= 0) { showToast("轉運票已售完。"); return; }
            if (credits < price) { showToast("CRED 不足，還需要 " + (price - credits) + "。"); return; }
            shopTicketStock--;
            transitTickets++;
            if (questStage >= 1
                    && !rainportMission.hasEvidence(RainportMissingSevenMission.Evidence.CARGO_MANIFEST)) {
                rainportMission.recordEvidence("rainport-cargo-ticket-ledger-v1",
                        RainportMissingSevenMission.Evidence.CARGO_MANIFEST);
                unlockedCargoEvidence = true;
            }
        }
        credits -= price;
        showToast(unlockedCargoEvidence
                ? "購買成功 · -60 CRED · 取得貨運帳本線索"
                : "購買成功 · -" + price + " CRED");
        saveProgress();
        invalidate();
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
        if (endingChoiceOpen) {
            if (down && (code == KeyEvent.KEYCODE_BUTTON_B || code == KeyEvent.KEYCODE_ESCAPE)) {
                endingChoiceOpen = false;
                invalidate();
                return true;
            }
            if (down && (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_W)) {
                endingSelection = (endingSelection + 3) % 4;
                invalidate();
                return true;
            }
            if (down && (code == KeyEvent.KEYCODE_DPAD_DOWN || code == KeyEvent.KEYCODE_S)) {
                endingSelection = (endingSelection + 1) % 4;
                invalidate();
                return true;
            }
            if (down && (code == KeyEvent.KEYCODE_BUTTON_A || code == KeyEvent.KEYCODE_ENTER)) {
                resolveRainportEnding();
                return true;
            }
            return true;
        }
        if (mainMenuOpen) {
            if (down && (code == KeyEvent.KEYCODE_BUTTON_B || code == KeyEvent.KEYCODE_ESCAPE
                    || code == KeyEvent.KEYCODE_BUTTON_START || code == KeyEvent.KEYCODE_MENU)) {
                if (mainMenuPage == 1 && (code == KeyEvent.KEYCODE_BUTTON_B || code == KeyEvent.KEYCODE_ESCAPE)) {
                    mainMenuPage = 0;
                    mainMenuSelection = 0;
                    invalidate();
                } else {
                    closeMainMenu();
                }
                return true;
            }
            if (down && (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_W)) {
                int count = mainMenuPage == 0 ? 2 : 3;
                mainMenuSelection = (mainMenuSelection + count - 1) % count;
                invalidate();
                return true;
            }
            if (down && (code == KeyEvent.KEYCODE_DPAD_DOWN || code == KeyEvent.KEYCODE_S)) {
                int count = mainMenuPage == 0 ? 2 : 3;
                mainMenuSelection = (mainMenuSelection + 1) % count;
                invalidate();
                return true;
            }
            if (down && (code == KeyEvent.KEYCODE_BUTTON_A || code == KeyEvent.KEYCODE_ENTER)) {
                performMainMenuSelection();
                return true;
            }
            return true;
        }
        if (dispatchOpen) {
            if (down && (code == KeyEvent.KEYCODE_BUTTON_B || code == KeyEvent.KEYCODE_ESCAPE)) {
                dispatchOpen = false; invalidate(); return true;
            }
            if (down && (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_W)) {
                dispatchSelection = Math.max(0, dispatchSelection - 1); invalidate(); return true;
            }
            if (down && (code == KeyEvent.KEYCODE_DPAD_DOWN || code == KeyEvent.KEYCODE_S)) {
                dispatchSelection = Math.min(2, dispatchSelection + 1); invalidate(); return true;
            }
            if (down && (code == KeyEvent.KEYCODE_BUTTON_A || code == KeyEvent.KEYCODE_ENTER)) {
                performLocalDispatchTap(); return true;
            }
            return true;
        }
        if (shopOpen) {
            if (down && (code == KeyEvent.KEYCODE_BUTTON_B || code == KeyEvent.KEYCODE_ESCAPE)) {
                shopOpen = false; invalidate(); return true;
            }
            if (down && (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_W)) {
                shopSelection = Math.max(0, shopSelection - 1); invalidate(); return true;
            }
            if (down && (code == KeyEvent.KEYCODE_DPAD_DOWN || code == KeyEvent.KEYCODE_S)) {
                shopSelection = Math.min(2, shopSelection + 1); invalidate(); return true;
            }
            if (down && (code == KeyEvent.KEYCODE_BUTTON_A || code == KeyEvent.KEYCODE_ENTER)) {
                purchaseMerchantItem(shopSelection); return true;
            }
            return true;
        }
        if (down && (code == KeyEvent.KEYCODE_BUTTON_B || code == KeyEvent.KEYCODE_ESCAPE)) {
            backOrCancel();
            return true;
        }
        if (code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_A) { stickX = down ? -1f : 0f; return true; }
        if (code == KeyEvent.KEYCODE_DPAD_RIGHT || code == KeyEvent.KEYCODE_D) { stickX = down ? 1f : 0f; return true; }
        if (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_W) { stickY = down ? -1f : 0f; return true; }
        if (code == KeyEvent.KEYCODE_DPAD_DOWN || code == KeyEvent.KEYCODE_S) { stickY = down ? 1f : 0f; return true; }
        if (down && (code == KeyEvent.KEYCODE_BUTTON_START || code == KeyEvent.KEYCODE_MENU)) {
            openMainMenu();
            return true;
        }
        if (down && (code == KeyEvent.KEYCODE_BUTTON_A || code == KeyEvent.KEYCODE_ENTER)) { interact(); return true; }
        if (down && (code == KeyEvent.KEYCODE_BUTTON_X || code == KeyEvent.KEYCODE_BUTTON_R1
                || code == KeyEvent.KEYCODE_BUTTON_R2 || code == KeyEvent.KEYCODE_SPACE)) { attack(); return true; }
        if (down && code == KeyEvent.KEYCODE_BUTTON_Y) { useMedkit(); return true; }
        return false;
    }

    @Override public boolean onGenericMotionEvent(MotionEvent e) {
        if (shopOpen || dispatchOpen || mainMenuOpen || endingChoiceOpen) return true;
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

        if (endingChoiceOpen) {
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                float left = screenW * 0.5f - 184f;
                float top = screenH * 0.5f - 118f;
                if (x >= left + 12f && x <= left + 356f
                        && y >= top + 61f && y <= top + 217f) {
                    endingSelection = Math.max(0, Math.min(3, (int) ((y - top - 61f) / 39f)));
                    resolveRainportEnding();
                } else if (x < left || x > left + 368f || y < top || y > top + 238f) {
                    endingChoiceOpen = false;
                    invalidate();
                }
            }
            return true;
        }

        if (mainMenuOpen) {
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                float left = screenW * 0.5f - 140f;
                float top = mainMenuPanelTop();
                float height = mainMenuPanelHeight();
                float rowHeight = mainMenuRowHeight();
                int count = mainMenuItemCount();
                boolean hitRow = false;
                for (int i = 0; i < count; i++) {
                    float rowTop = mainMenuRowTop(i);
                    if (x >= left + 10f && x <= left + 270f
                            && y >= rowTop && y <= rowTop + rowHeight) {
                        mainMenuSelection = i;
                        performMainMenuSelection();
                        hitRow = true;
                        break;
                    }
                }
                if (!hitRow && (x < left || x > left + 280f || y < top || y > top + height)) {
                    if (mainMenuPage == 1) {
                        mainMenuPage = 0;
                        mainMenuSelection = 0;
                        invalidate();
                    } else {
                        closeMainMenu();
                    }
                }
            }
            return true;
        }

        if (dispatchOpen) {
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                int index = e.getActionIndex();
                x = e.getX(index) / density;
                y = e.getY(index) / density;
                handleDispatchTouch(x, y);
            }
            return true;
        }

        if (shopOpen) {
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                int index = e.getActionIndex();
                x = e.getX(index) / density;
                y = e.getY(index) / density;
                float left = screenW * 0.5f - 176f;
                float top = screenH * 0.5f - 126f;
                if (x >= left + 302f && x <= left + 348f && y >= top && y <= top + 44f) {
                    shopOpen = false; invalidate(); return true;
                }
                for (int row = 0; row < 3; row++) {
                    float rowTop = top + 62f + row * 54f;
                    if (x >= left + 12f && x <= left + 340f && y >= rowTop && y <= rowTop + 46f) {
                        shopSelection = row;
                        purchaseMerchantItem(row);
                        return true;
                    }
                }
            }
            return true;
        }

        // Do not let stray screen taps fight a connected physical controller.
        if (hasPhysicalController()) return true;

        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            int index = e.getActionIndex();
            int id = e.getPointerId(index);
            x = e.getX(index) / density;
            y = e.getY(index) / density;
            if (hitCircle(x, y, screenW - 34f, 34f, 24f)) {
                openMainMenu();
                return true;
            }
            if (x < screenW * 0.46f && y > screenH * 0.53f && joystickPointer == -1) {
                joystickActive = true;
                joystickPointer = id;
                stickDownX = x;
                stickDownY = y;
                updateStick(x, y);
                return true;
            }
            if (hitCircle(x, y, screenW - 64, screenH - 70, 46)) { interact(); return true; }
            if (hitCircle(x, y, screenW - 145, screenH - 55, 40)) { backOrCancel(); return true; }
            if (hitCircle(x, y, screenW - 220, screenH - 55, 38)) { attack(); return true; }
            if (hitCircle(x, y, screenW - 282, screenH - 55, 35)) { useMedkit(); return true; }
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


    private void loadLocalDispatch() {
        try {
            byte[] saved = AndroidLocalSaveVault.load(getContext(), "daily_dispatch");
            dispatchLedger = saved == null ? new LocalDispatchLedger() : LocalDispatchLedger.decode(saved);
        } catch (Exception failure) {
            // Fail closed: never replace an unreadable encrypted ledger with a fresh balance.
            dispatchLedger = new LocalDispatchLedger();
            dispatchLocked = true;
            dispatchLockMessage = "派工資料驗證失敗，收益已鎖定；不會重置或補發。";
        }
    }

    private void persistLocalDispatch(byte[] rollbackSnapshot) {
        try {
            AndroidLocalSaveVault.save(
                    getContext(), "daily_dispatch", dispatchLedger.encode(), dispatchLedger.getRevision());
        } catch (Exception failure) {
            dispatchLedger = LocalDispatchLedger.decode(rollbackSnapshot);
            dispatchLocked = true;
            dispatchLockMessage = "安全存檔失敗，派工已暫停，沒有發放本輪收益。";
        }
    }

    private void openLocalDispatch() {
        if (shopOpen) shopOpen = false;
        dispatchOpen = true;
        dispatchSelection = 0;
        invalidate();
    }

    private void performLocalDispatchTap() {
        if (dispatchLocked) {
            showToast(dispatchLockMessage.isEmpty() ? "派工資料無法驗證，暫停收益。" : dispatchLockMessage);
            invalidate();
            return;
        }
        long now = System.currentTimeMillis();
        if (dispatchLedger.isActive() && now < dispatchLedger.getLastObservedEpochMs()) {
            showToast("偵測到系統時間倒退，派工暫停；請恢復正確時間。");
            invalidate();
            return;
        }
        if (dispatchLedger.isActive() && dispatchLedger.remainingMs(now) > 0L) {
            showToast("派工尚未完成，倒數結束後再回來領取。");
            invalidate();
            return;
        }

        byte[] before = dispatchLedger.encode();
        LocalIdleEconomy.JobType selected = basicDispatchJobs()[dispatchSelection];
        LocalDispatchLedger.TapOutcome outcome = dispatchLedger.tap(
                selected, now, LocalProgressionBenefits.starter());
        if (outcome.isBlockedByClockRollback()) {
            showToast("偵測到系統時間倒退，沒有發放收益。");
            invalidate();
            return;
        }
        persistLocalDispatch(before);
        if (dispatchLocked) {
            showToast(dispatchLockMessage);
        } else if (outcome.isClaimed()) {
            showToast("領取 +" + outcome.getCredGranted() + " Local CRED · "
                    + dispatchResourceName(outcome.getResourceGranted()) + " +" + outcome.getResourceAmount()
                    + " · 已開始下一輪 24 小時派工");
        } else if (outcome.isStarted()) {
            showToast("派工已開始 · 24 小時後回來點一次領取");
        }
        invalidate();
    }

    private void handleDispatchTouch(float x, float y) {
        float left = dispatchPanelLeft();
        float top = dispatchPanelTop();
        float width = dispatchPanelWidth();
        float height = dispatchPanelHeight();
        if (x >= left + width - 54f && x <= left + width - 12f
                && y >= top + 8f && y <= top + 48f) {
            dispatchOpen = false;
            invalidate();
            return;
        }
        for (int i = 0; i < 3; i++) {            float rowTop = top + 160f + i * 41f;
            if (x >= left + 14f && x <= left + width - 14f
                    && y >= rowTop && y <= rowTop + 35f) {
                dispatchSelection = i;
                invalidate();
                return;
            }
        }
        float actionTop = top + height - 45f;
        if (x >= left + 14f && x <= left + width - 14f
                && y >= actionTop && y <= actionTop + 36f) {
            performLocalDispatchTap();
        }
    }

    private void drawDispatchEntry(Canvas c) {
        float left = screenW - 150f;
        float top = 108f;
        p.setColor(0xe9122638);
        c.drawRoundRect(left, top, screenW - 18f, top + 42f, 9f, 9f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.4f);
        p.setColor(0xff4edfd3);
        c.drawRoundRect(left, top, screenW - 18f, top + 42f, 9f, 9f, p);
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        p.setTextSize(13f);
        p.setColor(0xffb7fff5);
        c.drawText("24H 派工", (left + screenW - 18f) * 0.5f, top + 26f, p);
        p.setTextAlign(Paint.Align.LEFT);
        if (dispatchLedger != null && !dispatchLocked
                && dispatchLedger.isActive()
                && dispatchLedger.remainingMs(System.currentTimeMillis()) == 0L) {
            p.setColor(0xffffc36b);
            c.drawCircle(screenW - 28f, top + 8f, 5f, p);
        }
    }

    private float dispatchPanelWidth() {
        return Math.min(520f, Math.max(300f, screenW - 32f));
    }

    private float dispatchPanelHeight() {
        return Math.min(430f, Math.max(330f, screenH - 24f));
    }

    private float dispatchPanelLeft() {
        return (screenW - dispatchPanelWidth()) * 0.5f;
    }

    private float dispatchPanelTop() {
        return (screenH - dispatchPanelHeight()) * 0.5f;
    }

    private static LocalIdleEconomy.JobType[] basicDispatchJobs() {
        return new LocalIdleEconomy.JobType[] {
                LocalIdleEconomy.JobType.SALVAGE_RUN,
                LocalIdleEconomy.JobType.ROOFTOP_GARDEN,
                LocalIdleEconomy.JobType.NEIGHBORHOOD_COURIER
        };
    }

    private static String dispatchJobName(LocalIdleEconomy.JobType job) {
        switch (job) {
            case SALVAGE_RUN: return "拆解回收";
            case ROOFTOP_GARDEN: return "屋頂共生菜園";
            case NEIGHBORHOOD_COURIER: return "街區補給跑腿";
            default: return "進階工作";
        }
    }

    private static String dispatchResourceName(LocalIdleEconomy.Resource resource) {
        if (resource == null) return "未知素材";
        switch (resource) {
            case SCRAP: return "廢料";
            case HERB: return "共生草藥";
            case COURIER_STAMP: return "補給印記";
            case DATA_SHARD: return "資料碎片";
            case RELIC_DUST: return "遺跡塵";
            case MECH_PART: return "機械零件";
            case BIO_SAMPLE: return "共生樣本";
            case ANOMALY_FRAGMENT: return "異常碎片";
            case MEMORY_ECHO: return "記憶回聲";
            default: return "無";
        }
    }

    private String formatDispatchTime(long remainingMs) {
        long seconds = Math.max(0L, remainingMs / 1000L);
        long hours = seconds / 3600L;
        long minutes = (seconds % 3600L) / 60L;
        long rest = seconds % 60L;
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, rest);
    }

    private void drawDispatchPanel(Canvas c) {
        float left = dispatchPanelLeft();
        float top = dispatchPanelTop();
        float width = dispatchPanelWidth();
        float height = dispatchPanelHeight();
        long now = System.currentTimeMillis();

        p.setColor(0xe6000710);
        c.drawRect(0f, 0f, screenW, screenH, p);
        p.setColor(0xf0112033);
        c.drawRoundRect(left, top, left + width, top + height, 18f, 18f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.5f);
        p.setColor(0xff3ce2d6);
        c.drawRoundRect(left, top, left + width, top + height, 18f, 18f, p);
        p.setStyle(Paint.Style.FILL);

        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        p.setTextSize(18f);
        p.setColor(0xff7af3e8);
        c.drawText("本地生活台 · 24 小時派工", left + 20f, top + 30f, p);
        String status;
        long remaining = dispatchLedger.remainingMs(now);
        if (dispatchLocked) {
            status = dispatchLockMessage;
        } else if (dispatchLedger.isActive() && now < dispatchLedger.getLastObservedEpochMs()) {
            status = "偵測到系統時間倒退，派工收益已鎖定";
        } else if (!dispatchLedger.isActive()) {
            status = "尚未開始派工 · 第一次點擊開始 24 小時工作";
        } else if (remaining == 0L) {
            status = "工作已完成 · 回來點一次領取，再選擇下一輪工作";
        } else {
            status = "工作進行中 · 剩餘 " + formatDispatchTime(remaining);
        }
        p.setTextSize(12f);
        p.setColor(remaining == 0L && dispatchLedger.isActive()
                ? 0xffffc36b : 0xffb8cbd9);
        c.drawText(status, left + 20f, top + 78f, p);

        p.setColor(0xff243b4e);
        c.drawRoundRect(left + 20f, top + 91f, left + width - 20f, top + 99f, 5f, 5f, p);
        if (dispatchLedger.isActive()) {
            float progress = 1f - Math.min(1f,
                    remaining / (float) LocalIdleEconomy.CYCLE_DURATION_MS);
            p.setColor(0xff35d6c9);
            c.drawRoundRect(left + 20f, top + 91f,
                    left + 20f + (width - 40f) * progress, top + 99f, 5f, 5f, p);
        }

        p.setTextSize(10f);
        p.setColor(0xff77e4d6);
        String materialSummary = "Local CRED " + dispatchLedger.getLocalCred()
                + "  · 廢料 " + dispatchLedger.getMaterial(LocalIdleEconomy.Resource.SCRAP)
                + "  草藥 " + dispatchLedger.getMaterial(LocalIdleEconomy.Resource.HERB)
                + "  印記 " + dispatchLedger.getMaterial(LocalIdleEconomy.Resource.COURIER_STAMP);
        c.drawText(materialSummary, left + 20f, top + 54f, p);

        p.setTextSize(9f);
        p.setColor(0xff8ca5b7);
        c.drawText("缺席多日只領一輪；本地收益永不轉成全球資產。",
                left + 20f, top + 112f, p);

        p.setTextSize(11f);
        p.setColor(0xff9bb2c5);
        String assigned = dispatchLedger.isActive()
                ? "目前工作：" + dispatchJobName(dispatchLedger.getActiveJob())
                : "目前工作：尚未選擇";
        c.drawText(assigned, left + 20f, top + 136f, p);
        p.setColor(0xffd2e4ee);
        c.drawText("選擇下一輪工作（本輪不會中途更換）",
                left + 20f, top + 153f, p);

        LocalIdleEconomy.JobType[] jobs = basicDispatchJobs();
        String[] notes = new String[] {
                "每輪 4 份廢料 · 工坊基礎材料",
                "每輪 4 份共生草藥 · 生活素材",
                "每輪 2 枚補給印記 · 街區物流"
        };
        for (int i = 0; i < jobs.length; i++) {
            float rowTop = top + 160f + i * 41f;
            boolean selected = dispatchSelection == i;
            boolean active = dispatchLedger.isActive() && dispatchLedger.getActiveJob() == jobs[i];
            p.setColor(selected ? 0xff1c4555 : 0xff14283a);
            c.drawRoundRect(left + 14f, rowTop, left + width - 14f, rowTop + 35f, 9f, 9f, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(selected ? 1.8f : 0.8f);
            p.setColor(selected ? 0xff41e4d6 : 0xff365064);
            c.drawRoundRect(left + 14f, rowTop, left + width - 14f, rowTop + 35f, 9f, 9f, p);
            p.setStyle(Paint.Style.FILL);
            p.setTextSize(12f);
            p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
            p.setColor(0xfff0f6fb);
            c.drawText((selected ? "● " : "○ ") + dispatchJobName(jobs[i]),
                    left + 25f, rowTop + 15f, p);
            p.setTextSize(9f);
            p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
            p.setColor(0xffa9c0d0);
            c.drawText(notes[i] + (active ? " · 正在執行" : ""),
                    left + 25f, rowTop + 29f, p);
        }

        float actionTop = top + height - 45f;
        p.setColor(dispatchLocked ? 0xff4a3640
                : (dispatchLedger.isActive() && remaining > 0L ? 0xff263744 : 0xff1b756f));
        c.drawRoundRect(left + 14f, actionTop, left + width - 14f, actionTop + 36f, 10f, 10f, p);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(13f);
        p.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        p.setColor(0xfff4ffff);
        String button = dispatchLocked ? "派工暫停"
                : (!dispatchLedger.isActive() ? "開始 24 小時派工"
                : (remaining > 0L ? "工作進行中 · 尚不能領取"
                : "領取上一輪並開始下一輪"));
        c.drawText(button, left + width * 0.5f, actionTop + 26f, p);
        p.setTextAlign(Paint.Align.LEFT);
        p.setTextSize(13f);
        p.setColor(0xffeab36c);
        c.drawText("×", left + width - 34f, top + 31f, p);
    }

    private void updateStick(float x, float y) {
        stickX = clamp((x - stickDownX) / 43f, -1f, 1f);
        stickY = clamp((y - stickDownY) / 43f, -1f, 1f);
    }

    private boolean hitCircle(float x, float y, float cx, float cy, float radius) {        return distance(x, y, cx, cy) <= radius;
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