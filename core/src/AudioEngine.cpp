#include "quickmaths_audio.h"

#include <algorithm>
#include <array>
#include <chrono>
#include <cmath>
#include <memory>
#include <mutex>
#include <new>

#include "miniaudio.h"

namespace {
#include "SoundAssets.inc"

constexpr float kPencilMinVolume = 0.15f;
constexpr float kPencilMaxVolume = 0.9f;
constexpr float kPencilFullSpeed = 1.5f;
constexpr auto kPencilRetrigger = std::chrono::milliseconds(450);
using Clock = std::chrono::steady_clock;

class Sound {
public:
    ma_result load(ma_engine& engine, const char* name) {
        const auto result = ma_sound_init_from_file(
            &engine, name, MA_SOUND_FLAG_DECODE | MA_SOUND_FLAG_NO_SPATIALIZATION,
            nullptr, nullptr, &sound_
        );
        loaded_ = result == MA_SUCCESS;
        return result;
    }

    void unload() {
        if (loaded_) ma_sound_uninit(&sound_);
    }

    ma_result play(float volume, float pitch) {
        setVolume(volume);
        setPitch(pitch);
        const auto result = ma_sound_seek_to_pcm_frame(&sound_, 0);
        if (result != MA_SUCCESS) return result;
        return ma_sound_start(&sound_);
    }

    void setVolume(float volume) { ma_sound_set_volume(&sound_, volume); }
    void setPitch(float pitch) { ma_sound_set_pitch(&sound_, pitch); }
    ma_result stop() { return ma_sound_stop(&sound_); }

private:
    ma_sound sound_{};
    bool loaded_ = false;
};

class AudioEngine {
public:
    ~AudioEngine() {
        for (auto* sound : sounds()) sound->unload();
        if (engineReady_) ma_engine_uninit(&engine_);
#ifdef QUICKMATHS_IOS
        if (contextReady_) ma_context_uninit(&context_);
#endif
    }

    ma_result initialize() {
        auto config = ma_engine_config_init();
        config.noAutoStart = MA_TRUE;
        config.defaultVolumeSmoothTimeInPCMFrames = 128;
#ifdef QUICKMATHS_IOS
        // Keep the Ring/Silent and audio mixing behavior of the existing music player.
        auto session = ma_context_config_init();
        session.coreaudio.sessionCategory = ma_ios_session_category_ambient;
        session.coreaudio.noAudioSessionDeactivate = MA_TRUE;
        const auto contextResult = ma_context_init(nullptr, 0, &session, &context_);
        if (contextResult != MA_SUCCESS) return contextResult;
        contextReady_ = true;
        config.pContext = &context_;
#endif
        auto result = ma_engine_init(&config, &engine_);
        if (result != MA_SUCCESS) return result;
        engineReady_ = true;

        auto* resources = ma_engine_get_resource_manager(&engine_);
        result = ma_resource_manager_register_encoded_data(resources, "tick.wav", tickWave, sizeof(tickWave));
        if (result != MA_SUCCESS) return result;
        result = ma_resource_manager_register_encoded_data(resources, "correct.wav", correctWave, sizeof(correctWave));
        if (result != MA_SUCCESS) return result;
        result = ma_resource_manager_register_encoded_data(resources, "pencil.wav", pencilWave, sizeof(pencilWave));
        if (result != MA_SUCCESS) return result;

        result = tick_.load(engine_, "tick.wav");
        if (result != MA_SUCCESS) return result;
        result = correct_.load(engine_, "correct.wav");
        if (result != MA_SUCCESS) return result;
        for (auto& voice : pencil_) {
            result = voice.load(engine_, "pencil.wav");
            if (result != MA_SUCCESS) return result;
        }
        return MA_SUCCESS;
    }

    ma_result activate() {
        return ma_device_is_started(ma_engine_get_device(&engine_))
            ? MA_SUCCESS
            : ma_engine_start(&engine_);
    }

    ma_result deactivate() {
        stopPencil();
        ma_result result = MA_SUCCESS;
        for (auto* sound : sounds()) {
            const auto stopResult = sound->stop();
            if (result == MA_SUCCESS) result = stopResult;
        }
        if (ma_device_is_started(ma_engine_get_device(&engine_))) {
            const auto stopResult = ma_engine_stop(&engine_);
            if (result == MA_SUCCESS) result = stopResult;
        }
        return result;
    }

