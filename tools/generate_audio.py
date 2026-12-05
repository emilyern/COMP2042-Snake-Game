"""Generate original retro Snake audio. Python 3 standard library only."""
from pathlib import Path
from array import array
import math
import sys
import wave

RATE = 44100
ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/audio'


def note(midi):
    return 440.0 * 2 ** ((midi - 69) / 12)


def buffer(seconds):
    return [0.0] * round(seconds * RATE)


def tone(data, start, duration, pitch, volume, timbre='soft', end_pitch=None):
    offset = round(start * RATE)
    n = min(round(duration * RATE), len(data) - offset)
    if n <= 0:
        return
    f0 = note(pitch)
    f1 = note(end_pitch) if end_pitch is not None else f0
    phase = 0.0
    for i in range(n):
        t = i / RATE
        phase += 2 * math.pi * (f0 + (f1 - f0) * i / n) / RATE
        attack = min(1.0, t / 0.008)
        release = min(1.0, (n - 1 - i) / (RATE * 0.045))
        shape = math.sin(phase)
        if timbre == 'retro':
            shape = (shape + 0.23 * math.sin(3 * phase) + 0.07 * math.sin(5 * phase)) / 1.3
        elif timbre == 'bell':
            shape = (shape + 0.24 * math.sin(2 * phase) + 0.10 * math.sin(4 * phase)) / 1.34
        data[offset+i] += volume * attack * release * shape


def write(relative, data):
    path = ROOT / relative
    path.parent.mkdir(parents=True, exist_ok=True)
    peak = max(abs(x) for x in data) or 1.0
    scale = min(1.0, 0.88 / peak)
    samples = array('h', (round(max(-1, min(1, x * scale)) * 32767) for x in data))
    if sys.byteorder != 'little':
        samples.byteswap()
    with wave.open(str(path), 'wb') as f:
        f.setnchannels(1)
        f.setsampwidth(2)
        f.setframerate(RATE)
        f.writeframes(samples.tobytes())


def effect(name, duration, notes):
    data = buffer(duration)
    for args in notes:
        tone(data, *args)
    write('effects/' + name + '.wav', data)


def music(name, bpm, melody, bass):
    beat = 60 / bpm
    data = buffer(16 * beat)
    for i, pitch in enumerate(melody):
        if pitch is not None:
            tone(data, i * beat / 2, beat * 0.43, pitch, 0.16, 'bell')
    for i, pitch in enumerate(bass):
        tone(data, i * 2 * beat, beat * 1.65, pitch, 0.14, 'soft')
        tone(data, (i * 2 + 1) * beat, beat * 0.60, pitch + 7, 0.055, 'soft')
    # Fade only the first and last few milliseconds; the loop boundary is quiet.
    fade = round(0.012 * RATE)
    for i in range(fade):
        data[i] *= i / fade
        data[-i-1] *= i / fade
    write('music/' + name + '.wav', data)


def main():
    effect('normal-coin', 0.18, [(0, .08, 76, .35, 'retro'), (.075, .09, 81, .32, 'bell')])
    effect('gold-coin', .34, [(0, .10, 79, .30, 'bell'), (.09, .10, 83, .32, 'bell'), (.18, .14, 88, .35, 'bell')])
    effect('power-up', .40, [(0, .11, 67, .28, 'retro'), (.09, .12, 74, .32, 'retro'), (.20, .17, 81, .32, 'bell')])
    effect('shield-hit', .28, [(0, .20, 53, .38, 'retro', 43), (.02, .20, 77, .19, 'bell', 64)])
    effect('game-over', .66, [(0, .18, 67, .32, 'soft'), (.17, .18, 63, .31, 'retro'), (.34, .29, 55, .34, 'soft')])
    effect('victory', .80, [(0, .14, 72, .30, 'bell'), (.13, .14, 76, .30, 'bell'), (.26, .14, 79, .30, 'bell'), (.39, .36, 84, .32, 'bell'), (.39, .36, 76, .14, 'soft')])
    effect('menu-click', .075, [(0, .07, 72, .22, 'retro', 67)])
    effect('new-high-score', .60, [(0, .10, 76, .29, 'bell'), (.09, .10, 79, .29, 'bell'), (.18, .10, 83, .29, 'bell'), (.27, .29, 86, .34, 'bell')])
    music('main-menu', 96, [72,None,76,79,77,None,74,76,74,None,77,81,79,None,76,74,72,None,76,79,77,76,74,None,71,None,74,77,76,74,72,None], [48,53,50,55,48,53,55,48])
    music('gameplay', 120, [76,79,74,None,72,76,79,None,77,81,76,74,72,None,74,76,79,76,74,None,77,74,72,None,71,74,77,79,76,74,72,None], [48,48,53,55,48,53,55,48])


if __name__ == '__main__':
    main()
