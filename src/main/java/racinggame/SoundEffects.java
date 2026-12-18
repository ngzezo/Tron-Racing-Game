package racinggame;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Zero-dependency Procedural Arcade Sound Effects (SFX) synthesizer.
 * Generates retro-futuristic Tron & Formula 1 sound effects in memory on background threads
 * while your Daft Punk "end_of_line.mp3" soundtrack plays in MediaPlayer!
 */
public class SoundEffects {
    private static volatile double sfxVolume = 0.70; // 0.0 to 1.0
    private static volatile boolean sfxMuted = false;

    public static void setSfxVolume(double volume) {
        sfxVolume = Math.max(0.0, Math.min(1.0, volume));
    }

    public static double getSfxVolume() {
        return sfxVolume;
    }

    public static void setSfxMuted(boolean muted) {
        sfxMuted = muted;
    }

    public static boolean isSfxMuted() {
        return sfxMuted;
    }

    public static void playCountdownRedLightBeep() {
        playAsyncTone(440.0, 440.0, 140, false);
    }

    public static void playLightsOutGoTone() {
        playAsyncTone(880.0, 1174.66, 320, false);
    }

    public static void playJumpStartPenaltyAlarm() {
        playAsyncTone(190.0, 110.0, 420, true);
    }

    public static void playBoostSurge() {
        playAsyncTone(320.0, 960.0, 260, false);
    }

    public static void playObstacleImpact() {
        playAsyncTone(160.0, 55.0, 240, true);
    }

    public static void playOilBarrelSplash() {
        playAsyncTone(520.0, 240.0, 200, false);
    }

    public static void playCheckpointChime() {
        playAsyncTone(587.33, 880.0, 130, false);
    }

    public static void playLapCompleteFanfare() {
        playAsyncTone(523.25, 1046.50, 340, false);
    }

    private static void playAsyncTone(double startFreq, double endFreq, int durationMs, boolean grittySaw) {
        if (sfxMuted || sfxVolume <= 0.01) return;
        Thread t = new Thread(() -> {
            try {
                float sampleRate = 22050f;
                int totalSamples = (int) (sampleRate * (durationMs / 1000.0));
                byte[] buffer = new byte[totalSamples * 2];
                double phase = 0.0;

                for (int i = 0; i < totalSamples; i++) {
                    double progress = (double) i / totalSamples;
                    double freq = startFreq + (endFreq - startFreq) * progress;
                    phase += (2.0 * Math.PI * freq) / sampleRate;

                    double env = (progress < 0.1) ? (progress / 0.1) : (1.0 - ((progress - 0.1) / 0.9));
                    double wave;
                    if (grittySaw) {
                        wave = ((phase / (2.0 * Math.PI)) % 1.0) * 2.0 - 1.0;
                        wave = 0.6 * wave + 0.4 * Math.sin(phase * 0.5);
                    } else {
                        wave = 0.7 * Math.sin(phase) + 0.3 * Math.sin(phase * 2.0);
                    }

                    short sample = (short) (wave * env * sfxVolume * 14000);
                    buffer[i * 2] = (byte) (sample & 0xFF);
                    buffer[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
                }

                AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format, buffer.length);
                    line.start();
                    line.write(buffer, 0, buffer.length);
                    line.drain();
                }
            } catch (Exception ignored) {
            }
        });
        t.setDaemon(true);
        t.start();
    }
}
