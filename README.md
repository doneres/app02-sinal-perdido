# Arquivo 042: O Sinal Perdido

Jogo de mistério para Android (Java), feito para a atividade **APP 02**.

Você entra como investigador, lê o dossiê, ouve uma gravação e descobre **quem enviou um sinal misterioso** durante a madrugada.

## Autoria

| | |
|---|---|
| **Aluno** | Douglas Neres Cavalcanti |
| **Matrícula** | 20242012000180 |
| **Disciplina** | DESENVOLVIMENTO DE APLICATIVOS P DISPOSITIVOS MOVÉIS - 2026/2 C01 |
| **Professor** | [Fernando Gonçalves Abadia](https://github.com/ferdinandiz) |
| **Entrega** | 11 de Dezembro de 2026 |

## Como jogar

1. **Central:** digite um codinome, o código **042** e deixe a prontidão em **50% ou mais**.
2. **Dossiê:** leia as pistas e ouça o áudio.
3. **Solução:** escreva o nome do responsável e justifique.

## O caso

Às 03:17, uma rádio do litoral capta uma mensagem em código Morse. Ela chega no canal de um barco que sumiu no mar há um ano.

**Suspeitos:** Helena (astrônoma), Tomás (radioamador), Iara (técnica) e Caio (zelador do farol).

**Pistas:**
- 📄 **Texto:** o sinal veio do leste, numa noite de neblina.
- 🗺️ **Mapa:** a leste ficam a pousada e o farol.
- 🔊 **Áudio:** ouve-se a buzina do farol e o Morse diz "VOLTE".

<details>
<summary><b>Ver solução (spoiler)</b></summary>

**Caio.** A buzina do farol aparece na gravação, e da pousada ela não se ouve. Então o sinal saiu do farol.
</details>

## Telas

| Tela 1: Central | Tela 2: Dossiê |
|---|---|
| Formulário de acesso com validação | Resumo, suspeitos e pistas |
| Botões **Limpar** e **Acessar dossiê** | Player de áudio (tocar, pausar, início, ±10 s) |
| | Campo de resposta e botão **Verificar solução** |

## O que foi usado

- Java, XML e View Binding
- ConstraintLayout, LinearLayout e NestedScrollView
- Chain, Guideline e Bias
- MediaPlayer com áudio em `res/raw`
- Intent explícita para trocar de tela

## Créditos

- **Imagens:** desenhos vetoriais próprios.
- **Áudio:** produção própria, gerado pelo script `ferramentas/gerar_audio.py`.

## Como rodar

Abra a pasta no **Android Studio** e clique em **Run ▶**.

Ou pelo terminal:
```
.\gradlew.bat installDebug
```
