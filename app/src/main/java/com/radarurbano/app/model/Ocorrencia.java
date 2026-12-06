package com.radarurbano.app.model;

import java.io.Serializable;

/**
 * Modelo de dados representando uma ocorrência de problema urbano.
 */
public class Ocorrencia implements Serializable {
    private long id;
    private String titulo;
    private String categoria;
    private String descricao;
    private String dataHora;
    private double latitude;
    private double longitude;
    private String endereco;
    private String caminhoFoto;
    private String caminhoAudio;
    private int duracaoAudioSegundos;
    private float giroscopioX;
    private float giroscopioY;
    private float giroscopioZ;
    private String estabilidadeSensor;

    public Ocorrencia() {
    }

    public Ocorrencia(long id, String titulo, String categoria, String descricao,
                      String dataHora, double latitude, double longitude, String endereco,
                      String caminhoFoto, String caminhoAudio, int duracaoAudioSegundos,
                      float giroscopioX, float giroscopioY, float giroscopioZ,
                      String estabilidadeSensor) {
        this.id = id;
        this.titulo = titulo;
        this.categoria = categoria;
        this.descricao = descricao;
        this.dataHora = dataHora;
        this.latitude = latitude;
        this.longitude = longitude;
        this.endereco = endereco;
        this.caminhoFoto = caminhoFoto;
        this.caminhoAudio = caminhoAudio;
        this.duracaoAudioSegundos = duracaoAudioSegundos;
        this.giroscopioX = giroscopioX;
        this.giroscopioY = giroscopioY;
        this.giroscopioZ = giroscopioZ;
        this.estabilidadeSensor = estabilidadeSensor;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getDataHora() {
        return dataHora;
    }

    public void setDataHora(String dataHora) {
        this.dataHora = dataHora;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getCaminhoFoto() {
        return caminhoFoto;
    }

    public void setCaminhoFoto(String caminhoFoto) {
        this.caminhoFoto = caminhoFoto;
    }

    public String getCaminhoAudio() {
        return caminhoAudio;
    }

    public void setCaminhoAudio(String caminhoAudio) {
        this.caminhoAudio = caminhoAudio;
    }

    public int getDuracaoAudioSegundos() {
        return duracaoAudioSegundos;
    }

    public void setDuracaoAudioSegundos(int duracaoAudioSegundos) {
        this.duracaoAudioSegundos = duracaoAudioSegundos;
    }

    public float getGiroscopioX() {
        return giroscopioX;
    }

    public void setGiroscopioX(float giroscopioX) {
        this.giroscopioX = giroscopioX;
    }

    public float getGiroscopioY() {
        return giroscopioY;
    }

    public void setGiroscopioY(float giroscopioY) {
        this.giroscopioY = giroscopioY;
    }

    public float getGiroscopioZ() {
        return giroscopioZ;
    }

    public void setGiroscopioZ(float giroscopioZ) {
        this.giroscopioZ = giroscopioZ;
    }

    public String getEstabilidadeSensor() {
        return estabilidadeSensor;
    }

    public void setEstabilidadeSensor(String estabilidadeSensor) {
        this.estabilidadeSensor = estabilidadeSensor;
    }

    public boolean hasFoto() {
        return caminhoFoto != null && !caminhoFoto.trim().isEmpty();
    }

    public boolean hasAudio() {
        return caminhoAudio != null && !caminhoAudio.trim().isEmpty();
    }

    public boolean hasLocation() {
        return latitude != 0.0 || longitude != 0.0;
    }
}
