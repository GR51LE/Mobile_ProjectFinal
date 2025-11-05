package com.example.projetodmvendas;

import android.os.Bundle;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class CadastrarCarroActivity extends Activity {

    EditText edmodelo, edmarca, edpreco, edano, eddescricao;
    ImageButton btImagem1, btImagem2, btImagem3, btSalvarAnuncio, btCancelar;
    SQLiteDatabase db;

    private String uriImagem1 = "";
    private String uriImagem2 = "";
    private String uriImagem3 = "";

    private static final int PICK_IMAGE_REQUEST_1 = 1;
    private static final int PICK_IMAGE_REQUEST_2 = 2;
    private static final int PICK_IMAGE_REQUEST_3 = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastrar_carro);

        edmodelo = findViewById(R.id.edmodelo);
        edmarca = findViewById(R.id.edmarca);
        edpreco = findViewById(R.id.edpreco);
        edano = findViewById(R.id.edano);
        eddescricao = findViewById(R.id.eddescricao);

        btImagem1 = findViewById(R.id.btImagem1);
        btImagem2 = findViewById(R.id.btImagem2);
        btImagem3 = findViewById(R.id.btImagem3);

        btSalvarAnuncio = findViewById(R.id.btSalvarAnuncio);
        btCancelar = findViewById(R.id.btCancelar);

        try {
            db = openOrCreateDatabase("banco_dados", Context.MODE_PRIVATE, null);
            CriarTabelaCarros(db);
        } catch (Exception e) {
            MostraMensagem("Erro ao abrir DB: " + e.toString());
        }

        btImagem1.setOnClickListener(v -> selecionarImagem(PICK_IMAGE_REQUEST_1));
        btImagem2.setOnClickListener(v -> selecionarImagem(PICK_IMAGE_REQUEST_2));
        btImagem3.setOnClickListener(v -> selecionarImagem(PICK_IMAGE_REQUEST_3));

        btSalvarAnuncio.setOnClickListener(v -> salvarAnuncio());

        btCancelar.setOnClickListener(v -> finish());
    }


    private void selecionarImagem(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, requestCode);
    }

    private String salvarImagemLocal(Uri imageUri) {
        try {
            Context context = getApplicationContext();
            InputStream inputStream = context.getContentResolver().openInputStream(imageUri);

            String nomeArquivo = "carro_" + System.currentTimeMillis() + ".jpg";
            File arquivoDestino = new File(context.getFilesDir(), nomeArquivo);

            OutputStream outputStream = new FileOutputStream(arquivoDestino);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            inputStream.close();
            outputStream.close();

            return arquivoDestino.getAbsolutePath();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erro ao salvar imagem localmente: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return "";
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();

            String caminhoLocal = salvarImagemLocal(imageUri);
            ImageButton targetButton = null;

            if (requestCode == PICK_IMAGE_REQUEST_1) {
                uriImagem1 = caminhoLocal;
                targetButton = btImagem1;
            } else if (requestCode == PICK_IMAGE_REQUEST_2) {
                uriImagem2 = caminhoLocal;
                targetButton = btImagem2;
            } else if (requestCode == PICK_IMAGE_REQUEST_3) {
                uriImagem3 = caminhoLocal;
                targetButton = btImagem3;
            }

            if (targetButton != null) {
                targetButton.setImageURI(Uri.fromFile(new File(caminhoLocal)));
                targetButton.setScaleType(ImageButton.ScaleType.CENTER_CROP);
            }
        }
    }

    private void salvarAnuncio() {
        String modelo = edmodelo.getText().toString();
        String marca = edmarca.getText().toString();
        String precoStr = edpreco.getText().toString();
        String anoStr = edano.getText().toString();
        String descricao = eddescricao.getText().toString();

        if (modelo.isEmpty() || marca.isEmpty() || precoStr.isEmpty() || anoStr.isEmpty()) {
            MostraMensagem("Por favor, preencha todos os campos obrigatórios do veículo.");
            return;
        }

        try {
            double preco = Double.parseDouble(precoStr);
            int ano = Integer.parseInt(anoStr);

            ContentValues valores = new ContentValues();
            valores.put("modelo", modelo);
            valores.put("marca", marca);
            valores.put("preco", preco);
            valores.put("ano", ano);
            valores.put("descricao", descricao);
            valores.put("vendedor_id", LoginCadastroActivity.USUARIO_LOGADO_ID);
            valores.put("imagem1_uri", uriImagem1);
            valores.put("imagem2_uri", uriImagem2);
            valores.put("imagem3_uri", uriImagem3);


            long resultado = db.insert("carros", null, valores);

            if (resultado > 0) {
                Toast.makeText(this, "Anúncio criado com sucesso!", Toast.LENGTH_LONG).show();
                finish();
            } else {
                MostraMensagem("Erro ao registrar o anúncio.");
            }
        } catch (NumberFormatException e) {
            MostraMensagem("Preço ou Ano inválidos. Verifique a formatação.");
        } catch (Exception e) {
            MostraMensagem("Erro de DB: " + e.toString());
        }
    }

    private void CriarTabelaCarros(SQLiteDatabase db) {
        try {
            db.execSQL("CREATE TABLE IF NOT EXISTS carros (" +
                    "numreg INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "modelo VARCHAR, " +
                    "marca VARCHAR, " +
                    "preco REAL, " +
                    "ano INTEGER, " +
                    "descricao VARCHAR, " +
                    "vendedor_id INTEGER, " +
                    "imagem1_uri VARCHAR, " +
                    "imagem2_uri VARCHAR, " +
                    "imagem3_uri VARCHAR)");
        } catch (Exception e) {
            MostraMensagem("Erro ao criar tabela: " + e.toString());
        }
    }

    public void MostraMensagem(String str) {
        AlertDialog.Builder dialogo = new AlertDialog.Builder(CadastrarCarroActivity.this);
        dialogo.setTitle("Aviso");
        dialogo.setMessage(str);
        dialogo.setNeutralButton("OK", null);
        dialogo.show();
    }
}