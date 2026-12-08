package com.example

import com.example.audio.AudioEngine
import com.example.audio.SynthTrackCatalog
import com.example.game.engine.GameEngine
import com.example.game.engine.RunPhase
import com.example.game.levels.LevelGenerator
import com.example.game.levels.LevelValidator
import com.example.game.levels.WorldsCatalog
import com.example.game.model.AchievementsMissionsCatalog
import com.example.game.model.GameMode
import com.example.game.model.ObstacleType
import com.example.game.model.PortalType
import com.example.game.model.SkinsCatalog
import com.example.game.model.SpecialAbility
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NeonPulseVerificationTest {

    @Test
    fun verifyCatalogsAndCounts() {
        assertEquals(12, WorldsCatalog.worlds.size)
        assertEquals(56, LevelGenerator.allLevels.size)
        assertTrue(SkinsCatalog.allSkins.size >= 31)
        assertTrue(ObstacleType.entries.size >= 25)
        assertEquals(10, PortalType.entries.size)
        assertEquals(6, GameMode.entries.size)
        assertEquals(6, SpecialAbility.entries.size)
        assertTrue(AchievementsMissionsCatalog.achievements.size >= 30)
        assertEquals(12, SynthTrackCatalog.worldTracks.size)
    }

    @Test
    fun verifyAll56LevelsPassPlayabilityValidation() {
        val results = LevelValidator.validateAllBuiltInLevels()
        assertEquals(56, results.size)
        for ((id, res) in results) {
            assertTrue("Level $id failed validation: ${res.issueMessageEn}", res.isValid)
        }
    }

    @Test
    fun verifyPhysicsJumpAndMovementDeterminism() {
        val audio = AudioEngine()
        val engine = GameEngine(audio)
        val level = LevelGenerator.findLevel("1_1")
        engine.startRun(
            levelSpec = level,
            gameMode = GameMode.CLASSIC,
            ability = SpecialAbility.ENERGY_SHIELD,
            holdAutoJump = true,
            playerPrimary = SkinsCatalog.allSkins.first().primaryColor,
            playerSecondary = SkinsCatalog.allSkins.first().secondaryColor
        )

        engine.onTouchDown()
        engine.onTouchUp()
        for (i in 0 until 20) {
            engine.stepFrame(
                frameDeltaSec = 1f / 60f,
                particleCap = 60,
                screenShakeAllowed = false,
                onCrash = {},
                onVictory = {}
            )
        }
        assertEquals(RunPhase.PLAYING, engine.phase)
        assertTrue(engine.playerX > 2.0f)
        assertTrue(engine.playerY > 0.5f)
    }
}
