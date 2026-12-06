package com.radarurbano.app.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Gerenciador de conexão com o banco de dados local SQLite.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "radar_urbano.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_OCORRENCIAS = "ocorrencias";
    public static final String COL_ID = "_id";
    public static final String COL_TITULO = "titulo";
    public static final String COL_CATEGORIA = "categoria";
    public static final String COL_DESCRICAO = "descricao";
    public static final String COL_DATA_HORA = "data_hora";
    public static final String COL_LATITUDE = "latitude";
    public static final String COL_LONGITUDE = "longitude";
    public static final String COL_ENDERECO = "endereco";
    public static final String COL_CAMINHO_FOTO = "caminho_foto";
    public static final String COL_CAMINHO_AUDIO = "caminho_audio";
    public static final String COL_DURACAO_AUDIO = "duracao_audio";
    public static final String COL_GIRO_X = "giro_x";
    public static final String COL_GIRO_Y = "giro_y";
    public static final String COL_GIRO_Z = "giro_z";
    public static final String COL_ESTABILIDADE = "estabilidade";

    private static final String SQL_CREATE_TABLE = "CREATE TABLE " + TABLE_OCORRENCIAS + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_TITULO + " TEXT NOT NULL, "
            + COL_CATEGORIA + " TEXT NOT NULL, "
            + COL_DESCRICAO + " TEXT, "
            + COL_DATA_HORA + " TEXT NOT NULL, "
            + COL_LATITUDE + " REAL, "
            + COL_LONGITUDE + " REAL, "
            + COL_ENDERECO + " TEXT, "
            + COL_CAMINHO_FOTO + " TEXT, "
            + COL_CAMINHO_AUDIO + " TEXT, "
            + COL_DURACAO_AUDIO + " INTEGER, "
            + COL_GIRO_X + " REAL, "
            + COL_GIRO_Y + " REAL, "
            + COL_GIRO_Z + " REAL, "
            + COL_ESTABILIDADE + " TEXT"
            + ");";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OCORRENCIAS);
        onCreate(db);
    }
}
