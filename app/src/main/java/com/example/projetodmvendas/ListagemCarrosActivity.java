package com.example.projetodmvendas;

import android.net.Uri;
import android.os.Bundle;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CursorAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import java.io.File;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ListagemCarrosActivity extends Activity {

    ImageButton btPesquisa, btFavoritos, btAnunciar, btPerfil;
    ListView listaCarros;
    SQLiteDatabase db;
    Cursor cursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listagem_carros);

        btPesquisa = findViewById(R.id.btPesquisa);
        btFavoritos = findViewById(R.id.btFavoritos);
        btAnunciar = findViewById(R.id.btAnunciar);
        btPerfil = findViewById(R.id.btPerfil);
        listaCarros = findViewById(R.id.listaCarros);

        try {
            db = openOrCreateDatabase("banco_dados", Context.MODE_PRIVATE, null);
            CriarTabelaCarros(db);
        } catch (Exception e) {
            MostraMensagem("Erro ao abrir DB: " + e.toString());
        }

        btFavoritos.setOnClickListener(v -> {
            Intent i = new Intent(ListagemCarrosActivity.this, FavoritosActivity.class);
            startActivity(i);
        });

        btPesquisa.setOnClickListener(v -> abrirDialogFiltro());

        btAnunciar.setOnClickListener(v -> {
            Intent i = new Intent(ListagemCarrosActivity.this, CadastrarCarroActivity.class);
            startActivity(i);
        });

        btPerfil.setOnClickListener(v -> {
            Intent i = new Intent(ListagemCarrosActivity.this, PerfilUsuarioActivity.class);
            startActivity(i);
        });

        CarregaListaDeCarros();
    }

    @Override
    protected void onResume() {
        super.onResume();
        CarregaListaDeCarros();
    }

    public void CarregaListaDeCarros() {
        if (cursor != null) cursor.close();

        cursor = db.rawQuery("SELECT numreg AS _id, modelo, marca, preco, ano, descricao, imagem1_uri, vendedor_id FROM carros ORDER BY numreg DESC", null);

        if (cursor.getCount() > 0) {
            CarroCursorAdapter adapter = new CarroCursorAdapter(this, cursor);
            listaCarros.setAdapter(adapter);
        } else {
            listaCarros.setAdapter(null);
            MostraMensagem("Nenhum anúncio encontrado. Cadastre um carro!");
        }
    }

    public class CarroCursorAdapter extends CursorAdapter {

        public CarroCursorAdapter(Context context, Cursor c) {
            super(context, c, 0);
        }

        @Override
        public View newView(Context context, Cursor cursor, ViewGroup parent) {
            return LayoutInflater.from(context).inflate(R.layout.list_item_carro, parent, false);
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
                try {
                    File arquivoImagem = new File(imagem1Uri);
                    if (arquivoImagem.exists()) {
                        imgCarro.setImageURI(Uri.fromFile(arquivoImagem));
                    } else {
                        imgCarro.setImageURI(Uri.parse(imagem1Uri));
                    }
                    imgCarro.setScaleType(ImageView.ScaleType.CENTER_CROP);
                } catch (Exception e) {
                    imgCarro.setImageResource(R.drawable.ic_placeholder_carro);
                }
            } else {
                imgCarro.setImageResource(R.drawable.ic_placeholder_carro);
            }

            String nomeVendedor = "[Desconhecido]";
            Cursor cVend = db.rawQuery("SELECT nome FROM usuarios WHERE numreg = ?", new String[]{String.valueOf(vendedorId)});
            if (cVend.moveToFirst()) nomeVendedor = cVend.getString(0);
            cVend.close();

            tvVendedor.setText("Anunciado por: " + nomeVendedor);

            view.setOnClickListener(v -> {
                Intent i = new Intent(ListagemCarrosActivity.this, ConsultaCarroActivity.class);
                i.putExtra("CARRO_ID", carroId);
                startActivity(i);
            });
        }
    }

    private void carregarTodosCarros() {
        Cursor cursor = db.rawQuery("SELECT numreg AS _id, * FROM carros ORDER BY modelo ASC", null);
        CarroCursorAdapter adapter = new CarroCursorAdapter(this, cursor);
        listaCarros.setAdapter(adapter);
    }

    private void abrirDialogFiltro() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_filtro_carros, null);
        builder.setView(view);

        Spinner spMarca = view.findViewById(R.id.spMarcaFiltro);
        Spinner spAno = view.findViewById(R.id.spAnoFiltro);
        EditText edPrecoMin = view.findViewById(R.id.edPrecoMin);
        EditText edPrecoMax = view.findViewById(R.id.edPrecoMax);

        List<String> marcas = new ArrayList<>();
        List<String> anos = new ArrayList<>();

        Cursor c1 = db.rawQuery("SELECT DISTINCT marca FROM carros ORDER BY marca", null);
        while (c1.moveToNext()) marcas.add(c1.getString(0));
        c1.close();

        Cursor c2 = db.rawQuery("SELECT DISTINCT ano FROM carros ORDER BY ano DESC", null);
        while (c2.moveToNext()) anos.add(String.valueOf(c2.getInt(0)));
        c2.close();

        marcas.add(0, "Todas");
        anos.add(0, "Todos");

        ArrayAdapter<String> adMarca = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, marcas);
        ArrayAdapter<String> adAno = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, anos);
        spMarca.setAdapter(adMarca);
        spAno.setAdapter(adAno);

        builder.setPositiveButton("Filtrar", (dialog, which) -> {
            String marca = spMarca.getSelectedItem().toString();
            String anoStr = spAno.getSelectedItem().toString();
            String precoMin = edPrecoMin.getText().toString();
            String precoMax = edPrecoMax.getText().toString();

            StringBuilder filtro = new StringBuilder(
                    "SELECT numreg AS _id, modelo, marca, preco, ano, descricao, vendedor_id, imagem1_uri, imagem2_uri, imagem3_uri FROM carros WHERE 1=1"
            );

            if (!marca.equals("Todas"))
                filtro.append(" AND marca = '").append(marca).append("'");

            if (!anoStr.equals("Todos"))
                filtro.append(" AND ano = ").append(anoStr);

            if (!precoMin.isEmpty())
                filtro.append(" AND preco >= ").append(precoMin);

            if (!precoMax.isEmpty())
                filtro.append(" AND preco <= ").append(precoMax);

            filtro.append(" ORDER BY preco ASC");

            Cursor novoCursor = db.rawQuery(filtro.toString(), null);
            CarroCursorAdapter adapter = new CarroCursorAdapter(this, novoCursor);
            listaCarros.setAdapter(adapter);
        });

        builder.setNegativeButton("Cancelar", null);
        builder.setNeutralButton("Limpar filtros", (dialog, which) -> {
            carregarTodosCarros();
        });

        builder.show();
    }

    private void CriarTabelaCarros(SQLiteDatabase db) {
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
    }

    public void MostraMensagem(String str) {
        new AlertDialog.Builder(this)
                .setTitle("Aviso")
                .setMessage(str)
                .setNeutralButton("OK", null)
                .show();
    }
}