package com.mobi.demo.config.socketio;

import com.mobi.demo.util.JsonUtils;
import io.socket.engineio.server.EngineIoServer;
import io.socket.engineio.server.EngineIoServerOptions;
import io.socket.socketio.server.SocketIoNamespace;
import io.socket.socketio.server.SocketIoServer;
import io.socket.socketio.server.SocketIoSocket;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Configuration
public class BeanConfig {

    private final ConcurrentHashMap<String, SocketIoSocket> connectedSockets = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<String>> groups = new ConcurrentHashMap<>();


    @Bean
    EngineIoServer engineIoServer() {
        var opt = EngineIoServerOptions.newFromDefault();
        opt.setCorsHandlingDisabled(true);
        var eioServer = new EngineIoServer(opt);
        return eioServer;
    }

    @Bean
    SocketIoServer socketIoServer(EngineIoServer engineIoServer) {
        var socketIoServer = new SocketIoServer(engineIoServer);
        var nsp = socketIoServer.namespace("/mynamespace");
        nsp.on("connection", args -> {
            var socket = (SocketIoSocket) args[0];
            connectedSockets.put(socket.getId(), socket); // Add socket to the map
            System.out.println("Client " + socket.getId() + " (" + socket.getInitialHeaders().get("remote_addr") + ") has connected.");

            socket.on("message", args1 -> {

                JSONObject o = (JSONObject) args1[0];

                var messageVo = JsonUtils.toPojoObj(o, MessageVo.class);

                System.out.println("[Client " + socket.getId() + "] " + messageVo);
                socket.send("hello", JsonUtils.toJsonObj(new MessageVo("Server", "Heo khô đi những kỉ niệm xưa kia")));
            });

            socket.on("disconnect", args1 -> {
                connectedSockets.remove(socket.getId()); // Remove socket from the map
                System.out.println("Client " + socket.getId() + " has disconnected.");
            });

            socket.on("private_message", args1 -> {
                JSONObject o = (JSONObject) args1[0];
                String recipientId = o.getString("recipientId"); // ID của người nhận
                String message = o.getString("msg");
                // Kiểm tra nếu người nhận là chính mình
                if (recipientId.equals(socket.getId())) {
                    System.out.println("Cannot send private message to yourself.");
                    return; // Không xử lý tiếp
                }

                // Gửi tin nhắn đến client cụ thể
                var recipientSocket = connectedSockets.get(recipientId); // Retrieve socket from the map

                if (recipientSocket != null) {
                    recipientSocket.send("private_message", JsonUtils.toJsonObj(new MessageVo(socket.getId(), message)));
                }
            });

            socket.on("group_message", args1 -> {
                JSONObject o = (JSONObject) args1[0];
                String groupName = o.getString("group"); // Tên nhóm
                String message = o.getString("msg");

                // Lấy danh sách thành viên của nhóm
                var members = groups.get(groupName);
                if (members != null) {
                    for (String memberId : members) {
                        var memberSocket = connectedSockets.get(memberId);
                        if (memberSocket != null) {
                            memberSocket.send("group_message", JsonUtils.toJsonObj(new GroupMessageVo(groupName, socket.getId(), message)));
                        }
                    }
                } else {
                    System.out.println("Group " + groupName + " does not exist.");
                }
            });

            socket.on("join_group", args1 -> {
                JSONObject o = (JSONObject) args1[0];
                String groupName = o.getString("group"); // Tên nhóm
                JSONArray memberIds = o.getJSONArray("members"); // Danh sách các thành viên

                // Thêm nhóm mới hoặc cập nhật nhóm hiện có
                groups.computeIfAbsent(groupName, k -> new CopyOnWriteArrayList<>());
                var groupMembers = groups.get(groupName);

                for (int i = 0; i < memberIds.length(); i++) {
                    String memberId = memberIds.getString(i);
                    if (!groupMembers.contains(memberId)) {
                        groupMembers.add(memberId);
                    }
                }

                System.out.println("Group " + groupName + " has members: " + groupMembers);
            });
        });

        return socketIoServer;
    }

    record MessageVo(
            String author,
            String msg) {

    }

    record GroupMessageVo(
            String group,
            String author,
            String msg) {
    }

}
