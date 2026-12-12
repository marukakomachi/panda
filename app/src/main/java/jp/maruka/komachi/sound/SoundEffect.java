package jp.maruka.komachi.sound;

/**
 * 効果音再生用の軽量ハンドルクラス。
 * 従来の MediaPlayer#start() 呼び出しをそのまま置き換えるために使用する。
 */
public final class SoundEffect {

    private final SoundEffectManager manager;
    private final SoundEffectManager.Sound sound;

    public SoundEffect(SoundEffectManager manager, SoundEffectManager.Sound sound) {
        this.manager = manager;
        this.sound = sound;
    }

    public void start() {
        manager.play(sound);
    }

    public void stop() {
        manager.stop(sound);
    }
}
