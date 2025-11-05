package com.example.projetodmvendas;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PerfilUsuarioActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1001;

    private ImageView imgPerfil;
    private TextView tvNomeUsuario, tvEmailUsuario;
    private ImageButton btVoltar, btnEditarFoto, btAnunciar;
    private RecyclerView recyclerMeusCarros;

    private DBHelper dbHelper;
    private SQLiteDatabase db;
    private String caminhoFotoPerfil = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil_usuario);

        imgPerfil = findViewById(R.id.imgPerfil);
        tvNomeUsuario = findViewById(R.id.tvNomeUsuario);
        tvEmailUsuario = findViewById(R.id.tvEmailUsuario);
        btVoltar = findViewById(R.id.btVoltar);
        btnEditarFoto = findViewById(R.id.btnEditarFoto);
        btAnunciar = findViewById(R.id.btAnunciar);
        recyclerMeusCarros = findViewById(R.id.recyclerMeusCarros);

        dbHelper = new DBHelper(this);
        db = dbHelper.getWritableDatabase();

        carregarDadosUsuario();

        btVoltar.setOnClickListener(v -> finish());

        btnEditarFoto.setOnClickListener(v -> abrirGaleria());

        btAnunciar.setOnClickListener(v -> {
            Intent i = new Intent(PerfilUsuarioActivity.this, CadastrarCarroActivity.class);
            startActivity(i);
        });

        recyclerMeusCarros.setLayoutManager(new LinearLayoutManager(this));
        carregarMeusAnuncios();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarMeusAnuncios();
    }

    private void carregarDadosUsuario() {
        Cursor c = db.rawQuery("SELECT nome, email, foto_perfil_uri FROM usuarios WHERE numreg = ?",
                new String[]{String.valueOf(LoginCadastroActivity.USUARIO_LOGADO_ID)});

        if (c.moveToFirst()) {
            String nome = c.getString(0);
            String email = c.getString(1);
            caminhoFotoPerfil = c.getString(2);

            tvNomeUsuario.setText(nome);
            tvEmailUsuario.setText(email);

            if (caminhoFotoPerfil != null && !caminhoFotoPerfil.isEmpty()) {
                File arquivo = new File(caminhoFotoPerfil);
                if (arquivo.exists()) {
                    imgPerfil.setImageURI(Uri.fromFile(arquivo));
                } else {
                    imgPerfil.setImageURI(Uri.parse(caminhoFotoPerfil));
                }
            } else {
                imgPerfil.setImageResource(R.drawable.ic_meu_perfil);
            }
        }
        c.close();
    }

    private void carregarMeusAnuncios() {
        List<Carro> meusCarros = new ArrayList<>();

        Cursor cursor = db.rawQuery(
                "SELECT numreg AS _id, modelo, marca, preco, ano, descricao, " +
                        "imagem1_uri, vendedor_id " +
                        "FROM carros WHERE vendedor_id = ? ORDER BY numreg DESC",
                new String[]{String.valueOf(LoginCadastroActivity.USUARIO_LOGADO_ID)}
        );

        if (cursor.moveToFirst()) {
            do {
                Carro carro = new Carro();
                carro.id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
                carro.modelo = cursor.getString(cursor.getColumnIndexOrThrow("modelo"));
                carro.marca = cursor.getString(cursor.getColumnIndexOrThrow("marca"));
                carro.preco = cursor.getDouble(cursor.getColumnIndexOrThrow("preco"));
                carro.ano = cursor.getInt(cursor.getColumnIndexOrThrow("ano"));
                carro.descricao = cursor.getString(cursor.getColumnIndexOrThrow("descricao"));
                carro.imagem1Uri = cursor.getString(cursor.getColumnIndexOrThrow("imagem1_uri"));

                meusCarros.add(carro);
            } while (cursor.moveToNext());
        }
        cursor.close();

        MeusCarrosAdapter adapter = new MeusCarrosAdapter(this, meusCarros);
        recyclerMeusCarros.setAdapter(adapter);
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            caminhoFotoPerfil = salvarImagemLocal(imageUri);

            if (caminhoFotoPerfil != null) {
                imgPerfil.setImageURI(Uri.fromFile(new File(caminhoFotoPerfil)));
                atualizarFotoPerfilNoBanco(caminhoFotoPerfil);
                Toast.makeText(this, "Foto de perfil atualizada!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Erro ao salvar a imagem", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String salvarImagemLocal(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            File diretorio = new File(getFilesDir(), "imagens_perfil");
            if (!diretorio.exists()) diretorio.mkdirs();

            File arquivo = new File(diretorio, "perfil_" + LoginCadastroActivity.USUARIO_LOGADO_ID + ".jpg");
            OutputStream outputStream = new FileOutputStream(arquivo);

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            inputStream.close();
            outputStream.close();
            return arquivo.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void atualizarFotoPerfilNoBanco(String caminhoFoto) {
        ContentValues valores = new ContentValues();
        valores.put("foto_perfil_uri", caminhoFoto);
        db.update("usuarios", valores, "numreg = ?", new String[]{String.valueOf(LoginCadastroActivity.USUARIO_LOGADO_ID)});
    }

    public static class Carro {
        int id;
        String modelo;
        String marca;
        double preco;
        int ano;
        String descricao;
        String imagem1Uri;
    }

    public class MeusCarrosAdapter extends RecyclerView.Adapter<MeusCarrosAdapter.ViewHolder> {

        private final Context context;
        private final List<Carro> carros;

        public MeusCarrosAdapter(Context context, List<Carro> carros) {
            this.context = context;
            this.carros = carros;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(R.layout.list_item_carro, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Carro carro = carros.get(position);

            holder.tvModelo.setText(carro.modelo);
            holder.tvMarcaAno.setText(carro.marca + " - " + carro.ano);
            NumberFormat formato = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
            holder.tvPreco.setText(formato.format(carro.preco));
            holder.tvDescricao.setText(carro.descricao);
            holder.tvVendedor.setText("Seu anúncio");

            if (carro.imagem1Uri != null && !carro.imagem1Uri.isEmpty()) {
                File arquivoImagem = new File(carro.imagem1Uri);
                if (arquivoImagem.exists()) {
                    holder.imgCarro.setImageURI(Uri.fromFile(arquivoImagem));
                } else {
                    holder.imgCarro.setImageURI(Uri.parse(carro.imagem1Uri));
                }
            } else {
                holder.imgCarro.setImageResource(R.drawable.ic_placeholder_carro);
            }

            holder.itemView.setOnClickListener(v -> {
                Intent i = new Intent(context, EditarCarroActivity.class);
                i.putExtra("CARRO_ID", carro.id);
                context.startActivity(i);
            });
        }

        @Override
        public int getItemCount() {
            return carros.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imgCarro;
            TextView tvModelo, tvPreco, tvMarcaAno, tvDescricao, tvVendedor;

            public ViewHolder(View itemView) {
                super(itemView);
                imgCarro = itemView.findViewById(R.id.imgCarroLista);
                tvModelo = itemView.findViewById(R.id.tvModelo);
                tvPreco = itemView.findViewById(R.id.tvPreco);
                tvMarcaAno = itemView.findViewById(R.id.tvMarcaAno);
                tvDescricao = itemView.findViewById(R.id.tvDescricao);
                tvVendedor = itemView.findViewById(R.id.tvVendedor);
            }
        }
    }
}