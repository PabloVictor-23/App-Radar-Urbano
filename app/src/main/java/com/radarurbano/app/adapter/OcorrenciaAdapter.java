package com.radarurbano.app.adapter;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.radarurbano.app.R;
import com.radarurbano.app.databinding.ItemOcorrenciaBinding;
import com.radarurbano.app.model.Ocorrencia;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter para a lista principal de ocorrências (RecyclerView).
 */
public class OcorrenciaAdapter extends RecyclerView.Adapter<OcorrenciaAdapter.OcorrenciaViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Ocorrencia ocorrencia);
        void onDeleteClick(Ocorrencia ocorrencia);
    }

    private List<Ocorrencia> itens = new ArrayList<>();
    private final OnItemClickListener listener;

    public OcorrenciaAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setItens(List<Ocorrencia> novosItens) {
        this.itens = novosItens != null ? novosItens : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OcorrenciaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOcorrenciaBinding binding = ItemOcorrenciaBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OcorrenciaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OcorrenciaViewHolder holder, int position) {
        holder.bind(itens.get(position));
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    class OcorrenciaViewHolder extends RecyclerView.ViewHolder {

        private final ItemOcorrenciaBinding binding;

        public OcorrenciaViewHolder(ItemOcorrenciaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Ocorrencia ocorrencia) {
            binding.tvTitulo.setText(ocorrencia.getTitulo());
            binding.tvCategoria.setText(ocorrencia.getCategoria());
            binding.tvDataHora.setText(ocorrencia.getDataHora());

            // Endereço obtido via OpenStreetMap
            String end = ocorrencia.getEndereco();
            if (end != null && !end.trim().isEmpty()) {
                binding.tvEndereco.setText(end);
            } else if (ocorrencia.hasLocation()) {
                binding.tvEndereco.setText(String.format("Lat: %.5f, Lon: %.5f", ocorrencia.getLatitude(), ocorrencia.getLongitude()));
            } else {
                binding.tvEndereco.setText("Localização não informada");
            }

            // Cores da Categoria
            aplicarCorCategoria(ocorrencia.getCategoria());

            // Indicador de Áudio
            if (ocorrencia.hasAudio()) {
                binding.layoutBadgeAudio.setVisibility(View.VISIBLE);
            } else {
                binding.layoutBadgeAudio.setVisibility(View.GONE);
            }

            // Carregamento Seguro da Miniatura Fotográfica
            carregarMiniatura(ocorrencia.getCaminhoFoto(), ocorrencia.getCategoria());

            // Ações de clique
            binding.cardItem.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(ocorrencia);
            });

            binding.btnExcluir.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(ocorrencia);
            });
        }

        private void aplicarCorCategoria(String categoria) {
            int corFundo = Color.parseColor("#0F4C81");
            if (categoria != null) {
                switch (categoria) {
                    case "Buraco na Via":
                        corFundo = Color.parseColor("#D32F2F");
                        break;
                    case "Iluminação Pública":
                        corFundo = Color.parseColor("#F57F17");
                        break;
                    case "Vazamento de Água":
                        corFundo = Color.parseColor("#1976D2");
                        break;
                    case "Lixo Irregular":
                        corFundo = Color.parseColor("#388E3C");
                        break;
                    default:
                        corFundo = Color.parseColor("#7B1FA2");
                        break;
                }
            }
            if (binding.tvCategoria.getBackground() instanceof android.graphics.drawable.GradientDrawable) {
                ((android.graphics.drawable.GradientDrawable) binding.tvCategoria.getBackground()).setColor(corFundo);
            } else {
                binding.tvCategoria.setBackgroundColor(corFundo);
            }
        }

        private void carregarMiniatura(String caminhoFoto, String categoria) {
            if (caminhoFoto != null && !caminhoFoto.trim().isEmpty()) {
                File file = new File(caminhoFoto);
                if (file.exists()) {
                    try {
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inSampleSize = 4; // Amostragem para evitar OutOfMemory
                        Bitmap bitmap = BitmapFactory.decodeFile(caminhoFoto, options);
                        if (bitmap != null) {
                            binding.ivThumbnail.setImageBitmap(bitmap);
                            binding.ivThumbnail.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                            return;
                        }
                    } catch (Exception ignored) {}
                }
            }

            // Ícone substituto caso não haja foto registrada
            int iconeSubstituto = R.drawable.ic_camera;
            if (categoria != null) {
                switch (categoria) {
                    case "Buraco na Via":
                        iconeSubstituto = R.drawable.ic_category_buraco;
                        break;
                    case "Iluminação Pública":
                        iconeSubstituto = R.drawable.ic_category_luz;
                        break;
                    case "Vazamento de Água":
                        iconeSubstituto = R.drawable.ic_category_vazamento;
                        break;
                    case "Lixo Irregular":
                        iconeSubstituto = R.drawable.ic_category_lixo;
                        break;
                    default:
                        iconeSubstituto = R.drawable.ic_category_outros;
                        break;
                }
            }
            binding.ivThumbnail.setImageDrawable(ContextCompat.getDrawable(itemView.getContext(), iconeSubstituto));
            binding.ivThumbnail.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
        }
    }
}
