package com.example.projetodmvendas;

import android.app.Activity;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

public class TelaAdminActivity extends Activity {

    ListView listaUsuarios;
    SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_admin);

        listaUsuarios = findViewById(R.id.listaUsuarios);

        try {
            db = openOrCreateDatabase("banco_dados", Context.MODE_PRIVATE, null);
            carregarListaUsuarios();
        } catch (Exception e) {
            MostraMensagem("Erro ao abrir DB: " + e.toString());
        }
    }

    public void carregarListaUsuarios() {
        Cursor cursor = db.rawQuery("SELECT numreg AS _id, nome, email FROM usuarios ORDER BY nome ASC", null);

        if (cursor.getCount() > 0) {
            UsuarioAdapter adapter = new UsuarioAdapter(this, cursor);
            listaUsuarios.setAdapter(adapter);
        } else {
            listaUsuarios.setAdapter(null);
            MostraMensagem("Nenhum usuário encontrado.");
        }
    }

    public class UsuarioAdapter extends CursorAdapter {

        public UsuarioAdapter(Context context, Cursor c) {
            super(context, c, 0);
        }

        @Override
        public View newView(Context context, Cursor cursor, ViewGroup parent) {
            return LayoutInflater.from(context).inflate(R.layout.list_item_usuario, parent, false);
        }

        @Override
        public void bindView(View view, Context context, Cursor cursor) {
            TextView tvNomeUsuario = view.findViewById(R.id.tvNomeUsuario);
            TextView tvEmailUsuario = view.findViewById(R.id.tvEmailUsuario);
            ImageButton btnExcluirUsuario = view.findViewById(R.id.btnExcluirUsuario);

            int usuarioId = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
            String nomeUsuario = cursor.getString(cursor.getColumnIndexOrThrow("nome"));
            String emailUsuario = cursor.getString(cursor.getColumnIndexOrThrow("email"));

            tvNomeUsuario.setText(nomeUsuario);
            tvEmailUsuario.setText(emailUsuario);

            btnExcluirUsuario.setOnClickListener(v -> {
                excluirUsuario(usuarioId);
            });
        }

        private void excluirUsuario(int usuarioId) {
            db.delete("usuarios", "numreg = ?", new String[]{String.valueOf(usuarioId)});

            carregarListaUsuarios();

            MostraMensagem("Usuário excluído com sucesso.");
        }
    }

    public void MostraMensagem(String str) {
        Toast.makeText(this, str, Toast.LENGTH_SHORT).show();
    }
}