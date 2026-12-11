package com.example.arquivo042;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.view.View;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.arquivo042.databinding.ActivityCentralBinding;

/**
 * Tela 1 — Central de Investigação.
 * Valida a identificação do investigador e abre o dossiê por Intent explícita.
 */
public class CentralActivity extends AppCompatActivity {

    private static final int TAMANHO_MINIMO_CODINOME = 3;
    private static final String CODIGO_DE_ACESSO = "042";
    private static final int PRONTIDAO_MINIMA = 50;

    private ActivityCentralBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCentralBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        aplicarMargensDoSistema();
        configurarSeekBar();
        binding.btnLimpar.setOnClickListener(v -> limparFormulario());
        binding.btnAcessar.setOnClickListener(v -> acessarDossie());
    }

    /**
     * Soma ao padding do layout o espaço da barra de status, da barra de navegação
     * e do teclado, para o conteúdo não ficar escondido atrás deles.
     */
    private void aplicarMargensDoSistema() {
        View raiz = binding.getRoot();
        int esquerda = raiz.getPaddingLeft();
        int topo = raiz.getPaddingTop();
        int direita = raiz.getPaddingRight();
        int base = raiz.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(raiz, (view, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(esquerda + barras.left, topo + barras.top,
                    direita + barras.right, base + barras.bottom);
            return insets;
        });
    }

    /** Atualiza o percentual de prontidão em tempo real. */
    private void configurarSeekBar() {
        atualizarProntidao(binding.seekProntidao.getProgress());

        binding.seekProntidao.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                atualizarProntidao(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Não utilizado
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Não utilizado
            }
        });
    }

    private void atualizarProntidao(int valor) {
        binding.txtValorProntidao.setText(getString(R.string.valor_prontidao, valor));
        // Verde quando atinge o mínimo exigido, âmbar enquanto estiver abaixo dele
        int cor = valor >= PRONTIDAO_MINIMA ? R.color.verde_radar : R.color.ambar;
        binding.txtValorProntidao.setTextColor(ContextCompat.getColor(this, cor));
    }

    private void acessarDossie() {
        if (!acessoValido()) {
            return;
        }
        Intent intent = new Intent(this, DossieActivity.class); // Intent explícita
        startActivity(intent);
    }

    private boolean acessoValido() {
        binding.tilCodinome.setError(null);
        binding.tilCodigo.setError(null);

        if (textoDe(binding.edtCodinome).length() < TAMANHO_MINIMO_CODINOME) {
            binding.tilCodinome.setError(getString(R.string.erro_codinome));
            binding.edtCodinome.requestFocus();
            return false;
        }

        // Comparação como texto: "42" não é aceito, apenas "042"
        if (!textoDe(binding.edtCodigo).equals(CODIGO_DE_ACESSO)) {
            binding.tilCodigo.setError(getString(R.string.erro_codigo));
            binding.edtCodigo.requestFocus();
            return false;
        }

        if (binding.seekProntidao.getProgress() < PRONTIDAO_MINIMA) {
            binding.txtValorProntidao.setTextColor(ContextCompat.getColor(this, R.color.vermelho_carimbo));
            Toast.makeText(this, R.string.erro_prontidao, Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    /** Restaura o formulário ao estado inicial. */
    private void limparFormulario() {
        binding.edtCodinome.setText("");
        binding.edtCodigo.setText("");
        binding.tilCodinome.setError(null);
        binding.tilCodigo.setError(null);
        binding.seekProntidao.setProgress(0);
        binding.edtCodinome.requestFocus();
        Toast.makeText(this, R.string.formulario_limpo, Toast.LENGTH_SHORT).show();
    }

    private String textoDe(EditText campo) {
        Editable texto = campo.getText();
        return texto == null ? "" : texto.toString().trim();
    }
}
