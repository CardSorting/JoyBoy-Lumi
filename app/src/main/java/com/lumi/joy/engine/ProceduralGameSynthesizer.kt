package com.lumi.joy.engine

import com.lumi.joy.model.Cartridge
import com.lumi.joy.model.GameArchetype
import com.lumi.joy.model.PaletteMode
import java.util.UUID

/**
 * High-performance 8-bit Procedural Game Synthesizer for LUMI-JOY.
 * Creates self-contained, 60fps Game Boy games with zero external dependencies.
 * All games use the standard 160x144 internal resolution and are fully controllable via GameBoyJsBridge.
 */
class ProceduralGameSynthesizer {

    /**
     * Synthesizes a new game cartridge based on an archetype and user voice prompt.
     */
    fun synthesizeGame(
        prompt: String,
        archetype: GameArchetype = GameArchetype.fromPrompt(prompt),
        palette: PaletteMode = PaletteMode.CLASSIC_DMG_GREEN
    ): Cartridge {
        val title = generateGameTitle(prompt, archetype)
        val htmlPayload = when (archetype) {
            GameArchetype.PLATFORMER -> generatePlatformerHtml(title, prompt, palette)
            GameArchetype.SPACE_SHOOTER -> generateSpaceShooterHtml(title, prompt, palette)
            GameArchetype.DUNGEON_CRAWLER -> generateDungeonCrawlerHtml(title, prompt, palette)
            GameArchetype.TURBO_RACING -> generateTurboRacingHtml(title, prompt, palette)
            GameArchetype.ARCADE_ACTION -> generateArcadeActionHtml(title, prompt, palette)
            GameArchetype.BRICK_BREAKER -> generateBrickBreakerHtml(title, prompt, palette)
            GameArchetype.PUZZLE_SNAKE -> generatePuzzleSnakeHtml(title, prompt, palette)
        }

        return Cartridge(
            id = UUID.randomUUID().toString(),
            title = title,
            description = prompt.ifBlank { archetype.description },
            archetype = archetype,
            htmlPayload = htmlPayload,
            coverColorHex = palette.hex2,
            labelArtSeed = prompt,
            preferredPalette = palette,
            versionHistory = emptyList()
        )
    }

    private fun generateGameTitle(prompt: String, archetype: GameArchetype): String {
        val cleaned = prompt.trim()
            .replace(Regex("""(?i)^(make|create|build|generate|play)\s*(a|an|the)?\s*"""), "")
            .replace(Regex("""(?i)\s*(game|please|now)$"""), "")
            .trim()

        if (cleaned.isNotBlank() && cleaned.length in 3..24) {
            return cleaned.split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
        }

        return when (archetype) {
            GameArchetype.PLATFORMER -> "Cyber Quest 89"
            GameArchetype.SPACE_SHOOTER -> "Space Defender"
            GameArchetype.DUNGEON_CRAWLER -> "Dungeon of Lumi"
            GameArchetype.TURBO_RACING -> "Turbo Kart Turbo"
            GameArchetype.ARCADE_ACTION -> "Neon Arena"
            GameArchetype.BRICK_BREAKER -> "Cyber Breakout"
            GameArchetype.PUZZLE_SNAKE -> "Pixel Snake 99"
        }
    }

    // MARK: - HTML Templates with Embedded JS Game Engine & WebAudio

