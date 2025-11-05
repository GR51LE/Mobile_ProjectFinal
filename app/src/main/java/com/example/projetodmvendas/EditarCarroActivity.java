package com.example.projetodmvendas;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class EditarCarroActivity extends Activity {

    EditText edmodelo, edmarca, edpreco, edano, eddescricao;
    ImageButton btImagem1, btImagem2, btImagem3, btAtualizar, btVoltar, btDeletar;
    SQLiteDatabase db;

    String uriImagem1 = "";
    String uriImagem2 = "";
    String uriImagem3 = "";

    int idCarro;

    private static final int PICK_IMAGE_REQUEST_1 = 1;
    private static final int PICK_IMAGE_REQUEST_2 = 2;
    private static final int PICK_IMAGE_REQUEST_3 = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_carro);

        idCarro = getIntent().getIntExtra("CARRO_ID", -1);

        if (idCarro == -1) {
            Toast.makeText(this, "Erro ao carregar anúncio!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        edmodelo = findViewById(R.id.edmodelo);
        edmarca = findViewById(R.id.edmarca);
        edpreco = findViewById(R.id.edpreco);
        edano = findViewById(R.id.edano);
        eddescricao = findViewById(R.id.eddescricao);

        btImagem1 = findViewById(R.id.btImagem1);
        btImagem2 = findViewById(R.id.btImagem2);
        btImagem3 = findViewById(R.id.btImagem3);

        btVoltar = findViewById(R.id.btVoltar);
        btAtualizar = findViewById(R.id.btAtualizar);
        btDeletar = findViewById(R.id.btDeletar);

        db = openOrCreateDatabase("banco_dados", Context.MODE_PRIVATE, null);

        carregarDados();

        btImagem1.setOnClickListener(v -> selecionarImagem(PICK_IMAGE_REQUEST_1));
        btImagem2.setOnClickListener(v -> selecionarImagem(PICK_IMAGE_REQUEST_2));
        btImagem3.setOnClickListener(v -> selecionarImagem(PICK_IMAGE_REQUEST_3));

        btAtualizar.setOnClickListener(v -> atualizarCarro());
        btVoltar.setOnClickListener(v -> finish());
        btDeletar.setOnClickListener(v -> confirmarExclusao());
    }

    private void carregarDados() {
        Cursor cursor = db.rawQuery(
                "SELECT modelo, marca, preco, ano, descricao, imagem1_uri, imagem2_uri, imagem3_uri FROM carros WHERE numreg = ?",
                new String[]{String.valueOf(idCarro)}
        );

        if (cursor.moveToFirst()) {
            edmodelo.setText(cursor.getString(0));
            edmarca.setText(cursor.getString(1));
            edpreco.setText(cursor.getString(2));
            edano.setText(cursor.getString(3));
            eddescricao.setText(cursor.getString(4));

            uriImagem1 = cursor.getString(5);
            uriImagem2 = cursor.getString(6);
            uriImagem3 = cursor.getString(7);

            carregarImagem(btImagem1, uriImagem1);
            carregarImagem(btImagem2, uriImagem2);
            carregarImagem(btImagem3, uriImagem3);
        }

        cursor.close();
    }

    private void carregarImagem(ImageButton btn, String caminho) {
        if (caminho != null && !caminho.isEmpty()) {
            btn.setImageURI(Uri.fromFile(new File(caminho)));
            btn.setScaleType(ImageButton.ScaleType.CENTER_CROP);
        }
    }

    private void selecionarImagem(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, requestCode);
    }

    private String salvarImagemLocal(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            String nomeArquivo = "carro_" + System.currentTimeMillis() + ".jpg";
            File arquivo = new File(getFilesDir(), nomeArquivo);
            OutputStream outputStream = new FileOutputStream(arquivo);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            inputStream.close();
            outputStream.close();

            return arquivo.getAbsolutePath();

        } catch (Exception e) {
            Toast.makeText(this, "Erro ao salvar imagem: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return "";
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            Uri imagemSelecionada = data.getData();
            String caminho = salvarImagemLocal(imagemSelecionada);

            if (requestCode == PICK_IMAGE_REQUEST_1) {
                uriImagem1 = caminho;
                carregarImagem(btImagem1, uriImagem1);
            } else if (requestCode == PICK_IMAGE_REQUEST_2) {
                uriImagem2 = caminho;
                carregarImagem(btImagem2, uriImagem2);
            } else if (requestCode == PICK_IMAGE_REQUEST_3) {
                uriImagem3 = caminho;
                carregarImagem(btImagem3, uriImagem3);
            }
        }
    }

    private void atualizarCarro() {
        ContentValues valores = new ContentValues();
        valores.put("modelo", edmodelo.getText().toString());
        valores.put("marca", edmarca.getText().toString());
        valores.put("preco", edpreco.getText().toString());
        valores.put("ano", edano.getText().toString());
        valores.put("descricao", eddescricao.getText().toString());
        valores.put("imagem1_uri", uriImagem1);
        valores.put("imagem2_uri", uriImagem2);
        valores.put("imagem3_uri", uriImagem3);

        int linhas = db.update("carros", valores, "numreg = ?", new String[]{String.valueOf(idCarro)});

        if (linhas > 0) {
            Toast.makeText(this, "Anúncio atualizado com sucesso!", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Erro ao atualizar!", Toast.LENGTH_LONG).show();
        }
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle("Excluir anúncio")
                .setMessage("Tem certeza que deseja excluir este anúncio?")
                .setPositiveButton("Sim", (dialog, which) -> excluirCarro())
                .setNegativeButton("Não", null)
                .show();
    }

    private void excluirCarro() {
        db.delete("carros", "numreg = ?", new String[]{String.valueOf(idCarro)});
        Toast.makeText(this, "Anúncio excluído", Toast.LENGTH_LONG).show();
        finish();
    }
}