package com.example.projetodmvendas;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.text.NumberFormat;
import java.util.Locale;

public class FavoritosActivity extends AppCompatActivity {

    private ListView listaFavoritos;
    private DBHelper dbHelper;
    private SQLiteDatabase db;
    private ImageButton btVoltar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favoritos);

        listaFavoritos = findViewById(R.id.listaFavoritos);
        btVoltar = findViewById(R.id.btVoltar);

        dbHelper = new DBHelper(this);
        db = dbHelper.getWritableDatabase();

        btVoltar.setOnClickListener(v -> finish());

        CarregarFavoritos();
    }

    private void CarregarFavoritos() {
        Cursor cursor = db.rawQuery(
                "SELECT carros.numreg AS _id, modelo, marca, preco, ano, descricao, imagem1_uri, vendedor_id " +
                        "FROM carros " +
                        "INNER JOIN favoritos ON carros.numreg = favoritos.carro_id " +
                        "WHERE favoritos.usuario_id = ? " +
                        "ORDER BY carros.numreg DESC",
                new String[]{String.valueOf(LoginCadastroActivity.USUARIO_LOGADO_ID)}
        );

        if (cursor.getCount() > 0) {
            CarroCursorAdapter adapter = new CarroCursorAdapter(this, cursor);
            listaFavoritos.setAdapter(adapter);
        } else {
            listaFavoritos.setAdapter(null);
            Toast.makeText(this, "Você não tem favoritos ainda.", Toast.LENGTH_SHORT).show();
        }
    }

    public class CarroCursorAdapter extends CursorAdapter {

        public CarroCursorAdapter(FavoritosActivity context, Cursor c) {
            super(context, c, 0);
        }

        @Override
        public View newView(Context context, Cursor cursor, ViewGroup parent) {
            return getLayoutInflater().inflate(R.layout.list_item_carro, parent, false);
        }

        @Override
        public void bindView(View view, Context context, Cursor cursor) {
            ImageView imgCarro = view.findViewById(R.id.imgCarroLista);
            TextView tvModelo = view.findViewById(R.id.tvModelo);
            TextView tvPreco = view.findViewById(R.id.tvPreco);
            TextView tvMarcaAno = view.findViewById(R.id.tvMarcaAno);
            TextView tvDescricao = view.findViewById(R.id.tvDescricao);
            TextView tvVendedor = view.findViewById(R.id.tvVendedor);

            int carroId = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
            String modelo = cursor.getString(cursor.getColumnIndexOrThrow("modelo"));
            String marca = cursor.getString(cursor.getColumnIndexOrThrow("marca"));
            int ano = cursor.getInt(cursor.getColumnIndexOrThrow("ano"));
            double preco = cursor.getDouble(cursor.getColumnIndexOrThrow("preco"));
            String descricao = cursor.getString(cursor.getColumnIndexOrThrow("descricao"));
            String imagem1Uri = cursor.getString(cursor.getColumnIndexOrThrow("imagem1_uri"));
            int vendedorId = cursor.getInt(cursor.getColumnIndexOrThrow("vendedor_id"));

            tvModelo.setText(modelo);
            tvMarcaAno.setText(marca + " - " + ano);
            tvDescricao.setText("Descrição: " + descricao);
            NumberFormat formatoMoeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
            tvPreco.setText(formatoMoeda.format(preco));

            if (imagem1Uri != null && !imagem1Uri.isEmpty()) {
                imgCarro.setImageURI(Uri.fromFile(new File(imagem1Uri)));
            } else {
                imgCarro.setImageResource(R.drawable.ic_placeholder_carro);
            }

            String nomeVendedor = "[Desconhecido]";
            Cursor cVend = db.rawQuery("SELECT nome FROM usuarios WHERE numreg = ?", new String[]{String.valueOf(vendedorId)});
            if (cVend.moveToFirst()) nomeVendedor = cVend.getString(0);
            cVend.close();

            tvVendedor.setText("Anunciado por: " + nomeVendedor);

            view.setOnClickListener(v -> {
                Intent i = new Intent(FavoritosActivity.this, ConsultaCarroActivity.class);
                i.putExtra("CARRO_ID", carroId);
                startActivity(i);
            });
        }
    }
}