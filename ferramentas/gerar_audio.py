"""Gera res/raw/sinal_042.wav: a transmissão interceptada do Caso 042.

Conteúdo (aprox. 32 s):
  - estática de rádio durante todo o áudio;
  - código Morse "VOLTE" (650 Hz), repetido três vezes;
  - dois toques graves e longos de buzina de nevoeiro, repetidos duas vezes,
    muito próximos do microfone (pista sonora do caso).
Uso: python gerar_audio.py <caminho_de_saida.wav>
"""
import math
import random
import struct
import sys
import wave

TAXA = 22050
DURACAO = 32.0
N = int(TAXA * DURACAO)
random.seed(42)
amostras = [0.0] * N

# --- Estática de rádio (ruído filtrado + estalos) ---
filtrado = 0.0
for i in range(N):
    filtrado += 0.35 * (random.uniform(-1, 1) - filtrado)
    t = i / TAXA
    ondulacao = 0.75 + 0.25 * math.sin(2 * math.pi * 0.23 * t)
    amostras[i] += 0.13 * filtrado * ondulacao
    if random.random() < 0.0006:
        amostras[i] += random.uniform(-0.5, 0.5)

# --- Sintonia no início (varredura de frequência) ---
fase = 0.0
for i in range(int(2.0 * TAXA)):
    t = i / TAXA
    freq = 300 + 1400 * (t / 2.0) ** 2
    fase += 2 * math.pi * freq / TAXA
    amostras[i] += 0.12 * math.sin(fase) * (1 - t / 2.0)

# --- Código Morse ---
MORSE = {"V": "...-", "O": "---", "L": ".-..", "T": "-", "E": "."}
UNIDADE = 0.09


def tom(inicio, duracao, freq, volume):
    a = int(inicio * TAXA)
    b = int((inicio + duracao) * TAXA)
    rampa = int(0.005 * TAXA)
    for i in range(a, min(b, N)):
        env = min(1.0, (i - a) / rampa, (b - i) / rampa)
        amostras[i] += volume * env * math.sin(2 * math.pi * freq * (i - a) / TAXA)


def morse(palavra, inicio):
    t = inicio
    for letra in palavra:
        for simbolo in MORSE[letra]:
            dur = UNIDADE if simbolo == "." else 3 * UNIDADE
            tom(t, dur, 650, 0.32)
            t += dur + UNIDADE
        t += 2 * UNIDADE
    return t


for inicio in (3.0, 14.5, 26.0):
    morse("VOLTE", inicio)

# --- Buzina de nevoeiro do farol: dois toques graves e longos ---
def buzina(inicio, duracao=1.7):
    a = int(inicio * TAXA)
    b = int((inicio + duracao) * TAXA)
    for i in range(a, min(b, N)):
        t = (i - a) / TAXA
        env = min(1.0, t / 0.15, (duracao - t) / 0.35)
        vibrato = 1 + 0.004 * math.sin(2 * math.pi * 5 * t)
        f = 98 * vibrato
        s = (math.sin(2 * math.pi * f * t)
             + 0.6 * math.sin(2 * math.pi * 2 * f * t)
             + 0.35 * math.sin(2 * math.pi * 3 * f * t)
             + 0.2 * math.sin(2 * math.pi * 4 * f * t))
        amostras[i] += 0.26 * env * s


for inicio in (8.6, 10.9, 20.4, 22.7):
    buzina(inicio)

# --- Normaliza e grava em 16 bits mono ---
pico = max(abs(x) for x in amostras)
escala = 0.9 / pico
with wave.open(sys.argv[1], "wb") as arq:
    arq.setnchannels(1)
    arq.setsampwidth(2)
    arq.setframerate(TAXA)
    arq.writeframes(b"".join(struct.pack("<h", int(x * escala * 32767)) for x in amostras))
print("ok", sys.argv[1])
