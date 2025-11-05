package com.example.projetodmvendas;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DBHelper extends SQLiteOpenHelper {

    private static final String NOME_BANCO = "banco_dados";
    private static final int VERSAO = 2;

    public DBHelper(Context context) {
        super(context, NOME_BANCO, null, VERSAO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS usuarios (" +
                "numreg INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nome VARCHAR, " +
                "email VARCHAR, " +
                "senha VARCHAR)");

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

        db.execSQL("CREATE TABLE IF NOT EXISTS favoritos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "usuario_id INTEGER NOT NULL, " +
                "carro_id INTEGER NOT NULL, " +
                "FOREIGN KEY(usuario_id) REFERENCES usuarios(numreg), " +
                "FOREIGN KEY(carro_id) REFERENCES carros(numreg))");

        Log.d("DBHelper", "Tabelas criadas");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS favoritos");
        db.execSQL("DROP TABLE IF EXISTS carros");
        db.execSQL("DROP TABLE IF EXISTS usuarios");

        onCreate(db);
        Log.d("DBHelper", "onUpgrade: Banco recriado");
    }
}