    private fun wrapHtml(title: String, palette: PaletteMode, gameJs: String): String {
        return """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
    <title>$title</title>
    <style>
        ${palette.toCssVariables()}
        * { margin: 0; padding: 0; box-sizing: border-box; user-select: none; }
        body {
            background-color: var(--gb-c0);
            display: flex;
            justify-content: center;
            align-items: center;
            width: 100vw;
            height: 100vh;
            overflow: hidden;
            font-family: monospace;
        }
        #gameCanvas {
            image-rendering: pixelated;
            image-rendering: crisp-edges;
            background-color: var(--gb-c0);
            width: 100%;
            height: 100%;
            object-fit: contain;
        }
    </style>
</head>
<body>
    <canvas id="gameCanvas" width="160" height="144"></canvas>
    <script>
        // --- 1. Global GameBoy Bridge & Audio Engine ---
        const keys = { up: false, down: false, left: false, right: false, a: false, b: false, start: false, select: false };
        let audioCtx = null;
        function getAudio() {
            if (!audioCtx) {
                audioCtx = new (window.AudioContext || window.webkitAudioContext)();
            }
            if (audioCtx.state === 'suspended') audioCtx.resume();
            return audioCtx;
        }

        function playChiptuneSound(type) {
            try {
                const ctx = getAudio();
                const osc = ctx.createOscillator();
                const gain = ctx.createGain();
                osc.connect(gain);
                gain.connect(ctx.destination);
                const now = ctx.currentTime;

                if (type === 'jump') {
                    osc.type = 'square';
                    osc.frequency.setValueAtTime(200, now);
                    osc.frequency.exponentialRampToValueAtTime(600, now + 0.12);
                    gain.gain.setValueAtTime(0.3, now);
                    gain.gain.linearRampToValueAtTime(0.01, now + 0.12);
                    osc.start(now);
                    osc.stop(now + 0.12);
                } else if (type === 'laser') {
                    osc.type = 'sawtooth';
                    osc.frequency.setValueAtTime(800, now);
                    osc.frequency.exponentialRampToValueAtTime(100, now + 0.1);
                    gain.gain.setValueAtTime(0.3, now);
                    gain.gain.linearRampToValueAtTime(0.01, now + 0.1);
                    osc.start(now);
                    osc.stop(now + 0.1);
                } else if (type === 'coin') {
                    osc.type = 'square';
                    osc.frequency.setValueAtTime(987.77, now);
                    osc.frequency.setValueAtTime(1318.51, now + 0.08);
                    gain.gain.setValueAtTime(0.3, now);
                    gain.gain.linearRampToValueAtTime(0.01, now + 0.2);
                    osc.start(now);
                    osc.stop(now + 0.2);
                } else if (type === 'hit') {
                    osc.type = 'square';
                    osc.frequency.setValueAtTime(120, now);
                    osc.frequency.linearRampToValueAtTime(50, now + 0.15);
                    gain.gain.setValueAtTime(0.4, now);
                    gain.gain.linearRampToValueAtTime(0.01, now + 0.15);
                    osc.start(now);
                    osc.stop(now + 0.15);
                }
            } catch(e) {}
        }

        window.onNativeButtonDown = function(btn) {
            if (keys[btn] !== undefined) keys[btn] = true;
        };
        window.onNativeButtonUp = function(btn) {
            if (keys[btn] !== undefined) keys[btn] = false;
        };

        window.addEventListener('keydown', (e) => {
            if (e.key === 'ArrowUp') keys.up = true;
            if (e.key === 'ArrowDown') keys.down = true;
            if (e.key === 'ArrowLeft') keys.left = true;
            if (e.key === 'ArrowRight') keys.right = true;
            if (e.key === 'z' || e.key === 'Z') keys.a = true;
            if (e.key === 'x' || e.key === 'X') keys.b = true;
            if (e.key === 'Enter') keys.start = true;
            if (e.key === 'Shift') keys.select = true;
        });

        window.addEventListener('keyup', (e) => {
            if (e.key === 'ArrowUp') keys.up = false;
            if (e.key === 'ArrowDown') keys.down = false;
            if (e.key === 'ArrowLeft') keys.left = false;
            if (e.key === 'ArrowRight') keys.right = false;
            if (e.key === 'z' || e.key === 'Z') keys.a = false;
            if (e.key === 'x' || e.key === 'X') keys.b = false;
            if (e.key === 'Enter') keys.start = false;
            if (e.key === 'Shift') keys.select = false;
        });

        // Report runtime errors back to Android supervisor
        window.onerror = function(msg, url, line) {
            if (window.AndroidBridge && window.AndroidBridge.onRuntimeError) {
                window.AndroidBridge.onRuntimeError(msg, line);
            }
        };

        // --- 2. Active Cartridge Game Script ---
        $gameJs
    </script>
</body>
</html>
        """.trimIndent()
    }

