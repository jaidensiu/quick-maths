#ifndef QUICKMATHS_AUDIO_H
#define QUICKMATHS_AUDIO_H

#ifdef __cplusplus
extern "C" {
#endif

enum QmAudioCommand {
    QM_AUDIO_ACTIVATE,
    QM_AUDIO_DEACTIVATE,
    QM_AUDIO_TICK,
    QM_AUDIO_CORRECT,
    QM_AUDIO_PENCIL_START,
    QM_AUDIO_PENCIL_SPEED,
    QM_AUDIO_PENCIL_MUTE,
    QM_AUDIO_PENCIL_STOP,
};

/* Calls return zero on success or a miniaudio result code. */
int qm_audio_initialize(void);
int qm_audio_send(int command, float value);

#ifdef __cplusplus
}
#endif
#endif
