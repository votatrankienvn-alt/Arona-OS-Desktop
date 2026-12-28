#!/usr/bin/env python3
import sys, os, faiss, librosa
import numpy as np
import soundfile as sf
import onnxruntime as ort
from scipy.signal import resample_poly
import pyworld as pw

VEC_ONNX = "/opt/arona-os/models/miku/vec-768-layer-12.onnx"

def load_16k_mono(wav_path):
    audio, sr = sf.read(wav_path, dtype="float32")
    if audio.ndim > 1:
        audio = np.mean(audio, axis=1)
    if sr != 16000:
        audio = resample_poly(audio, 16000, sr).astype(np.float32)
    return audio

def extract_f0(audio_16k, f0_up_key=0):
    x = audio_16k.astype(np.float64)
    f0, t = pw.harvest(x, fs=16000, f0_floor=50.0, f0_ceil=1100.0, frame_period=10.0)
    f0 = pw.stonemask(x, f0, t, fs=16000).astype(np.float32)
    f0 *= (2.0 ** (f0_up_key / 12.0))
    return f0

def f0_to_coarse(f0):
    f0_mel = 1127.0 * np.log(1.0 + f0 / 700.0)
    f0_mel_min = 1127.0 * np.log(1.0 + 50.0 / 700.0)
    f0_mel_max = 1127.0 * np.log(1.0 + 1100.0 / 700.0)
    coarse = np.zeros_like(f0, dtype=np.int64)
    mask = f0_mel > 0
    scaled = (f0_mel[mask] - f0_mel_min) * 254.0 / (f0_mel_max - f0_mel_min) + 1.0
    coarse[mask] = np.clip(np.rint(scaled), 1, 255).astype(np.int64)
    return coarse

def apply_rms_mix(audio_16k, audio_out, sr_out=48000, rms_mix_rate=0.25):
    rms1 = librosa.feature.rms(y=audio_16k, frame_length=640, hop_length=160)[0]
    rms2 = librosa.feature.rms(y=audio_out, frame_length=sr_out // 25, hop_length=sr_out // 100)[0]
    rms1 = np.interp(np.linspace(0, 1, len(audio_out)), np.linspace(0, 1, len(rms1)), rms1)
    rms2 = np.interp(np.linspace(0, 1, len(audio_out)), np.linspace(0, 1, len(rms2)), rms2)
    rms2 = np.maximum(rms2, 1e-6)
    ratio = np.power(rms1 / rms2, 1.0 - rms_mix_rate)
    return (audio_out * ratio).astype(np.float32)

def main():
    char_name, in_wav, out_wav = sys.argv[1], sys.argv[2], sys.argv[3]
    model_dir = f"/opt/arona-os/models/{char_name}"
    char_onnx = os.path.join(model_dir, f"{char_name}.onnx")
    char_index = os.path.join(model_dir, f"{char_name}.index")
    f0_map = {"miku": 2, "arona": 1, "noa": 0, "yuuka": 0}
    f0_shift = f0_map.get(char_name, 0)

    audio_16k = load_16k_mono(in_wav)
    vec_sess = ort.InferenceSession(VEC_ONNX, providers=["CPUExecutionProvider"])
    vec_in = vec_sess.get_inputs()[0].name
    in_shape = vec_sess.get_inputs()[0].shape
    inp = audio_16k[None, None, :] if len(in_shape) == 3 else audio_16k[None, :]
    feats = vec_sess.run(None, {vec_in: inp})[0]
    feats = np.repeat(feats, 2, axis=1)

    if os.path.exists(char_index):
        index = faiss.read_index(char_index)
        recons = index.reconstruct_n(0, index.ntotal)
        npy = feats[0].astype(np.float32)
        score, ix = index.search(npy, k=8)
        weight = np.square(1.0 / np.maximum(score, 1e-6))
        weight /= np.sum(weight, axis=1, keepdims=True)
        npy_blended = np.sum(recons[ix] * np.expand_dims(weight, axis=2), axis=1)
        feats[0] = 0.60 * npy_blended + 0.40 * npy

    pitchf = extract_f0(audio_16k, f0_up_key=f0_shift)
    T = min(feats.shape[1], len(pitchf))
    feats = feats[:, :T, :].astype(np.float32)
    pitchf = pitchf[:T][None, :].astype(np.float32)
    pitch = f0_to_coarse(pitchf[0])[None, :].astype(np.int64)
    p_len = np.array([T], dtype=np.int64)
    sid = np.array([0], dtype=np.int64)

    char_sess = ort.InferenceSession(char_onnx, providers=["CPUExecutionProvider"])
    feed = {"feats": feats, "p_len": p_len, "pitch": pitch, "pitchf": pitchf, "sid": sid}
    if len(char_sess.get_inputs()) >= 6:
        feed["rnd"] = (0.66666 * np.random.randn(1, 192, T)).astype(np.float32)
    audio_out = char_sess.run(None, feed)[0].squeeze()
    audio_out = apply_rms_mix(audio_16k, audio_out, sr_out=48000, rms_mix_rate=0.25)
    sf.write(out_wav, audio_out, 48000)

if __name__ == "__main__":
    main()
