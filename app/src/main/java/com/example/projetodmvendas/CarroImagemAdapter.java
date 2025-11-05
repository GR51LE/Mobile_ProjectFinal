package com.example.projetodmvendas;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

public class CarroImagemAdapter extends RecyclerView.Adapter<CarroImagemAdapter.ViewHolder> {

    private final Context context;
    private final List<String> imagens;

    public CarroImagemAdapter(Context context, List<String> imagens) {
        this.context = context;
        this.imagens = imagens;
    }

    @NonNull
    @Override
    public CarroImagemAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_imagem_carro, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CarroImagemAdapter.ViewHolder holder, int position) {
        String caminho = imagens.get(position);
        try {
            if (caminho == null || caminho.isEmpty()) {
                holder.imageView.setImageResource(R.drawable.ic_placeholder_carro);
            } else {
                File f = new File(caminho);
                if (f.exists()) {
                    holder.imageView.setImageURI(Uri.fromFile(f));
                } else {
                    holder.imageView.setImageURI(Uri.parse(caminho));
                }
            }
        } catch (Exception e) {
            holder.imageView.setImageResource(R.drawable.ic_placeholder_carro);
        }
    }

    @Override
    public int getItemCount() {
        return imagens == null ? 0 : imagens.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageViewCarro);
        }
    }
}