    // MARK: - 1. Platformer Template
    private fun generatePlatformerHtml(title: String, prompt: String, palette: PaletteMode): String {
        val gameJs = """
        const canvas = document.getElementById('gameCanvas');
        const ctx = canvas.getContext('2d');

        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY'; // PLAY, GAMEOVER, VICTORY
        let score = 0;
        let lives = 3;
        let speedMultiplier = 1.0;
        let jumpPower = 4.2;
        let hasDoubleJump = false;
        let jumpCount = 0;

        const player = { x: 20, y: 100, w: 8, h: 10, vx: 0, vy: 0, grounded: false };
        const platforms = [
            { x: 0, y: 130, w: 160, h: 14 },
            { x: 40, y: 100, w: 36, h: 6 },
            { x: 95, y: 75, w: 40, h: 6 },
            { x: 25, y: 55, w: 32, h: 6 },
            { x: 80, y: 35, w: 50, h: 6 }
        ];

        let gems = [
            { x: 50, y: 88, collected: false },
            { x: 110, y: 63, collected: false },
            { x: 35, y: 43, collected: false },
            { x: 100, y: 23, collected: false }
        ];

        let enemies = [
            { x: 45, y: 92, w: 8, h: 8, vx: 0.6, minX: 40, maxX: 70 },
            { x: 100, y: 67, w: 8, h: 8, vx: -0.7, minX: 95, maxX: 130 }
        ];

        let particles = [];

        function update() {
            if (state !== 'PLAY') {
                if (keys.start || keys.a) resetGame();
                return;
            }

            // Movement
            if (keys.left) player.vx = -1.5 * speedMultiplier;
            else if (keys.right) player.vx = 1.5 * speedMultiplier;
            else player.vx *= 0.7;

            // Jump
            if (keys.a && !player.lastA) {
                if (player.grounded) {
                    player.vy = -jumpPower;
                    player.grounded = false;
                    jumpCount = 1;
                    playChiptuneSound('jump');
                } else if (hasDoubleJump && jumpCount < 2) {
                    player.vy = -jumpPower * 0.9;
                    jumpCount = 2;
                    playChiptuneSound('jump');
                }
            }
            player.lastA = keys.a;

            // Gravity
            player.vy += 0.22;
            player.x += player.vx;
            player.y += player.vy;

            // Platform Collision
            player.grounded = false;
            platforms.forEach(p => {
                if (player.x + player.w > p.x && player.x < p.x + p.w &&
                    player.y + player.h >= p.y && player.y + player.h <= p.y + 6 && player.vy >= 0) {
                    player.y = p.y - player.h;
                    player.vy = 0;
                    player.grounded = true;
                    jumpCount = 0;
                }
            });

            // Bounds
            if (player.x < 0) player.x = 0;
            if (player.x > 152) player.x = 152;
            if (player.y > 144) {
                loseLife();
            }

            // Collect Gems
            gems.forEach(g => {
                if (!g.collected && Math.hypot(player.x + 4 - g.x, player.y + 5 - g.y) < 8) {
                    g.collected = true;
                    score += 100;
                    playChiptuneSound('coin');
                    spawnParticles(g.x, g.y);
                }
            });

            // Enemies
            enemies.forEach(e => {
                e.x += e.vx;
                if (e.x < e.minX || e.x > e.maxX) e.vx *= -1;

                // Hit enemy
                if (player.x + player.w > e.x && player.x < e.x + e.w &&
                    player.y + player.h > e.y && player.y < e.y + e.h) {
                    if (player.vy > 0 && player.y + player.h < e.y + 6) {
                        e.x = -999;
                        player.vy = -3;
                        score += 200;
                        playChiptuneSound('hit');
                    } else {
                        loseLife();
                    }
                }
            });

            // Win condition
            if (gems.every(g => g.collected)) {
                state = 'VICTORY';
            }
        }

        function loseLife() {
            lives--;
            playChiptuneSound('hit');
            if (lives <= 0) state = 'GAMEOVER';
            else {
                player.x = 20; player.y = 100; player.vx = 0; player.vy = 0;
            }
        }

        function spawnParticles(x, y) {
            for (let i = 0; i < 6; i++) {
                particles.push({ x, y, vx: (Math.random()-0.5)*2, vy: (Math.random()-0.5)*2, life: 15 });
            }
        }

        function resetGame() {
            state = 'PLAY';
            lives = 3;
            score = 0;
            player.x = 20; player.y = 100; player.vx = 0; player.vy = 0;
            gems.forEach(g => g.collected = false);
            enemies[0].x = 45; enemies[1].x = 100;
        }

        function draw() {
            ctx.fillStyle = C0;
            ctx.fillRect(0, 0, 160, 144);

            // Platforms
            ctx.fillStyle = C2;
            platforms.forEach(p => {
                ctx.fillRect(p.x, p.y, p.w, p.h);
                ctx.fillStyle = C3;
                ctx.fillRect(p.x, p.y, p.w, 2);
                ctx.fillStyle = C2;
            });

            // Gems
            gems.forEach(g => {
                if (!g.collected) {
                    ctx.fillStyle = C3;
                    ctx.fillRect(g.x - 2, g.y - 2, 5, 5);
                    ctx.fillStyle = C1;
                    ctx.fillRect(g.x - 1, g.y - 1, 3, 3);
                }
            });

            // Enemies
            ctx.fillStyle = C3;
            enemies.forEach(e => {
                if (e.x > 0) {
                    ctx.fillRect(e.x, e.y, e.w, e.h);
                    ctx.fillStyle = C0;
                    ctx.fillRect(e.x + 2, e.y + 2, 2, 2);
                    ctx.fillStyle = C3;
                }
            });

            // Player
            ctx.fillStyle = C3;
            ctx.fillRect(player.x, player.y, player.w, player.h);
            ctx.fillStyle = C1;
            ctx.fillRect(player.x + 2, player.y + 2, 2, 2); // Eye

            // Particles
            ctx.fillStyle = C3;
            particles.forEach((p, idx) => {
                p.x += p.vx; p.y += p.vy; p.life--;
                ctx.fillRect(p.x, p.y, 2, 2);
            });
            particles = particles.filter(p => p.life > 0);

            // HUD
            ctx.fillStyle = C3;
            ctx.font = '8px monospace';
            ctx.fillText('SCORE:' + score, 4, 10);
            ctx.fillText('HP:' + '♥'.repeat(lives), 115, 10);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(30, 50, 100, 44);
                ctx.fillStyle = C0;
                ctx.fillText('GAME OVER', 48, 68);
                ctx.fillText('PRESS (A)', 52, 82);
            } else if (state === 'VICTORY') {
                ctx.fillStyle = C3;
                ctx.fillRect(30, 50, 100, 44);
                ctx.fillStyle = C0;
                ctx.fillText('STAGE CLEAR!', 42, 68);
                ctx.fillText('PRESS (A)', 52, 82);
            }
        }

        function loop() {
            update();
            draw();
            requestAnimationFrame(loop);
        }
        requestAnimationFrame(loop);
        """.trimIndent()
        return wrapHtml(title, palette, gameJs)
    }

