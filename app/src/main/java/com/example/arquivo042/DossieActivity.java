package com.example.arquivo042;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.arquivo042.databinding.ActivityDossieBinding;

import java.util.Locale;

/**
 * Tela 2 — Dossiê do Caso.
 * Apresenta as evidências, controla a gravação interceptada e verifica a solução.
 */
public class DossieActivity extends AppCompatActivity {

    /** Solução do caso: o responsável pela transmissão. */
    private static final String SOLUCAO = "Caio";
    private static final String SOLUCAO_NOME_COMPLETO = "Caio Duarte";

    private static final int SALTO_MS = 10_000;
    private static final int TAMANHO_MINIMO_JUSTIFICATIVA = 20;
    private static final long INTERVALO_TEMPO_MS = 250;

    private ActivityDossieBinding binding;
    private MediaPlayer mediaPlayer;

    /** Atualiza o tempo "00:12 / 00:32" enquanto o áudio toca. */
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable atualizadorTempo = new Runnable() {
        @Override
        public void run() {
            atualizarTempo();
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                handler.postDelayed(this, INTERVALO_TEMPO_MS);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDossieBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // MediaPlayer criado uma única vez, no onCreate, e reutilizado pelos controles
        mediaPlayer = MediaPlayer.create(this, R.raw.sinal_042);
        mediaPlayer.setOnCompletionListener(mp -> {
            mostrarEstado(R.string.estado_concluido);
            atualizarTempo();
        });
        mostrarEstado(R.string.estado_aguardando);
        atualizarTempo();

        configurarControlesDeAudio();
        binding.btnVerificar.setOnClickListener(v -> verificarSolucao());
        binding.btnVoltarCentral.setOnClickListener(v -> finish());
    }

    // ===================== Áudio =====================

    private void configurarControlesDeAudio() {
        binding.btnReproduzir.setOnClickListener(v -> reproduzir());
        binding.btnPausar.setOnClickListener(v -> pausar());
        binding.btnInicio.setOnClickListener(v -> voltarAoInicio());
        binding.btnRecuar.setOnClickListener(v -> recuar());
        binding.btnAvancar.setOnClickListener(v -> avancar());
    }

    private void reproduzir() {
        if (mediaPlayer == null || mediaPlayer.isPlaying()) {
            return;
        }
        mediaPlayer.start(); // retoma de onde parou (ou recomeça após a conclusão)
        mostrarEstado(R.string.estado_reproduzindo);
        iniciarAtualizacaoDoTempo();
    }

    private void pausar() {
        if (mediaPlayer == null || !mediaPlayer.isPlaying()) {
            return;
        }
        mediaPlayer.pause();
        mostrarEstado(R.string.estado_pausado);
        atualizarTempo();
    }

    /** Volta ao início com pause() + seekTo(0), sem usar stop(). */
    private void voltarAoInicio() {
        if (mediaPlayer == null) {
            return;
        }
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
        mediaPlayer.seekTo(0);
        mostrarEstado(R.string.estado_parado);
        atualizarTempo();
    }

    /** Recua 10 s sem permitir posição menor que zero. */
    private void recuar() {
        if (mediaPlayer == null) {
            return;
        }
        int novaPosicao = Math.max(0, mediaPlayer.getCurrentPosition() - SALTO_MS);
        mediaPlayer.seekTo(novaPosicao);
        atualizarTempo();
    }

    /** Avança 10 s sem ultrapassar a duração total do áudio. */
    private void avancar() {
        if (mediaPlayer == null) {
            return;
        }
        int novaPosicao = Math.min(mediaPlayer.getDuration(), mediaPlayer.getCurrentPosition() + SALTO_MS);
        mediaPlayer.seekTo(novaPosicao);
        atualizarTempo();
    }

    private void mostrarEstado(@StringRes int estado) {
        binding.txtEstadoAudio.setText(estado);
    }

    private void iniciarAtualizacaoDoTempo() {
        handler.removeCallbacks(atualizadorTempo);
        handler.post(atualizadorTempo);
    }

    private void atualizarTempo() {
        if (mediaPlayer == null) {
            return;
        }
        binding.txtTempoAudio.setText(getString(R.string.tempo_audio,
                formatarTempo(mediaPlayer.getCurrentPosition()),
                formatarTempo(mediaPlayer.getDuration())));
    }

    private String formatarTempo(int milissegundos) {
        int totalSegundos = milissegundos / 1000;
        return String.format(Locale.ROOT, "%02d:%02d", totalSegundos / 60, totalSegundos % 60);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Ao sair da tela (ou do app), a gravação é pausada
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            mostrarEstado(R.string.estado_pausado);
        }
        handler.removeCallbacks(atualizadorTempo);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(atualizadorTempo);
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        super.onDestroy();
    }

    // ===================== Solução =====================

    private void verificarSolucao() {
        binding.tilResposta.setError(null);
        binding.tilJustificativa.setError(null);

        String resposta = textoDe(binding.edtResposta);
        String justificativa = textoDe(binding.edtJustificativa);

        if (resposta.isEmpty()) {
            binding.tilResposta.setError(getString(R.string.erro_resposta_vazia));
            binding.edtResposta.requestFocus();
            return;
        }
        if (justificativa.length() < TAMANHO_MINIMO_JUSTIFICATIVA) {
            binding.tilJustificativa.setError(getString(R.string.erro_justificativa_curta));
            binding.edtJustificativa.requestFocus();
            return;
        }

        // trim() já foi aplicado; equalsIgnoreCase ignora maiúsculas/minúsculas
        boolean correta = resposta.equalsIgnoreCase(SOLUCAO)
                || resposta.equalsIgnoreCase(SOLUCAO_NOME_COMPLETO);

        if (correta) {
            String texto = getString(R.string.resultado_correto) + "\n\n" + getString(R.string.epilogo);
            mostrarResultado(texto, R.color.verde_radar);
        } else {
            // A resposta correta não é revelada; o jogador pode tentar novamente
            mostrarResultado(getString(R.string.resultado_incorreto), R.color.vermelho_carimbo);
        }
    }

    private void mostrarResultado(String texto, int cor) {
        binding.txtResultado.setText(texto);
        binding.txtResultado.setTextColor(ContextCompat.getColor(this, cor));
        binding.txtResultado.setVisibility(View.VISIBLE);
    }

    private String textoDe(EditText campo) {
        Editable texto = campo.getText();
        return texto == null ? "" : texto.toString().trim();
    }
}
