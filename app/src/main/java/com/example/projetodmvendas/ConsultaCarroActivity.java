package com.example.projetodmvendas;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ConsultaCarroActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private ViewPager2 viewPagerImagens;
    private LinearLayout indicadorImagens;
    private TextView tvModelo, tvPreco, tvDescricao, tvMarca, tvAno, tvVendedor;
    private ImageButton btVoltar, btFavoritar;

    private int carroId;
    private boolean isFavoritado = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consulta_carro);

        dbHelper = new DBHelper(this);

        viewPagerImagens = findViewById(R.id.viewPagerImagens);
        indicadorImagens = findViewById(R.id.indicadorImagens);
        tvModelo = findViewById(R.id.tvModelo);
        tvPreco = findViewById(R.id.tvPreco);
        tvDescricao = findViewById(R.id.tvDescricao);
        tvMarca = findViewById(R.id.tvMarca);
        tvAno = findViewById(R.id.tvAno);
        tvVendedor = findViewById(R.id.tvVendedor);

        btVoltar = findViewById(R.id.btVoltar);
        btFavoritar = findViewById(R.id.btFavoritar);

        carroId = getIntent().getIntExtra("CARRO_ID", -1);

        if (carroId == -1) {
            Toast.makeText(this, "ID do carro inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btVoltar.setOnClickListener(v -> finish());

        verificarFavorito();

        btFavoritar.setOnClickListener(v -> {
            if (isFavoritado) {
                removerFavorito();
            } else {
                adicionarFavorito();
            }
        });

        carregarDadosCarro(carroId);
    }

    private void verificarFavorito() {
        Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT id FROM favoritos WHERE usuario_id = ? AND carro_id = ?",
                new String[]{String.valueOf(LoginCadastroActivity.USUARIO_LOGADO_ID), String.valueOf(carroId)}
        );

        isFavoritado = c.moveToFirst();
        c.close();

        atualizarIconeFavorito();
    }

    private void atualizarIconeFavorito() {
        if (isFavoritado) {
            btFavoritar.setImageResource(R.drawable.ic_favorito_cheio);
        } else {
            btFavoritar.setImageResource(R.drawable.ic_favorito_vazio);
        }
    }

    private void adicionarFavorito() {
        dbHelper.getWritableDatabase().execSQL(
                "INSERT INTO favoritos (usuario_id, carro_id) VALUES (?, ?)",
                new Object[]{LoginCadastroActivity.USUARIO_LOGADO_ID, carroId}
        );

        isFavoritado = true;
        atualizarIconeFavorito();

        Toast.makeText(this, "Adicionado aos favoritos ✅", Toast.LENGTH_SHORT).show();
    }

    private void removerFavorito() {
        dbHelper.getWritableDatabase().execSQL(
                "DELETE FROM favoritos WHERE usuario_id = ? AND carro_id = ?",
                new Object[]{LoginCadastroActivity.USUARIO_LOGADO_ID, carroId}
        );

        isFavoritado = false;
        atualizarIconeFavorito();

        Toast.makeText(this, "Removido dos favoritos ❌", Toast.LENGTH_SHORT).show();
    }

    private void carregarDadosCarro(int carroId) {
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT modelo, marca, preco, ano, descricao, imagem1_uri, imagem2_uri, imagem3_uri, vendedor_id FROM carros WHERE numreg = ?",
                new String[]{String.valueOf(carroId)}
        );

        if (cursor.moveToFirst()) {
            String modelo = cursor.getString(0);
            String marca = cursor.getString(1);
            double preco = cursor.getDouble(2);
            int ano = cursor.getInt(3);
            String descricao = cursor.getString(4);
            String img1 = cursor.getString(5);
            String img2 = cursor.getString(6);
            String img3 = cursor.getString(7);
            int vendedorId = cursor.getInt(8);

            tvModelo.setText(modelo);
            tvMarca.setText(marca);
            tvAno.setText(String.valueOf(ano));
            NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
            tvPreco.setText(nf.format(preco));
            tvDescricao.setText(descricao);

            String nomeVendedor = "[Desconhecido]";
            Cursor cVend = dbHelper.getReadableDatabase().rawQuery(
                    "SELECT nome FROM usuarios WHERE numreg = ?",
                    new String[]{String.valueOf(vendedorId)}
            );
            if (cVend.moveToFirst()) nomeVendedor = cVend.getString(0);
            cVend.close();
            tvVendedor.setText("Anunciado por: " + nomeVendedor);

            List<String> imagens = new ArrayList<>();
            if (img1 != null && !img1.isEmpty()) imagens.add(img1);
            if (img2 != null && !img2.isEmpty()) imagens.add(img2);
            if (img3 != null && !img3.isEmpty()) imagens.add(img3);

            if (!imagens.isEmpty()) {
                CarroImagemAdapter adapter = new CarroImagemAdapter(this, imagens);
                viewPagerImagens.setAdapter(adapter);

                viewPagerImagens.setPageTransformer((page, position) -> {
                    float abs = Math.abs(position);
                    page.setScaleY(1 - 0.15f * abs);
                    page.setAlpha(1 - 0.5f * abs);
                });

                adicionarIndicadores(imagens.size(), 0);
                viewPagerImagens.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                    @Override
                    public void onPageSelected(int position) {
                        super.onPageSelected(position);
                        adicionarIndicadores(imagens.size(), position);
                    }
                });
            } else {
                Toast.makeText(this, "Nenhuma imagem disponível", Toast.LENGTH_SHORT).show();
            }

        } else {
            Toast.makeText(this, "Carro não encontrado", Toast.LENGTH_SHORT).show();
            finish();
        }
        cursor.close();
    }

    private void adicionarIndicadores(int total, int posicaoAtiva) {
        indicadorImagens.removeAllViews();
        for (int i = 0; i < total; i++) {
            View ponto = new View(this);
            int tamanho = 16;
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(tamanho, tamanho);
            params.setMargins(8, 0, 8, 0);
            ponto.setLayoutParams(params);
            ponto.setBackgroundResource(i == posicaoAtiva
                    ? R.drawable.indicador_ativo
                    : R.drawable.indicador_inativo);
            indicadorImagens.addView(ponto);
        }
    }
}