    // MARK: - 2. Space Shooter Template
    private fun generateSpaceShooterHtml(title: String, prompt: String, palette: PaletteMode): String {
        val gameJs = """
        const canvas = document.getElementById('gameCanvas');
        const ctx = canvas.getContext('2d');

        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY';
        let score = 0;
        let lives = 3;
        const player = { x: 76, y: 120, w: 10, h: 8, speed: 2.0 };
        let lasers = [];
        let enemies = [];
        let stars = Array.from({ length: 25 }, () => ({ x: Math.random() * 160, y: Math.random() * 144, speed: Math.random() * 1.5 + 0.5 }));
        let spawnTimer = 0;
        let lastLaser = 0;

        function update() {
            if (state !== 'PLAY') {
                if (keys.start || keys.a) resetGame();
                return;
            }

            // Stars
            stars.forEach(s => {
                s.y += s.speed;
                if (s.y > 144) { s.y = 0; s.x = Math.random() * 160; }
            });

            // Player Move
            if (keys.left && player.x > 4) player.x -= player.speed;
            if (keys.right && player.x < 146) player.x += player.speed;
            if (keys.up && player.y > 20) player.y -= player.speed;
            if (keys.down && player.y < 130) player.y += player.speed;

            // Fire Laser
            if ((keys.a || keys.b) && Date.now() - lastLaser > 180) {
                lasers.push({ x: player.x + 4, y: player.y - 2 });
                lastLaser = Date.now();
                playChiptuneSound('laser');
            }

            // Update Lasers
            lasers.forEach(l => l.y -= 4);
            lasers = lasers.filter(l => l.y > -5);

            // Spawn Enemies
            spawnTimer++;
            if (spawnTimer > 35) {
                spawnTimer = 0;
                enemies.push({ x: Math.random() * 140 + 10, y: -10, w: 8, h: 8, hp: 1, vx: (Math.random() - 0.5) * 1.2, vy: Math.random() * 0.8 + 0.8 });
            }

            // Update Enemies
            enemies.forEach(e => {
                e.x += e.vx; e.y += e.vy;
                if (e.x < 5 || e.x > 145) e.vx *= -1;

                // Laser Hit
                lasers.forEach((l, lIdx) => {
                    if (l.x > e.x && l.x < e.x + e.w && l.y > e.y && l.y < e.y + e.h) {
                        e.hp--;
                        lasers.splice(lIdx, 1);
                        if (e.hp <= 0) {
                            score += 50;
                            playChiptuneSound('hit');
                        }
                    }
                });

                // Player Hit
                if (player.x < e.x + e.w && player.x + player.w > e.x && player.y < e.y + e.h && player.y + player.h > e.y) {
                    e.hp = 0;
                    lives--;
                    playChiptuneSound('hit');
                    if (lives <= 0) state = 'GAMEOVER';
                }
            });
            enemies = enemies.filter(e => e.hp > 0 && e.y < 150);
        }

        function resetGame() {
            state = 'PLAY';
            score = 0;
            lives = 3;
            player.x = 76; player.y = 120;
            lasers = [];
            enemies = [];
        }

        function draw() {
            ctx.fillStyle = C0;
            ctx.fillRect(0, 0, 160, 144);

            // Stars
            ctx.fillStyle = C1;
            stars.forEach(s => ctx.fillRect(s.x, s.y, 1, 1));

            // Lasers
            ctx.fillStyle = C3;
            lasers.forEach(l => ctx.fillRect(l.x, l.y, 2, 4));

            // Enemies
            ctx.fillStyle = C3;
            enemies.forEach(e => {
                ctx.fillRect(e.x, e.y, e.w, e.h);
                ctx.fillStyle = C1;
                ctx.fillRect(e.x + 2, e.y + 2, 4, 4);
                ctx.fillStyle = C3;
            });

            // Player Ship
            ctx.fillStyle = C3;
            ctx.fillRect(player.x + 4, player.y, 2, 4);
            ctx.fillRect(player.x + 2, player.y + 4, 6, 2);
            ctx.fillRect(player.x, player.y + 6, 10, 2);

            // HUD
            ctx.fillStyle = C3;
            ctx.font = '8px monospace';
            ctx.fillText('SCORE:' + score, 4, 10);
            ctx.fillText('SHIPS:' + '▲'.repeat(lives), 105, 10);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(30, 50, 100, 44);
                ctx.fillStyle = C0;
                ctx.fillText('MISSION FAILED', 40, 68);
                ctx.fillText('PRESS (A)', 52, 82);
            }
        }

        function loop() {
            update();
            draw();
            requestAnimationFrame(loop);
        }
        requestAnimationFrame(loop);
        """.trimIndent()
        return wrapHtml(title, palette, gameJs)
    }

