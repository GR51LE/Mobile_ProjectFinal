package com.example.projetodmvendas;

import android.os.Bundle;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

public class LoginCadastroActivity extends Activity {

    EditText edNomeUsuario, edEmailUsuario, edSenhaUsuario;
    Button btCadastrar, btAcessarMenu;
    SQLiteDatabase db;

    public static int USUARIO_LOGADO_ID = -1;
    public static String USUARIO_LOGADO_EMAIL = "";
    private static final String senha_admin = "admin";
    private static final String email_admin = "admin@gmail.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_cadastro);

        edNomeUsuario = (EditText) findViewById(R.id.edNomeUsuario);
        edEmailUsuario = (EditText) findViewById(R.id.edEmailUsuario);
        edSenhaUsuario = (EditText) findViewById(R.id.edSenhaUsuario);

        btCadastrar = (Button) findViewById(R.id.btCadastrar);
        btAcessarMenu = (Button) findViewById(R.id.btAcessarMenu);

        try {
            db = openOrCreateDatabase("banco_dados", Context.MODE_PRIVATE, null);
            CriarTabelaUsuarios(db);
            AlterarTabelaUsuarios(db);
        } catch (Exception e) {
            MostraMensagem("Erro ao abrir DB: " + e.toString());
        }

        btCadastrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nome = edNomeUsuario.getText().toString().trim();
                String email = edEmailUsuario.getText().toString().trim();
                String senha = edSenhaUsuario.getText().toString().trim();

                if (nome.length() < 3 || email.length() < 5 || senha.length() < 4) {
                    MostraMensagem("Preencha todos os campos. Senha deve ter no mínimo 4 caracteres.");
                    return;
                }

                try {
                    ContentValues cv = new ContentValues();
                    cv.put("nome", nome);
                    cv.put("email", email);
                    cv.put("senha", senha);

                    long resultado = db.insert("usuarios", null, cv);

                    if (resultado > 0) {
                        MostraMensagem("Conta criada com sucesso! Faça login abaixo.");
                        edNomeUsuario.setText("");
                        edEmailUsuario.setText("");
                        edSenhaUsuario.setText("");
                    } else {
                        MostraMensagem("Erro ao cadastrar usuário.");
                    }
                } catch (Exception e) {
                    MostraMensagem("Erro de DB: " + e.toString());
                }
            }
        });

        btAcessarMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String nome = edNomeUsuario.getText().toString().trim();
                String email = edEmailUsuario.getText().toString().trim();
                String senha = edSenhaUsuario.getText().toString().trim();

                if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
                    MostraMensagem("Preencha Nome, Email e Senha para fazer login.");
                    return;
                }

                if (email.equals(email_admin) && senha.equals(senha_admin)) {
                    // Caso seja admin, redireciona para a tela de administração
                    Intent i = new Intent(LoginCadastroActivity.this, TelaAdminActivity.class);
                    startActivity(i);
                    finish();
                    return;
                }

                Cursor c = db.query("usuarios",
                        new String[] {"numreg", "email"},
                        "nome=? AND email=? AND senha=?",
                        new String[]{nome, email, senha},
                        null, null, null);

                if (c.moveToFirst()) {

                    USUARIO_LOGADO_ID = c.getInt(c.getColumnIndexOrThrow("numreg"));
                    USUARIO_LOGADO_EMAIL = c.getString(c.getColumnIndexOrThrow("email"));
                    c.close();
                    Intent i = new Intent(LoginCadastroActivity.this, ListagemCarrosActivity.class);
                    startActivity(i);
                    finish();

                } else {

                    MostraMensagem("Nome, Email ou Senha incorretos.");
                    c.close();
                }
            }
        });
    }

    private void CriarTabelaUsuarios(SQLiteDatabase db) {
        try {
            db.execSQL("CREATE TABLE IF NOT EXISTS usuarios (" +
                    "numreg INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nome VARCHAR, " +
                    "email VARCHAR, " +
                    "senha VARCHAR)");

            db.execSQL("CREATE TABLE IF NOT EXISTS favoritos (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "usuario_id INTEGER NOT NULL, " +
                    "carro_id INTEGER NOT NULL, " +
                    "FOREIGN KEY(usuario_id) REFERENCES usuarios(numreg), " +
                    "FOREIGN KEY(carro_id) REFERENCES carros(numreg))");

        } catch (Exception e) {
            MostraMensagem("Erro ao criar tabela 'usuarios': " + e.toString());
        }
    }
    private void AlterarTabelaUsuarios(SQLiteDatabase db) {
        try {
            db.execSQL("ALTER TABLE usuarios ADD COLUMN foto_perfil_uri VARCHAR;");
        } catch (Exception e) {

        }
    }

    public void MostraMensagem(String str) {
        AlertDialog.Builder dialogo = new AlertDialog.Builder(LoginCadastroActivity.this);
        dialogo.setTitle("Aviso");
        dialogo.setMessage(str);
        dialogo.setNeutralButton("OK", null);
        dialogo.show();
    }
}

