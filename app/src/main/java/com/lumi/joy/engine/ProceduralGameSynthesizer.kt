package com.lumi.joy.engine

import com.lumi.joy.model.Cartridge
import com.lumi.joy.model.GameArchetype
import com.lumi.joy.model.PaletteMode
import java.util.UUID

/**
 * High-performance 8-bit Procedural Game Synthesizer for LUMI-JOY.
 * Creates self-contained, 60fps Game Boy games with zero external dependencies.
 * All games use a dynamic retro resolution (VW=160, VH calculated dynamically to match the viewport aspect ratio with 1:1 square pixels).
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
            GameArchetype.TURBO_RACING -> "Turbo Kart Retro"
            GameArchetype.ARCADE_ACTION -> "Neon Arena 8-Bit"
            GameArchetype.BRICK_BREAKER -> "Cyber Breakout"
            GameArchetype.PUZZLE_SNAKE -> "Pixel Snake 99"
        }
    }

    // MARK: - HTML Templates with Dynamic Retro Resolution & WebAudio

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
        html, body {
            background-color: var(--gb-c0);
            width: 100%;
            height: 100%;
            overflow: hidden;
            font-family: monospace;
        }
        #gameCanvas {
            display: block;
            image-rendering: pixelated;
            image-rendering: crisp-edges;
            background-color: var(--gb-c0);
            width: 100vw;
            height: 100vh;
        }
    </style>
</head>
<body>
    <canvas id="gameCanvas"></canvas>
    <script>
        // --- 1. Viewport & Canvas Resolution Setup (1:1 Pixel Aspect Ratio) ---
        const canvas = document.getElementById('gameCanvas');
        const VW = 160;
        const aspect = (window.innerHeight && window.innerWidth) ? (window.innerHeight / window.innerWidth) : 1.6;
        const VH = Math.max(160, Math.round(VW * aspect));
        canvas.width = VW;
        canvas.height = VH;
        const ctx = canvas.getContext('2d');

        // --- 2. Global GameBoy Bridge & Audio Engine ---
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

        window.onerror = function(msg, url, line) {
            if (window.AndroidBridge && window.AndroidBridge.onRuntimeError) {
                window.AndroidBridge.onRuntimeError(msg, line);
            }
        };

        // --- 3. Active Cartridge Game Script ---
        $gameJs
    </script>
</body>
</html>
        """.trimIndent()
    }

    // MARK: - 1. Platformer Template
    private fun generatePlatformerHtml(title: String, prompt: String, palette: PaletteMode): String {
        val gameJs = """
        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY';
        let score = 0;
        let lives = 3;
        let speedMultiplier = 1.0;
        let jumpPower = 4.4;
        let hasDoubleJump = false;
        let jumpCount = 0;

        const player = { x: 20, y: VH - 36, w: 8, h: 10, vx: 0, vy: 0, grounded: false };
        const platforms = [
            { x: 0, y: VH - 16, w: VW, h: 16 },
            { x: 30, y: VH - 50, w: 45, h: 6 },
            { x: 90, y: VH - 85, w: 50, h: 6 },
            { x: 25, y: VH - 125, w: 45, h: 6 },
            { x: 85, y: VH - 165, w: 55, h: 6 },
            { x: 35, y: VH - 205, w: 50, h: 6 }
        ];

        let gems = [
            { x: 50, y: VH - 62, collected: false },
            { x: 115, y: VH - 97, collected: false },
            { x: 45, y: VH - 137, collected: false },
            { x: 110, y: VH - 177, collected: false },
            { x: 60, y: VH - 217, collected: false }
        ];

        let enemies = [
            { x: 35, y: VH - 58, w: 8, h: 8, vx: 0.6, minX: 30, maxX: 70 },
            { x: 95, y: VH - 93, w: 8, h: 8, vx: -0.7, minX: 90, maxX: 135 }
        ];

        let particles = [];

        function update() {
            if (state !== 'PLAY') {
                if (keys.start || keys.a) resetGame();
                return;
            }

            // Horizontal Move
            if (keys.left) player.vx = -1.6 * speedMultiplier;
            else if (keys.right) player.vx = 1.6 * speedMultiplier;
            else player.vx *= 0.7;

            // Jump
            if ((keys.a || keys.up) && !player.jumpHeld) {
                player.jumpHeld = true;
                if (player.grounded) {
                    player.vy = -jumpPower;
                    player.grounded = false;
                    jumpCount = 1;
                    playChiptuneSound('jump');
                } else if (hasDoubleJump && jumpCount === 1) {
                    player.vy = -jumpPower * 0.9;
                    jumpCount = 2;
                    playChiptuneSound('jump');
                    spawnParticles(player.x + 4, player.y + 8);
                }
            }
            if (!keys.a && !keys.up) player.jumpHeld = false;

            // Gravity & Physics
            player.vy += 0.22;
            player.x += player.vx;
            player.y += player.vy;

            // Bounds
            if (player.x < 0) player.x = 0;
            if (player.x + player.w > VW) player.x = VW - player.w;

            // Platform Collision
            player.grounded = false;
            platforms.forEach(p => {
                if (player.x + player.w > p.x && player.x < p.x + p.w &&
                    player.y + player.h >= p.y && player.y + player.h <= p.y + 8 && player.vy >= 0) {
                    player.y = p.y - player.h;
                    player.vy = 0;
                    player.grounded = true;
                    jumpCount = 0;
                }
            });

            // Gem Pickups
            gems.forEach(g => {
                if (!g.collected && Math.hypot((player.x + 4) - g.x, (player.y + 5) - g.y) < 10) {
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

                if (player.x + player.w > e.x && player.x < e.x + e.w &&
                    player.y + player.h > e.y && player.y < e.y + e.h) {
                    if (player.vy > 0 && player.y + player.h < e.y + 6) {
                        e.x = -999;
                        player.vy = -3.2;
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
                player.x = 20; player.y = VH - 36; player.vx = 0; player.vy = 0;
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
            player.x = 20; player.y = VH - 36; player.vx = 0; player.vy = 0;
            gems.forEach(g => g.collected = false);
            enemies[0].x = 35; enemies[1].x = 95;
        }

        function draw() {
            ctx.fillStyle = C0;
            ctx.fillRect(0, 0, VW, VH);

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
            ctx.fillRect(player.x + 2, player.y + 2, 2, 2);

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
            ctx.fillText('SCORE:' + score, 4, 12);
            ctx.fillText('HP:' + '♥'.repeat(lives), VW - 45, 12);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(25, VH/2 - 25, 110, 50);
                ctx.fillStyle = C0;
                ctx.fillText('GAME OVER', 50, VH/2 - 5);
                ctx.fillText('PRESS (A)', 53, VH/2 + 12);
            } else if (state === 'VICTORY') {
                ctx.fillStyle = C3;
                ctx.fillRect(25, VH/2 - 25, 110, 50);
                ctx.fillStyle = C0;
                ctx.fillText('STAGE CLEAR!', 42, VH/2 - 5);
                ctx.fillText('PRESS (A)', 53, VH/2 + 12);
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
        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY';
        let score = 0;
        let lives = 3;
        const player = { x: VW/2 - 5, y: VH - 30, w: 10, h: 8, speed: 2.0 };
        let lasers = [];
        let enemies = [];
        let stars = Array.from({ length: 30 }, () => ({ x: Math.random() * VW, y: Math.random() * VH, speed: Math.random() * 1.5 + 0.5 }));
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
                if (s.y > VH) { s.y = 0; s.x = Math.random() * VW; }
            });

            // Player Move
            if (keys.left && player.x > 4) player.x -= player.speed;
            if (keys.right && player.x < VW - 14) player.x += player.speed;
            if (keys.up && player.y > 20) player.y -= player.speed;
            if (keys.down && player.y < VH - 15) player.y += player.speed;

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
            if (spawnTimer > 30) {
                spawnTimer = 0;
                enemies.push({ x: Math.random() * (VW - 25) + 10, y: -10, w: 8, h: 8, hp: 1, vx: (Math.random() - 0.5) * 1.2, vy: Math.random() * 0.8 + 0.8 });
            }

            // Update Enemies
            enemies.forEach(e => {
                e.x += e.vx; e.y += e.vy;
                if (e.x < 5 || e.x > VW - 15) e.vx *= -1;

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
            enemies = enemies.filter(e => e.hp > 0 && e.y < VH + 10);
        }

        function resetGame() {
            state = 'PLAY';
            score = 0;
            lives = 3;
            player.x = VW/2 - 5; player.y = VH - 30;
            lasers = [];
            enemies = [];
        }

        function draw() {
            ctx.fillStyle = C0;
            ctx.fillRect(0, 0, VW, VH);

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
            ctx.fillText('SCORE:' + score, 4, 12);
            ctx.fillText('SHIPS:' + '▲'.repeat(lives), VW - 55, 12);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(25, VH/2 - 25, 110, 50);
                ctx.fillStyle = C0;
                ctx.fillText('MISSION FAILED', 38, VH/2 - 5);
                ctx.fillText('PRESS (A)', 53, VH/2 + 12);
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
        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY';
        let score = 0;
        let keysCollected = 0;
        let hp = 4;
        const player = { x: VW/2 - 4, y: VH - 35, w: 8, h: 8, speed: 1.5, dir: 'up', attacking: false };
        let chests = [
            { x: 25, y: 35, open: false },
            { x: VW - 35, y: 35, open: false },
            { x: 25, y: VH/2, open: false },
            { x: VW - 35, y: VH/2, open: false }
        ];
        let monsters = [
            { x: 30, y: 70, w: 8, h: 8, vx: 0.8, vy: 0, minX: 20, maxX: VW - 30 },
            { x: 100, y: VH - 80, w: 8, h: 8, vx: -0.8, vy: 0, minX: 20, maxX: VW - 30 }
        ];

        function update() {
            if (state !== 'PLAY') {
                if (keys.start || keys.a) resetGame();
                return;
            }

            // Player Move
            if (keys.left && player.x > 12) { player.x -= player.speed; player.dir = 'left'; }
            if (keys.right && player.x < VW - 20) { player.x += player.speed; player.dir = 'right'; }
            if (keys.up && player.y > 22) { player.y -= player.speed; player.dir = 'up'; }
            if (keys.down && player.y < VH - 20) { player.y += player.speed; player.dir = 'down'; }

            // Attack
            if (keys.a && !player.attacking) {
                player.attacking = true;
                playChiptuneSound('jump');
                setTimeout(() => player.attacking = false, 150);

                // Attack monsters
                monsters.forEach(m => {
                    if (Math.hypot(player.x - m.x, player.y - m.y) < 16) {
                        m.x = -999;
                        score += 150;
                        playChiptuneSound('hit');
                    }
                });
            }

            // Chest Open
            chests.forEach(c => {
                if (!c.open && Math.hypot(player.x - c.x, player.y - c.y) < 12) {
                    c.open = true;
                    keysCollected++;
                    score += 200;
                    playChiptuneSound('coin');
                }
            });

            // Monsters
            monsters.forEach(m => {
                m.x += m.vx;
                if (m.x < m.minX || m.x > m.maxX) m.vx *= -1;

                if (Math.hypot(player.x - m.x, player.y - m.y) < 8) {
                    hp--;
                    playChiptuneSound('hit');
                    player.x = VW/2 - 4; player.y = VH - 35;
                    if (hp <= 0) state = 'GAMEOVER';
                }
            });

            if (chests.every(c => c.open)) state = 'VICTORY';
        }

        function resetGame() {
            state = 'PLAY';
            score = 0; hp = 4; keysCollected = 0;
            player.x = VW/2 - 4; player.y = VH - 35;
            chests.forEach(c => c.open = false);
            monsters[0].x = 30; monsters[1].x = 100;
        }

        function draw() {
            ctx.fillStyle = C0;
            ctx.fillRect(0, 0, VW, VH);

            // Walls
            ctx.fillStyle = C2;
            ctx.fillRect(0, 16, VW, 4);
            ctx.fillRect(0, VH - 6, VW, 6);
            ctx.fillRect(0, 16, 6, VH);
            ctx.fillRect(VW - 6, 16, 6, VH);

            // Chests
            chests.forEach(c => {
                ctx.fillStyle = c.open ? C1 : C3;
                ctx.fillRect(c.x, c.y, 8, 8);
                ctx.fillStyle = C0;
                ctx.fillRect(c.x + 3, c.y + 3, 2, 2);
            });

            // Monsters
            ctx.fillStyle = C3;
            monsters.forEach(m => {
                if (m.x > 0) {
                    ctx.fillRect(m.x, m.y, m.w, m.h);
                    ctx.fillStyle = C0;
                    ctx.fillRect(m.x + 2, m.y + 2, 2, 2);
                    ctx.fillStyle = C3;
                }
            });

            // Player
            ctx.fillStyle = C3;
            ctx.fillRect(player.x, player.y, player.w, player.h);
            if (player.attacking) {
                ctx.fillStyle = C1;
                if (player.dir === 'up') ctx.fillRect(player.x + 2, player.y - 6, 4, 6);
                if (player.dir === 'down') ctx.fillRect(player.x + 2, player.y + 8, 4, 6);
                if (player.dir === 'left') ctx.fillRect(player.x - 6, player.y + 2, 6, 4);
                if (player.dir === 'right') ctx.fillRect(player.x + 8, player.y + 2, 6, 4);
            }

            // HUD
            ctx.fillStyle = C3;
            ctx.font = '8px monospace';
            ctx.fillText('DUNGEON', 8, 12);
            ctx.fillText('KEYS:' + keysCollected + '/4', 60, 12);
            ctx.fillText('HP:' + '♦'.repeat(hp), VW - 35, 12);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(25, VH/2 - 25, 110, 50);
                ctx.fillStyle = C0;
                ctx.fillText('YOU DIED', 55, VH/2 - 5);
                ctx.fillText('PRESS (A)', 53, VH/2 + 12);
            } else if (state === 'VICTORY') {
                ctx.fillStyle = C3;
                ctx.fillRect(25, VH/2 - 25, 110, 50);
                ctx.fillStyle = C0;
                ctx.fillText('DUNGEON CONQUERED!', 30, VH/2 - 5);
                ctx.fillText('PRESS (A)', 53, VH/2 + 12);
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
        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY';
        let score = 0;
        let speed = 2.0;
        const player = { x: VW/2 - 5, y: VH - 35, w: 10, h: 16 };
        let obstacles = [];
        let roadOffset = 0;
        let spawnTimer = 0;

        function update() {
            if (state !== 'PLAY') {
                if (keys.start || keys.a) resetGame();
                return;
            }

            roadOffset = (roadOffset + speed) % 20;
            score += Math.round(speed);

            // Controls
            if (keys.left && player.x > 32) player.x -= 2.2;
            if (keys.right && player.x < VW - 42) player.x += 2.2;
            if (keys.up && speed < 4.5) speed += 0.05;
            if (keys.down && speed > 1.2) speed -= 0.05;

            // Spawn Obstacles
            spawnTimer++;
            if (spawnTimer > 40 / speed) {
                spawnTimer = 0;
                const lanes = [38, 75, VW - 48];
                const lane = lanes[Math.floor(Math.random() * lanes.length)];
                obstacles.push({ x: lane, y: -20, w: 10, h: 16 });
            }

            // Update Obstacles
            obstacles.forEach(o => {
                o.y += speed * 1.3;

                // Collision
                if (player.x < o.x + o.w && player.x + player.w > o.x &&
                    player.y < o.y + o.h && player.y + player.h > o.y) {
                    playChiptuneSound('hit');
                    state = 'GAMEOVER';
                }
            });
            obstacles = obstacles.filter(o => o.y < VH + 20);
        }

        function resetGame() {
            state = 'PLAY';
            score = 0; speed = 2.0;
            player.x = VW/2 - 5; player.y = VH - 35;
            obstacles = [];
        }

        function draw() {
            ctx.fillStyle = C0;
            ctx.fillRect(0, 0, VW, VH);

            // Grass & Road Borders
            ctx.fillStyle = C1;
            ctx.fillRect(0, 0, 26, VH);
            ctx.fillRect(VW - 26, 0, 26, VH);

            ctx.fillStyle = C2;
            ctx.fillRect(26, 0, 4, VH);
            ctx.fillRect(VW - 30, 0, 4, VH);

            // Lane Markings
            ctx.fillStyle = C3;
            for (let y = -20 + roadOffset; y < VH; y += 20) {
                ctx.fillRect(VW/2 - 1, y, 2, 10);
            }

            // Obstacle Cars
            ctx.fillStyle = C3;
            obstacles.forEach(o => {
                ctx.fillRect(o.x, o.y, o.w, o.h);
                ctx.fillStyle = C1;
                ctx.fillRect(o.x + 2, o.y + 4, 6, 4);
                ctx.fillStyle = C3;
            });

            // Player Car
            ctx.fillStyle = C3;
            ctx.fillRect(player.x, player.y, player.w, player.h);
            ctx.fillStyle = C0;
            ctx.fillRect(player.x + 2, player.y + 3, 6, 5); // Windshield
            ctx.fillStyle = C2;
            ctx.fillRect(player.x - 1, player.y + 2, 2, 4); // Tires
            ctx.fillRect(player.x + player.w - 1, player.y + 2, 2, 4);
            ctx.fillRect(player.x - 1, player.y + 10, 2, 4);
            ctx.fillRect(player.x + player.w - 1, player.y + 10, 2, 4);

            // HUD
            ctx.fillStyle = C3;
            ctx.font = '8px monospace';
            ctx.fillText('SCORE:' + score, 4, 12);
            ctx.fillText('SPEED:' + Math.round(speed * 30) + 'MPH', VW - 75, 12);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(25, VH/2 - 25, 110, 50);
                ctx.fillStyle = C0;
                ctx.fillText('CRASHED!', 55, VH/2 - 5);
                ctx.fillText('PRESS (A)', 53, VH/2 + 12);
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
        val gameJs = """
        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY';
        let score = 0;
        let hp = 3;
        const player = { x: VW/2 - 4, y: VH/2 - 4, w: 8, h: 8, speed: 2.0 };
        let coins = [{ x: 40, y: 40 }, { x: VW - 40, y: VH - 40 }, { x: 40, y: VH - 40 }];
        let hazards = [
            { x: 30, y: 30, vx: 1.5, vy: 1.2, r: 4 },
            { x: VW - 30, y: 50, vx: -1.2, vy: 1.4, r: 4 },
            { x: 50, y: VH - 50, vx: 1.4, vy: -1.3, r: 4 }
        ];

        function update() {
            if (state !== 'PLAY') {
                if (keys.start || keys.a) resetGame();
                return;
            }

            if (keys.left && player.x > 8) player.x -= player.speed;
            if (keys.right && player.x < VW - 16) player.x += player.speed;
            if (keys.up && player.y > 20) player.y -= player.speed;
            if (keys.down && player.y < VH - 16) player.y += player.speed;

            // Collect Coins
            coins.forEach(c => {
                if (Math.hypot(player.x - c.x, player.y - c.y) < 10) {
                    score += 100;
                    playChiptuneSound('coin');
                    c.x = Math.random() * (VW - 40) + 20;
                    c.y = Math.random() * (VH - 60) + 30;
                }
            });

            // Hazards
            hazards.forEach(h => {
                h.x += h.vx; h.y += h.vy;
                if (h.x < 10 || h.x > VW - 14) h.vx *= -1;
                if (h.y < 22 || h.y > VH - 14) h.vy *= -1;

                if (Math.hypot(player.x - h.x, player.y - h.y) < 8) {
                    hp--;
                    playChiptuneSound('hit');
                    player.x = VW/2 - 4; player.y = VH/2 - 4;
                    if (hp <= 0) state = 'GAMEOVER';
                }
            });
        }

        function resetGame() {
            state = 'PLAY';
            score = 0; hp = 3;
            player.x = VW/2 - 4; player.y = VH/2 - 4;
        }

        function draw() {
            ctx.fillStyle = C0;
            ctx.fillRect(0, 0, VW, VH);

            // Arena Bounds
            ctx.strokeStyle = C2;
            ctx.lineWidth = 2;
            ctx.strokeRect(6, 18, VW - 12, VH - 24);

            // Coins
            ctx.fillStyle = C3;
            coins.forEach(c => {
                ctx.fillRect(c.x - 2, c.y - 2, 5, 5);
                ctx.fillStyle = C1;
                ctx.fillRect(c.x - 1, c.y - 1, 3, 3);
                ctx.fillStyle = C3;
            });

            // Hazards
            hazards.forEach(h => {
                ctx.fillStyle = C3;
                ctx.beginPath();
                ctx.arc(h.x, h.y, h.r, 0, Math.PI * 2);
                ctx.fill();
            });

            // Player
            ctx.fillStyle = C3;
            ctx.fillRect(player.x, player.y, player.w, player.h);
            ctx.fillStyle = C0;
            ctx.fillRect(player.x + 2, player.y + 2, 4, 4);

            // HUD
            ctx.fillStyle = C3;
            ctx.font = '8px monospace';
            ctx.fillText('SCORE:' + score, 8, 12);
            ctx.fillText('HP:' + '♥'.repeat(hp), VW - 45, 12);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(25, VH/2 - 25, 110, 50);
                ctx.fillStyle = C0;
                ctx.fillText('ARENA OVER', 48, VH/2 - 5);
                ctx.fillText('PRESS (A)', 53, VH/2 + 12);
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

    // MARK: - 6. Brick Breaker Template
    private fun generateBrickBreakerHtml(title: String, prompt: String, palette: PaletteMode): String {
        val gameJs = """
        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY';
        let score = 0;
        let lives = 3;
        const paddle = { x: VW/2 - 14, y: VH - 22, w: 28, h: 5 };
        let ball = { x: VW/2, y: VH - 35, vx: 1.5, vy: -1.6, r: 2.5 };
        let bricks = [];
        for (let row = 0; row < 5; row++) {
            for (let col = 0; col < 8; col++) {
                bricks.push({ x: 8 + col * 18, y: 24 + row * 10, w: 16, h: 7, active: true });
            }
        }

        function update() {
            if (state !== 'PLAY') {
                if (keys.start || keys.a) resetGame();
                return;
            }

            if (keys.left && paddle.x > 4) paddle.x -= 2.5;
            if (keys.right && paddle.x < VW - paddle.w - 4) paddle.x += 2.5;

            ball.x += ball.vx;
            ball.y += ball.vy;

            // Ball Walls
            if (ball.x < 4 || ball.x > VW - 4) { ball.vx *= -1; playChiptuneSound('jump'); }
            if (ball.y < 18) { ball.vy *= -1; playChiptuneSound('jump'); }

            // Paddle Hit
            if (ball.y + ball.r >= paddle.y && ball.y - ball.r <= paddle.y + paddle.h &&
                ball.x >= paddle.x && ball.x <= paddle.x + paddle.w && ball.vy > 0) {
                ball.vy = -Math.abs(ball.vy);
                const hitOffset = (ball.x - (paddle.x + paddle.w/2)) / (paddle.w/2);
                ball.vx = hitOffset * 2.2;
                playChiptuneSound('jump');
            }

            // Brick Hits
            bricks.forEach(b => {
                if (b.active && ball.x + ball.r > b.x && ball.x - ball.r < b.x + b.w &&
                    ball.y + ball.r > b.y && ball.y - ball.r < b.y + b.h) {
                    b.active = false;
                    ball.vy *= -1;
                    score += 50;
                    playChiptuneSound('coin');
                }
            });

            // Miss Ball
            if (ball.y > VH) {
                lives--;
                playChiptuneSound('hit');
                if (lives <= 0) state = 'GAMEOVER';
                else {
                    ball.x = VW/2; ball.y = VH - 35; ball.vx = 1.5; ball.vy = -1.6;
                }
            }

            if (bricks.every(b => !b.active)) state = 'VICTORY';
        }

        function resetGame() {
            state = 'PLAY'; score = 0; lives = 3;
            ball.x = VW/2; ball.y = VH - 35; ball.vx = 1.5; ball.vy = -1.6;
            bricks.forEach(b => b.active = true);
        }

        function draw() {
            ctx.fillStyle = C0;
            ctx.fillRect(0, 0, VW, VH);

            // Bricks
            bricks.forEach(b => {
                if (b.active) {
                    ctx.fillStyle = C2;
                    ctx.fillRect(b.x, b.y, b.w, b.h);
                    ctx.fillStyle = C3;
                    ctx.fillRect(b.x, b.y, b.w, 1);
                }
            });

            // Paddle
            ctx.fillStyle = C3;
            ctx.fillRect(paddle.x, paddle.y, paddle.w, paddle.h);
            ctx.fillStyle = C1;
            ctx.fillRect(paddle.x + 2, paddle.y + 1, paddle.w - 4, 2);

            // Ball
            ctx.fillStyle = C3;
            ctx.beginPath();
            ctx.arc(ball.x, ball.y, ball.r, 0, Math.PI * 2);
            ctx.fill();

            // HUD
            ctx.fillStyle = C3;
            ctx.font = '8px monospace';
            ctx.fillText('SCORE:' + score, 4, 12);
            ctx.fillText('BALLS:' + '●'.repeat(lives), VW - 55, 12);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(25, VH/2 - 25, 110, 50);
                ctx.fillStyle = C0;
                ctx.fillText('GAME OVER', 50, VH/2 - 5);
                ctx.fillText('PRESS (A)', 53, VH/2 + 12);
            } else if (state === 'VICTORY') {
                ctx.fillStyle = C3;
                ctx.fillRect(25, VH/2 - 25, 110, 50);
                ctx.fillStyle = C0;
                ctx.fillText('STAGE CLEARED!', 40, VH/2 - 5);
                ctx.fillText('PRESS (A)', 53, VH/2 + 12);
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
        const C0 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c0').trim();
        const C1 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c1').trim();
        const C2 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c2').trim();
        const C3 = getComputedStyle(document.documentElement).getPropertyValue('--gb-c3').trim();

        let state = 'PLAY';
        let score = 0;
        const CELL = 8;
        const gridW = Math.floor(VW / CELL);
        const gridH = Math.floor((VH - 20) / CELL);

        let snake = [{ x: 5, y: 5 }, { x: 4, y: 5 }, { x: 3, y: 5 }];
        let dir = { x: 1, y: 0 };
        let nextDir = { x: 1, y: 0 };
        let food = { x: 10, y: 8 };
        let moveTimer = 0;

        function update() {
            if (state !== 'PLAY') {
                if (keys.start || keys.a) resetGame();
                return;
            }

            if (keys.up && dir.y === 0) nextDir = { x: 0, y: -1 };
            if (keys.down && dir.y === 0) nextDir = { x: 0, y: 1 };
            if (keys.left && dir.x === 0) nextDir = { x: -1, y: 0 };
            if (keys.right && dir.x === 0) nextDir = { x: 1, y: 0 };

            moveTimer++;
            if (moveTimer >= 7) {
                moveTimer = 0;
                dir = nextDir;

                const head = { x: snake[0].x + dir.x, y: snake[0].y + dir.y };

                // Wall Collision
                if (head.x < 0 || head.x >= gridW || head.y < 0 || head.y >= gridH) {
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

                // Food
                if (head.x === food.x && head.y === food.y) {
                    score += 100;
                    playChiptuneSound('coin');
                    food = { x: Math.floor(Math.random() * (gridW - 2)) + 1, y: Math.floor(Math.random() * (gridH - 2)) + 1 };
                } else {
                    snake.pop();
                }
            }
        }

        function resetGame() {
            state = 'PLAY'; score = 0; moveTimer = 0;
            snake = [{ x: 5, y: 5 }, { x: 4, y: 5 }, { x: 3, y: 5 }];
            dir = { x: 1, y: 0 }; nextDir = { x: 1, y: 0 };
            food = { x: 10, y: 8 };
        }

        function draw() {
            ctx.fillStyle = C0;
            ctx.fillRect(0, 0, VW, VH);

            // Bounds
            ctx.strokeStyle = C2;
            ctx.strokeRect(1, 19, gridW * CELL - 2, gridH * CELL - 2);

            // Food
            ctx.fillStyle = C3;
            ctx.fillRect(food.x * CELL + 1, 20 + food.y * CELL + 1, CELL - 2, CELL - 2);
            ctx.fillStyle = C1;
            ctx.fillRect(food.x * CELL + 2, 20 + food.y * CELL + 2, CELL - 4, CELL - 4);

            // Snake
            snake.forEach((s, idx) => {
                ctx.fillStyle = idx === 0 ? C3 : C2;
                ctx.fillRect(s.x * CELL + 1, 20 + s.y * CELL + 1, CELL - 2, CELL - 2);
            });

            // HUD
            ctx.fillStyle = C3;
            ctx.font = '8px monospace';
            ctx.fillText('SCORE:' + score, 4, 12);
            ctx.fillText('LEN:' + snake.length, VW - 45, 12);

            if (state === 'GAMEOVER') {
                ctx.fillStyle = C3;
                ctx.fillRect(25, VH/2 - 25, 110, 50);
                ctx.fillStyle = C0;
                ctx.fillText('SNAKE CRASHED', 42, VH/2 - 5);
                ctx.fillText('PRESS (A)', 53, VH/2 + 12);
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