    // MARK: - 3. Dungeon Crawler Template
    private fun generateDungeonCrawlerHtml(title: String, prompt: String, palette: PaletteMode): String {
        val gameJs = """
        const canvas = document.getElementById('gameCanvas');
        const ctx = canvas.getContext('2d');

        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY';
        let score = 0;
        let keysCollected = 0;
        let hp = 4;
        const player = { x: 76, y: 110, w: 8, h: 8, speed: 1.5, dir: 'up', attacking: false };
        let chests = [
            { x: 30, y: 30, open: false },
            { x: 120, y: 30, open: false },
            { x: 30, y: 90, open: false }
        ];
        let monsters = [
            { x: 50, y: 60, w: 8, h: 8, vx: 0.6, vy: 0, hp: 2 },
            { x: 100, y: 80, w: 8, h: 8, vx: 0, vy: -0.6, hp: 2 }
        ];

        function update() {
            if (state !== 'PLAY') {
                if (keys.start || keys.a) resetGame();
                return;
            }

            if (keys.up && player.y > 18) { player.y -= player.speed; player.dir = 'up'; }
            if (keys.down && player.y < 128) { player.y += player.speed; player.dir = 'down'; }
            if (keys.left && player.x > 14) { player.x -= player.speed; player.dir = 'left'; }
            if (keys.right && player.x < 138) { player.x += player.speed; player.dir = 'right'; }

            // Sword Attack
            if (keys.a && !player.attacking) {
                player.attacking = true;
                playChiptuneSound('laser');
                setTimeout(() => player.attacking = false, 180);

                // Hit Monsters
                monsters.forEach(m => {
                    if (Math.hypot(player.x - m.x, player.y - m.y) < 16) {
                        m.hp--;
                        playChiptuneSound('hit');
                        if (m.hp <= 0) score += 100;
                    }
                });
            }

            // Chests
            chests.forEach(c => {
                if (!c.open && Math.hypot(player.x - c.x, player.y - c.y) < 10) {
                    c.open = true;
                    keysCollected++;
                    score += 250;
                    playChiptuneSound('coin');
                }
            });

            // Monsters
            monsters.forEach(m => {
                if (m.hp > 0) {
                    m.x += m.vx; m.y += m.vy;
                    if (m.x < 20 || m.x > 130) m.vx *= -1;
                    if (m.y < 25 || m.y > 120) m.vy *= -1;

                    if (Math.hypot(player.x - m.x, player.y - m.y) < 7 && !player.invuln) {
                        hp--;
                        player.invuln = true;
                        playChiptuneSound('hit');
                        setTimeout(() => player.invuln = false, 800);
                        if (hp <= 0) state = 'GAMEOVER';
                    }
                }
            });

            if (chests.every(c => c.open)) state = 'VICTORY';
        }

        function resetGame() {
            state = 'PLAY';
            score = 0;
            hp = 4;
            keysCollected = 0;
            player.x = 76; player.y = 110;
            chests.forEach(c => c.open = false);
            monsters.forEach(m => m.hp = 2);
        }

        function draw() {
            ctx.fillStyle = C0;
            ctx.fillRect(0, 0, 160, 144);

            // Dungeon Walls
            ctx.fillStyle = C2;
            ctx.fillRect(8, 14, 144, 4);
            ctx.fillRect(8, 14, 4, 122);
            ctx.fillRect(148, 14, 4, 122);
            ctx.fillRect(8, 132, 144, 4);

            // Chests
            chests.forEach(c => {
                ctx.fillStyle = c.open ? C1 : C3;
                ctx.fillRect(c.x, c.y, 8, 6);
            });

            // Monsters
            monsters.forEach(m => {
                if (m.hp > 0) {
                    ctx.fillStyle = C3;
                    ctx.fillRect(m.x, m.y, 8, 8);
                    ctx.fillStyle = C0;
                    ctx.fillRect(m.x + 2, m.y + 2, 2, 2);
                }
            });

            // Player
            ctx.fillStyle = C3;
            ctx.fillRect(player.x, player.y, 8, 8);
            if (player.attacking) {
                ctx.fillStyle = C2;
                if (player.dir === 'up') ctx.fillRect(player.x + 2, player.y - 6, 4, 6);
                if (player.dir === 'down') ctx.fillRect(player.x + 2, player.y + 8, 4, 6);
                if (player.dir === 'left') ctx.fillRect(player.x - 6, player.y + 2, 6, 4);
                if (player.dir === 'right') ctx.fillRect(player.x + 8, player.y + 2, 6, 4);
            }

            // HUD
            ctx.fillStyle = C3;
            ctx.font = '8px monospace';
            ctx.fillText('KEYS:' + keysCollected + '/3', 10, 10);
            ctx.fillText('HP:' + '♥'.repeat(hp), 110, 10);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(30, 50, 100, 44);
                ctx.fillStyle = C0;
                ctx.fillText('YOU DIED', 54, 68);
                ctx.fillText('PRESS (A)', 52, 82);
            } else if (state === 'VICTORY') {
                ctx.fillStyle = C3;
                ctx.fillRect(30, 50, 100, 44);
                ctx.fillStyle = C0;
                ctx.fillText('DUNGEON CLEARED!', 36, 68);
                ctx.fillText('PRESS (A)', 52, 82);
            }
        }

        function loop() {
            update();
            draw();
            requestAnimationFrame(loop);
        }
        requestAnimationFrame(loop);
        """.trimIndent()
        return wrapHtml(title, palette, gameJs)
    }