    ma_result playTick() { return playEffect(tick_); }
    ma_result playCorrect() { return playEffect(correct_); }

    ma_result startPencil() {
        if (pencilVoice_ != nullptr) return MA_SUCCESS;
        const auto result = activate();
        if (result != MA_SUCCESS) return result;
        return playPencil(kPencilMinVolume, 1.0f);
    }

    ma_result updatePencilSpeed(float speed) {
        if (pencilVoice_ == nullptr || !std::isfinite(speed)) return MA_SUCCESS;
        const float intensity = std::clamp(speed / kPencilFullSpeed, 0.0f, 1.0f);
        const float volume = kPencilMinVolume + (kPencilMaxVolume - kPencilMinVolume) * intensity;
        const float pitch = 0.9f + 0.2f * intensity;
        if (Clock::now() - pencilStartedAt_ >= kPencilRetrigger) return playPencil(volume, pitch);
        pencilVoice_->setVolume(volume);
        pencilVoice_->setPitch(pitch);
        return MA_SUCCESS;
    }

    void mutePencil() {
        for (auto& voice : pencil_) voice.setVolume(0);
    }

    void stopPencil() {
        mutePencil();
        pencilVoice_ = nullptr;
    }

private:
    std::array<Sound*, 4> sounds() {
        return {&tick_, &correct_, &pencil_[0], &pencil_[1]};
    }

    ma_result playEffect(Sound& sound) {
        const auto result = activate();
        if (result != MA_SUCCESS) return result;
        return sound.play(1, 1);
    }

    ma_result playPencil(float volume, float pitch) {
        auto& voice = pencil_[nextPencilVoice_];
        const auto result = voice.play(volume, pitch);
        if (result == MA_SUCCESS) {
            pencilVoice_ = &voice;
            pencilStartedAt_ = Clock::now();
            nextPencilVoice_ = (nextPencilVoice_ + 1) % pencil_.size();
        }
        return result;
    }

#ifdef QUICKMATHS_IOS
    ma_context context_{};
    bool contextReady_ = false;
#endif
    ma_engine engine_{};
    bool engineReady_ = false;
    Sound tick_;
    Sound correct_;
    std::array<Sound, 2> pencil_;
    std::size_t nextPencilVoice_ = 0;
    Sound* pencilVoice_ = nullptr;
    Clock::time_point pencilStartedAt_{};
};

// One mixer per app process. Only control calls take the lock. Miniaudio owns the render callback.
std::mutex engineMutex;
std::unique_ptr<AudioEngine> engine;
bool active = false;
}

int qm_audio_initialize() {
    auto candidate = std::unique_ptr<AudioEngine>(new (std::nothrow) AudioEngine());
    if (!candidate) return MA_OUT_OF_MEMORY;
    const auto result = candidate->initialize();
    if (result != MA_SUCCESS) return result;

    std::lock_guard lock(engineMutex);
    engine = std::move(candidate);
    return active ? engine->activate() : MA_SUCCESS;
}

int qm_audio_send(int command, float value) {
    std::lock_guard lock(engineMutex);
    if (command == QM_AUDIO_ACTIVATE || command == QM_AUDIO_DEACTIVATE) {
        active = command == QM_AUDIO_ACTIVATE;
        if (!engine) return MA_SUCCESS;
        return active ? engine->activate() : engine->deactivate();
    }
    // Startup and background audio commands are intentionally dropped.
    if (!engine || !active) return MA_SUCCESS;
    switch (command) {
        case QM_AUDIO_TICK: return engine->playTick();
        case QM_AUDIO_CORRECT: return engine->playCorrect();
        case QM_AUDIO_PENCIL_START: return engine->startPencil();
        case QM_AUDIO_PENCIL_SPEED: return engine->updatePencilSpeed(value);
        case QM_AUDIO_PENCIL_MUTE:
            engine->mutePencil();
            return MA_SUCCESS;
        case QM_AUDIO_PENCIL_STOP:
            engine->stopPencil();
            return MA_SUCCESS;
        default: return MA_INVALID_ARGS;
    }
}
