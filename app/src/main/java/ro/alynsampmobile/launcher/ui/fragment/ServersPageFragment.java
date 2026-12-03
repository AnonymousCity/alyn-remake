package ro.alynsampmobile.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ServersPageFragment extends Fragment {

    private final List<Server> servers = new ArrayList<>();
    private ServerAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_servers, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        adapter = new ServerAdapter(new ServerAdapter.Listener() {
            @Override public void onClick(Server server) {
                // TODO: connect ke server / buka detail
            }
            @Override public void onDelete(Server server) {
                servers.remove(server);
                adapter.setItems(servers);
                saveServers();
            }
        });
        ((RecyclerView) v.findViewById(R.id.rvServers)).setAdapter(adapter);
        v.findViewById(R.id.btnAddServer).setOnClickListener(x -> showAddDialog());
        loadServers();
    }

    private void showAddDialog() {
        Context ctx = requireContext();
        final EditText etIp = new EditText(ctx);
        etIp.setHint("IP (31.58.143.109)");
        final EditText etPort = new EditText(ctx);
        etPort.setHint("Port (7777)");
        etPort.setText("7777");

        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 24, 48, 0);
        box.addView(etIp);
        box.addView(etPort);

        new AlertDialog.Builder(ctx)
                .setTitle("Add Server")
                .setView(box)
                .setPositiveButton("Add", (d, w) -> {
                    String ip = etIp.getText().toString().trim();
                    int port;
                    try { port = Integer.parseInt(etPort.getText().toString().trim()); }
                    catch (NumberFormatException e) { port = 7777; }
                    if (!ip.isEmpty()) {
                        Server sv = new Server(ip, ip, port);
                        servers.add(sv);
                        adapter.setItems(servers);
                        saveServers();
                        queryServer(sv);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // TODO: ganti dengan query UDP SA-MP milikmu (hostname, players, maxplayers)
    private void queryServer(final Server sv) {
        new Thread(() -> {
            // contoh: sv.name = ...; sv.players = ...; sv.maxPlayers = ...; sv.online = true;
            // if (getActivity() != null) getActivity().runOnUiThread(() -> adapter.notifyDataSetChanged());
        }).start();
    }

    private SharedPreferences prefs() {
        return requireContext().getSharedPreferences("launcher", Context.MODE_PRIVATE);
    }

    private void saveServers() {
        Set<String> set = new HashSet<>();
        for (Server s : servers) set.add(s.ip + ":" + s.port);
        prefs().edit().putStringSet("servers", set).apply();
    }

    private void loadServers() {
        Set<String> set = prefs().getStringSet("servers", new HashSet<>());
        for (String entry : set) {
            String[] p = entry.split(":");
            servers.add(new Server(p[0], p[0], Integer.parseInt(p[1])));
        }
        adapter.setItems(servers);
        for (Server s : servers) queryServer(s);
    }
}