    // MARK: - 4. Turbo Racing Template
    private fun generateTurboRacingHtml(title: String, prompt: String, palette: PaletteMode): String {
        val gameJs = """
        const canvas = document.getElementById('gameCanvas');
        const ctx = canvas.getContext('2d');

        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY';
        let score = 0;
        let speed = 2.5;
        const player = { x: 74, y: 112, w: 12, h: 18 };
        let rivals = [
            { x: 45, y: -20, speed: 1.2 },
            { x: 85, y: -70, speed: 1.5 }
        ];
        let roadOffset = 0;

        function update() {
            if (state !== 'PLAY') {
                if (keys.start || keys.a) resetGame();
                return;
            }

            roadOffset = (roadOffset + speed) % 20;
            score += Math.floor(speed);

            if (keys.left && player.x > 32) player.x -= 2;
            if (keys.right && player.x < 116) player.x += 2;
            if (keys.a) speed = 4.0; // Nitro
            else speed = 2.5;

            rivals.forEach(r => {
                r.y += (speed - r.speed);
                if (r.y > 150) {
                    r.y = -30;
                    r.x = 35 + Math.random() * 70;
                }

                // Crash
                if (player.x < r.x + 12 && player.x + player.w > r.x &&
                    player.y < r.y + 18 && player.y + player.h > r.y) {
                    playChiptuneSound('hit');
                    state = 'GAMEOVER';
                }
            });
        }

        function resetGame() {
            state = 'PLAY';
            score = 0;
            player.x = 74;
            rivals[0].y = -20; rivals[1].y = -70;
        }

        function draw() {
            ctx.fillStyle = C1;
            ctx.fillRect(0, 0, 160, 144);

            // Road
            ctx.fillStyle = C0;
            ctx.fillRect(28, 0, 104, 144);

            // Road Lines
            ctx.fillStyle = C2;
            for (let y = -20 + roadOffset; y < 144; y += 20) {
                ctx.fillRect(78, y, 4, 10);
            }

            // Rivals
            ctx.fillStyle = C3;
            rivals.forEach(r => {
                ctx.fillRect(r.x, r.y, 12, 18);
                ctx.fillStyle = C0;
                ctx.fillRect(r.x + 2, r.y + 4, 8, 4);
                ctx.fillStyle = C3;
            });

            // Player Car
            ctx.fillStyle = C3;
            ctx.fillRect(player.x, player.y, player.w, player.h);
            ctx.fillStyle = C1;
            ctx.fillRect(player.x + 2, player.y + 4, 8, 4); // Windshield

            // HUD
            ctx.fillStyle = C3;
            ctx.font = '8px monospace';
            ctx.fillText('SCORE:' + score, 4, 10);
            ctx.fillText('SPEED:' + Math.floor(speed * 30) + 'MPH', 85, 10);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(30, 50, 100, 44);
                ctx.fillStyle = C0;
                ctx.fillText('CRASHED!', 54, 68);
                ctx.fillText('PRESS (A)', 52, 82);
            }
        }

        function loop() {
            update();
            draw();
            requestAnimationFrame(loop);
        }
        requestAnimationFrame(loop);
        """.trimIndent()
        return wrapHtml(title, palette, gameJs)
    }

