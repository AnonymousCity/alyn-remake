package ro.alynsampmobile.launcher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ServerAdapter extends RecyclerView.Adapter<ServerAdapter.VH> {

    public interface Listener {
        void onClick(Server server);
        void onDelete(Server server);
    }

    private final List<Server> items = new ArrayList<>();
    private final Listener listener;

    public ServerAdapter(Listener listener) { this.listener = listener; }

    static class VH extends RecyclerView.ViewHolder {
        View status;
        TextView name, address, players;
        ImageButton delete;

        VH(View v) {
            super(v);
            status = v.findViewById(R.id.viewStatus);
            name = v.findViewById(R.id.tvName);
            address = v.findViewById(R.id.tvAddress);
            players = v.findViewById(R.id.tvPlayers);
            delete = v.findViewById(R.id.btnDelete);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_server, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Server s = items.get(position);
        h.name.setText(s.name);
        h.address.setText(s.ip + ":" + s.port);
        h.players.setText(s.players + "/" + s.maxPlayers + " players online");
        h.status.setBackgroundTintList(ContextCompat.getColorStateList(
                h.itemView.getContext(),
                s.online ? R.color.online_green : R.color.offline_red));
        h.itemView.setOnClickListener(v -> listener.onClick(s));
        h.delete.setOnClickListener(v -> listener.onDelete(s));
    }

    @Override
    public int getItemCount() { return items.size(); }

    public void setItems(List<Server> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }
}
