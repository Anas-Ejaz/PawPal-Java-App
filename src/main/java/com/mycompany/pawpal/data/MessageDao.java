package com.mycompany.pawpal.data;

import com.mycompany.pawpal.data.SampleData.ChatMessage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * All SQL queries for the `messages` table (MySQL-backed chat between owners and doctors).
 */
public final class MessageDao {
    private MessageDao() {}

    public static int countMessages() throws SQLException {
        try (Connection c = Database.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM messages")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public static int sendMessage(ChatMessage m) throws SQLException {
        String sql = "INSERT INTO messages (sender_email, receiver_email, sender_name, receiver_name, body, is_read) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.senderEmail);
            ps.setString(2, m.receiverEmail);
            ps.setString(3, m.senderName);
            ps.setString(4, m.receiverName);
            ps.setString(5, m.body);
            ps.setBoolean(6, m.read);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    m.id = keys.getInt(1);
                    return m.id;
                }
            }
        }
        return -1;
    }

    public static List<ChatMessage> getConversation(String emailA, String emailB) throws SQLException {
        List<ChatMessage> list = new ArrayList<>();
        String sql = "SELECT message_id, sender_email, receiver_email, sender_name, receiver_name, body, is_read, "
                + "DATE_FORMAT(sent_at, '%b %d %h:%i %p') AS sent_label "
                + "FROM messages "
                + "WHERE (sender_email=? AND receiver_email=?) OR (sender_email=? AND receiver_email=?) "
                + "ORDER BY message_id ASC";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, emailA);
            ps.setString(2, emailB);
            ps.setString(3, emailB);
            ps.setString(4, emailA);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChatMessage m = new ChatMessage(
                            rs.getString("sender_email"),
                            rs.getString("receiver_email"),
                            rs.getString("sender_name"),
                            rs.getString("receiver_name"),
                            rs.getString("body"),
                            rs.getString("sent_label"),
                            rs.getBoolean("is_read")
                    );
                    m.id = rs.getInt("message_id");
                    list.add(m);
                }
            }
        }
        return list;
    }

    public static void markConversationRead(String myEmail, String otherEmail) throws SQLException {
        String sql = "UPDATE messages SET is_read=1 WHERE receiver_email=? AND sender_email=? AND is_read=0";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, myEmail);
            ps.setString(2, otherEmail);
            ps.executeUpdate();
        }
    }

    public static int getUnreadCount(String myEmail, String fromEmail) throws SQLException {
        String sql = "SELECT COUNT(*) FROM messages WHERE receiver_email=? AND sender_email=? AND is_read=0";
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, myEmail);
            ps.setString(2, fromEmail);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