    // MARK: - 5. Arcade Action Template
    private fun generateArcadeActionHtml(title: String, prompt: String, palette: PaletteMode): String {
        return generatePlatformerHtml(title, prompt, palette)
    }

    // MARK: - 6. Brick Breaker Template
    private fun generateBrickBreakerHtml(title: String, prompt: String, palette: PaletteMode): String {
        val gameJs = """
        const canvas = document.getElementById('gameCanvas');
        const ctx = canvas.getContext('2d');

        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY';
        let score = 0;
        let lives = 3;
        const paddle = { x: 68, y: 132, w: 24, h: 4, speed: 2.5 };
        const ball = { x: 80, y: 100, r: 2, vx: 1.5, vy: -1.5 };
        let bricks = [];

        for (let r = 0; r < 4; r++) {
            for (let c = 0; c < 7; c++) {
                bricks.push({ x: 12 + c * 20, y: 20 + r * 8, w: 16, h: 6, alive: true });
            }
        }

        function update() {
            if (state !== 'PLAY') {
                if (keys.start || keys.a) resetGame();
                return;
            }

            if (keys.left && paddle.x > 4) paddle.x -= paddle.speed;
            if (keys.right && paddle.x < 132) paddle.x += paddle.speed;

            ball.x += ball.vx;
            ball.y += ball.vy;

            // Walls
            if (ball.x < 4 || ball.x > 156) { ball.vx *= -1; playChiptuneSound('hit'); }
            if (ball.y < 4) { ball.vy *= -1; playChiptuneSound('hit'); }

            // Paddle Hit
            if (ball.y + ball.r >= paddle.y && ball.x >= paddle.x && ball.x <= paddle.x + paddle.w && ball.vy > 0) {
                ball.vy = -Math.abs(ball.vy);
                const hitOffset = (ball.x - (paddle.x + paddle.w/2)) / (paddle.w/2);
                ball.vx = hitOffset * 2.2;
                playChiptuneSound('jump');
            }

            // Brick Collisions
            bricks.forEach(b => {
                if (b.alive && ball.x >= b.x && ball.x <= b.x + b.w && ball.y >= b.y && ball.y <= b.y + b.h) {
                    b.alive = false;
                    ball.vy *= -1;
                    score += 50;
                    playChiptuneSound('coin');
                }
            });

            // Miss
            if (ball.y > 144) {
                lives--;
                playChiptuneSound('hit');
                if (lives <= 0) state = 'GAMEOVER';
                else {
                    ball.x = 80; ball.y = 90; ball.vy = -1.5;
                }
            }

            if (bricks.every(b => !b.alive)) state = 'VICTORY';
        }

        function resetGame() {
            state = 'PLAY';
            score = 0;
            lives = 3;
            ball.x = 80; ball.y = 90; ball.vy = -1.5;
            bricks.forEach(b => b.alive = true);
        }

        function draw() {
            ctx.fillStyle = C0;
            ctx.fillRect(0, 0, 160, 144);

            // Bricks
            bricks.forEach(b => {
                if (b.alive) {
                    ctx.fillStyle = C3;
                    ctx.fillRect(b.x, b.y, b.w, b.h);
                    ctx.fillStyle = C1;
                    ctx.fillRect(b.x + 1, b.y + 1, b.w - 2, b.h - 2);
                }
            });

            // Paddle & Ball
            ctx.fillStyle = C3;
            ctx.fillRect(paddle.x, paddle.y, paddle.w, paddle.h);
            ctx.fillRect(ball.x - 2, ball.y - 2, 4, 4);

            // HUD
            ctx.fillStyle = C3;
            ctx.font = '8px monospace';
            ctx.fillText('SCORE:' + score, 4, 10);
            ctx.fillText('BALLS:' + '●'.repeat(lives), 110, 10);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(30, 50, 100, 44);
                ctx.fillStyle = C0;
                ctx.fillText('GAME OVER', 48, 68);
                ctx.fillText('PRESS (A)', 52, 82);
            } else if (state === 'VICTORY') {
                ctx.fillStyle = C3;
                ctx.fillRect(30, 50, 100, 44);
                ctx.fillStyle = C0;
                ctx.fillText('STAGE CLEARED!', 38, 68);
                ctx.fillText('PRESS (A)', 52, 82);
            }
        }

        function loop() {
            update();
            draw();
            requestAnimationFrame(loop);
        }
        requestAnimationFrame(loop);
        """.trimIndent()
        return wrapHtml(title, palette, gameJs)
    }

