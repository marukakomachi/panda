package jp.maruka.komachi.sound;

import jp.maruka.komachi.R;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

/**
 * アプリ全体で共有する SoundPool ベースの効果音マネージャ。
 * Activity 遷移のたびに MediaPlayer を再生成・未解放にしていたリークを防ぐ。
 */
public final class SoundEffectManager {

    public enum Sound {
        CLICK01(R.raw.se_click01, true),
        CLICK02(R.raw.se_click02, true),
        CLICK03(R.raw.se_click03, true),
        CLICK04(R.raw.se_click04, true),
        POINT01(R.raw.se_point01, true),
        POINT02(R.raw.se_point02, true),
        POINT03(R.raw.se_point03, true),
        HUMAN01(R.raw.se_human01, true),
        HUMAN02(R.raw.se_human02, true),
        END(R.raw.se_end01, false),
        START(R.raw.se_start01, false),
        SELECT01(R.raw.se_select01, true),
        ERROR(R.raw.se_error01, true);

        final int resId;
        final boolean interruptible;

        Sound(int resId, boolean interruptible) {
            this.resId = resId;
            this.interruptible = interruptible;
        }
    }

    private static final int MAX_STREAMS = 6;
    private static volatile SoundEffectManager instance;

    private final SoundPool soundPool;
    private final Object lock = new Object();
    private final int[] soundIds;
    private final boolean[] loaded;
    private final int[] lastStreamIds;
    private final SoundEffect[] effects;

    public static SoundEffectManager getInstance(Context context) {
        if (instance == null) {
            synchronized (SoundEffectManager.class) {
                if (instance == null) {
                    Context appContext = context.getApplicationContext();
                    instance = new SoundEffectManager(appContext != null ? appContext : context);
                }
            }
        }
        return instance;
    }

    private SoundEffectManager(Context appContext) {
        Sound[] values = Sound.values();
        int count = values.length;
        soundIds = new int[count];
        loaded = new boolean[count];
        lastStreamIds = new int[count];
        effects = new SoundEffect[count];

        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(MAX_STREAMS)
                .setAudioAttributes(audioAttributes)
                .build();

        soundPool.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
            @Override
            public void onLoadComplete(SoundPool pool, int sampleId, int status) {
                if (status != 0) {
                    return;
                }
                synchronized (lock) {
                    for (int i = 0; i < soundIds.length; i++) {
                        if (soundIds[i] == sampleId) {
                            loaded[i] = true;
                            break;
                        }
                    }
                }
            }
        });

        synchronized (lock) {
            for (Sound sound : values) {
                int index = sound.ordinal();
                effects[index] = new SoundEffect(this, sound);
                soundIds[index] = soundPool.load(appContext, sound.resId, 1);
            }
        }
    }

    public SoundEffect get(Sound sound) {
        return effects[sound.ordinal()];
    }

    public void play(Sound sound) {
        int index = sound.ordinal();
        int soundId;
        synchronized (lock) {
            if (!loaded[index]) {
                return;
            }
            soundId = soundIds[index];
        }
        if (soundId == 0) {
            return;
        }
        int streamId = soundPool.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f);
        if (streamId != 0) {
            synchronized (lock) {
                lastStreamIds[index] = streamId;
            }
        }
    }

    public void stop(Sound sound) {
        int index = sound.ordinal();
        int streamId;
        synchronized (lock) {
            streamId = lastStreamIds[index];
            lastStreamIds[index] = 0;
        }
        if (streamId != 0) {
            soundPool.stop(streamId);
        }
    }

    public void stopInterruptible() {
        Sound[] values = Sound.values();
        int[] toStop = new int[values.length];
        int stopCount = 0;
        synchronized (lock) {
            for (Sound sound : values) {
                if (!sound.interruptible) {
                    continue;
                }
                int index = sound.ordinal();
                int streamId = lastStreamIds[index];
                if (streamId != 0) {
                    toStop[stopCount++] = streamId;
                    lastStreamIds[index] = 0;
                }
            }
        }
        for (int i = 0; i < stopCount; i++) {
            soundPool.stop(toStop[i]);
        }
    }
}
