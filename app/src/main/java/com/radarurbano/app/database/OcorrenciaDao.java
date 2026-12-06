package com.radarurbano.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.radarurbano.app.model.Ocorrencia;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para operações no SQLite da entidade Ocorrência.
 */
public class OcorrenciaDao {

    private final DatabaseHelper dbHelper;

    public OcorrenciaDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public long inserir(Ocorrencia ocorrencia) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_TITULO, ocorrencia.getTitulo());
        values.put(DatabaseHelper.COL_CATEGORIA, ocorrencia.getCategoria());
        values.put(DatabaseHelper.COL_DESCRICAO, ocorrencia.getDescricao());
        values.put(DatabaseHelper.COL_DATA_HORA, ocorrencia.getDataHora());
        values.put(DatabaseHelper.COL_LATITUDE, ocorrencia.getLatitude());
        values.put(DatabaseHelper.COL_LONGITUDE, ocorrencia.getLongitude());
        values.put(DatabaseHelper.COL_ENDERECO, ocorrencia.getEndereco());
        values.put(DatabaseHelper.COL_CAMINHO_FOTO, ocorrencia.getCaminhoFoto());
        values.put(DatabaseHelper.COL_CAMINHO_AUDIO, ocorrencia.getCaminhoAudio());
        values.put(DatabaseHelper.COL_DURACAO_AUDIO, ocorrencia.getDuracaoAudioSegundos());
        values.put(DatabaseHelper.COL_GIRO_X, ocorrencia.getGiroscopioX());
        values.put(DatabaseHelper.COL_GIRO_Y, ocorrencia.getGiroscopioY());
        values.put(DatabaseHelper.COL_GIRO_Z, ocorrencia.getGiroscopioZ());
        values.put(DatabaseHelper.COL_ESTABILIDADE, ocorrencia.getEstabilidadeSensor());

        long id = db.insert(DatabaseHelper.TABLE_OCORRENCIAS, null, values);
        ocorrencia.setId(id);
        return id;
    }

    public List<Ocorrencia> listarTodas() {
        List<Ocorrencia> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_OCORRENCIAS + " ORDER BY " + DatabaseHelper.COL_ID + " DESC";
        Cursor cursor = db.rawQuery(sql, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Ocorrencia o = cursorParaOcorrencia(cursor);
                    lista.add(o);
                } while (cursor.moveToNext());
            }
            cursor.close();
        }

        return lista;
    }

    public Ocorrencia buscarPorId(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_OCORRENCIAS + " WHERE " + DatabaseHelper.COL_ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)});

        Ocorrencia ocorrencia = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                ocorrencia = cursorParaOcorrencia(cursor);
            }
            cursor.close();
        }
        return ocorrencia;
    }

    public boolean excluir(long id) {
        // Antes de excluir do banco, apagamos os arquivos locais de foto e áudio
        Ocorrencia o = buscarPorId(id);
        if (o != null) {
            removerArquivo(o.getCaminhoFoto());
            removerArquivo(o.getCaminhoAudio());
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(DatabaseHelper.TABLE_OCORRENCIAS, DatabaseHelper.COL_ID + " = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public int contarTotal() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_OCORRENCIAS, null);
        int total = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                total = cursor.getInt(0);
            }
            cursor.close();
        }
        return total;
    }

    private void removerArquivo(String caminho) {
        if (caminho != null && !caminho.trim().isEmpty()) {
            try {
                File file = new File(caminho);
                if (file.exists()) {
                    file.delete();
                }
            } catch (Exception ignored) {
            }
        }
    }

    private Ocorrencia cursorParaOcorrencia(Cursor cursor) {
        Ocorrencia o = new Ocorrencia();
        o.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)));
        o.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TITULO)));
        o.setCategoria(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORIA)));
        o.setDescricao(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DESCRICAO)));
        o.setDataHora(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATA_HORA)));
        o.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LATITUDE)));
        o.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LONGITUDE)));
        o.setEndereco(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ENDERECO)));
        o.setCaminhoFoto(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CAMINHO_FOTO)));
        o.setCaminhoAudio(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CAMINHO_AUDIO)));
        o.setDuracaoAudioSegundos(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DURACAO_AUDIO)));
        o.setGiroscopioX(cursor.getFloat(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_GIRO_X)));
        o.setGiroscopioY(cursor.getFloat(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_GIRO_Y)));
        o.setGiroscopioZ(cursor.getFloat(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_GIRO_Z)));
        o.setEstabilidadeSensor(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ESTABILIDADE)));
        return o;
    }
}