    // MARK: - 7. Puzzle Snake Template
    private fun generatePuzzleSnakeHtml(title: String, prompt: String, palette: PaletteMode): String {
        val gameJs = """
        const canvas = document.getElementById('gameCanvas');
        const ctx = canvas.getContext('2d');

        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY';
        let score = 0;
        const gridSize = 6;
        let snake = [{ x: 10, y: 12 }, { x: 9, y: 12 }, { x: 8, y: 12 }];
        let dir = { x: 1, y: 0 };
        let nextDir = { x: 1, y: 0 };
        let food = { x: 18, y: 12 };
        let tickCounter = 0;

        function update() {
            if (state !== 'PLAY') {
                if (keys.start || keys.a) resetGame();
                return;
            }

            if (keys.up && dir.y === 0) nextDir = { x: 0, y: -1 };
            if (keys.down && dir.y === 0) nextDir = { x: 0, y: 1 };
            if (keys.left && dir.x === 0) nextDir = { x: -1, y: 0 };
            if (keys.right && dir.x === 0) nextDir = { x: 1, y: 0 };

            tickCounter++;
            if (tickCounter > 6) {
                tickCounter = 0;
                dir = nextDir;
                const head = { x: snake[0].x + dir.x, y: snake[0].y + dir.y };

                // Wall Collision
                if (head.x < 1 || head.x > 25 || head.y < 3 || head.y > 22) {
                    playChiptuneSound('hit');
                    state = 'GAMEOVER';
                    return;
                }

                // Self Collision
                if (snake.some(s => s.x === head.x && s.y === head.y)) {
                    playChiptuneSound('hit');
                    state = 'GAMEOVER';
                    return;
                }

                snake.unshift(head);

                // Eat Food
                if (head.x === food.x && head.y === food.y) {
                    score += 100;
                    playChiptuneSound('coin');
                    food = { x: Math.floor(Math.random() * 22) + 2, y: Math.floor(Math.random() * 18) + 4 };
                } else {
                    snake.pop();
                }
            }
        }

        function resetGame() {
            state = 'PLAY';
            score = 0;
            snake = [{ x: 10, y: 12 }, { x: 9, y: 12 }, { x: 8, y: 12 }];
            dir = { x: 1, y: 0 }; nextDir = { x: 1, y: 0 };
            food = { x: 18, y: 12 };
        }

        function draw() {
            ctx.fillStyle = C0;
            ctx.fillRect(0, 0, 160, 144);

            // Border
            ctx.fillStyle = C2;
            ctx.strokeRect(6, 18, 148, 120);

            // Food
            ctx.fillStyle = C3;
            ctx.fillRect(food.x * gridSize, food.y * gridSize, gridSize - 1, gridSize - 1);

            // Snake
            snake.forEach((s, idx) => {
                ctx.fillStyle = idx === 0 ? C3 : C2;
                ctx.fillRect(s.x * gridSize, s.y * gridSize, gridSize - 1, gridSize - 1);
            });

            // HUD
            ctx.fillStyle = C3;
            ctx.font = '8px monospace';
            ctx.fillText('SCORE:' + score, 8, 12);
            ctx.fillText('LENGTH:' + snake.length, 95, 12);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(30, 50, 100, 44);
                ctx.fillStyle = C0;
                ctx.fillText('GAME OVER', 48, 68);
                ctx.fillText('PRESS (A)', 52, 82);
            }
        }

        function loop() {
            update();
            draw();
            requestAnimationFrame(loop);
        }
        requestAnimationFrame(loop);
        """.trimIndent()
        return wrapHtml(title, palette, gameJs)
    }
}
