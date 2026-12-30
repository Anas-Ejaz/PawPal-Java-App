package com.mycompany.pawpal.ui.frames;

import com.mycompany.pawpal.data.Database;
import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.ChatMessage;
import com.mycompany.pawpal.data.SampleData.User;
import com.mycompany.pawpal.ui.Theme;
import com.mycompany.pawpal.util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Complete MySQL-backed Chat System (JInternalFrame).
 * Automatically polls MySQL every 3 seconds when connected so two users
 * (Owner and Doctor) can chat seamlessly.
 */
public class ChatFrame extends BaseInternalFrame {

    private final DefaultListModel<String> contactListModel = new DefaultListModel<>();
    private final JList<String> contactList = new JList<>(contactListModel);
    private final JPanel messagesPanel = new JPanel();
    private final JScrollPane messagesScroll;
    private final JLabel headerLabel = new JLabel("Select a contact to start chatting");
    private final JTextField inputField = new JTextField();
    private final Timer pollTimer;

    private List<User> contacts;
    private User selectedContact;

    public ChatFrame() {
        super("Chat / Messages", 860, 520);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(Theme.BG_PANEL);
        root.setBorder(new EmptyBorder(12, 14, 12, 14));
        setContentPane(root);

        // Left: contacts list
        JPanel left = Theme.cardPanel();
        left.setLayout(new BorderLayout(6, 6));
        left.setPreferredSize(new Dimension(240, 0));
        JLabel cTitle = new JLabel("Contacts");
        cTitle.setFont(Theme.FONT_HEADER);
        left.add(cTitle, BorderLayout.NORTH);

        contactList.setFont(Theme.FONT_BODY);
        contactList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contactList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onSelectContact();
        });
        left.add(new JScrollPane(contactList), BorderLayout.CENTER);
        root.add(left, BorderLayout.WEST);

        // Right: conversation panel
        JPanel right = Theme.cardPanel();
        right.setLayout(new BorderLayout(8, 8));

        JPanel chatHeader = new JPanel(new BorderLayout());
        chatHeader.setOpaque(false);
        headerLabel.setFont(Theme.FONT_HEADER);
        JLabel syncLbl = new JLabel(Database.isConnected() ? "Live MySQL Chat" : "Local Mode");
        syncLbl.setFont(Theme.FONT_SMALL);
        syncLbl.setForeground(Database.isConnected() ? Theme.SUCCESS : Theme.WARNING);
        chatHeader.add(headerLabel, BorderLayout.WEST);
        chatHeader.add(syncLbl, BorderLayout.EAST);
        right.add(chatHeader, BorderLayout.NORTH);

        messagesPanel.setLayout(new BoxLayout(messagesPanel, BoxLayout.Y_AXIS));
        messagesPanel.setBackground(new Color(244, 247, 250));
        messagesPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        messagesScroll = new JScrollPane(messagesPanel);
        messagesScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        right.add(messagesScroll, BorderLayout.CENTER);

        // Input box
        JPanel sendBar = new JPanel(new BorderLayout(8, 0));
        sendBar.setOpaque(false);
        inputField.setFont(Theme.FONT_BODY);
        inputField.addActionListener(e -> sendMessage());
        JButton sendBtn = Theme.primaryButton("Send");
        sendBtn.addActionListener(e -> sendMessage());
        sendBar.add(inputField, BorderLayout.CENTER);
        sendBar.add(sendBtn, BorderLayout.EAST);
        right.add(sendBar, BorderLayout.SOUTH);

        root.add(right, BorderLayout.CENTER);

        loadContacts();

        // Auto-refresh chat every 3 seconds when connected to MySQL
        pollTimer = new Timer(3000, e -> {
            if (selectedContact != null && isVisible()) {
                loadMessages(false);
            }
        });
        pollTimer.start();

        addInternalFrameListener(new javax.swing.event.InternalFrameAdapter() {
            @Override public void internalFrameClosed(javax.swing.event.InternalFrameEvent e) {
                pollTimer.stop();
            }
        });
    }

    @Override
    public void refreshData() {
        loadContacts();
        if (selectedContact != null) loadMessages(true);
    }

    private void loadContacts() {
        int prevIndex = contactList.getSelectedIndex();
        contacts = SampleData.getChatContacts(Session.role());
        contactListModel.clear();
        for (User u : contacts) {
            int unread = SampleData.getUnreadCount(Session.email(), u.email);
            String label = unread > 0 ? u.name + "  (" + unread + " new)" : u.name;
            contactListModel.addElement(label + "  •  " + u.role);
        }
        if (!contacts.isEmpty()) {
            int idx = (prevIndex >= 0 && prevIndex < contacts.size()) ? prevIndex : 0;
            contactList.setSelectedIndex(idx);
        }
    }

    private void onSelectContact() {
        int idx = contactList.getSelectedIndex();
        if (idx < 0 || idx >= contacts.size()) return;
        selectedContact = contacts.get(idx);
        headerLabel.setText(selectedContact.name + " (" + selectedContact.subtitle + ")");
        SampleData.markConversationRead(Session.email(), selectedContact.email);
        loadMessages(true);
    }

    private void loadMessages(boolean scrollToBottom) {
        if (selectedContact == null) return;
        List<ChatMessage> msgs = SampleData.getConversation(Session.email(), selectedContact.email);
        messagesPanel.removeAll();

        if (msgs.isEmpty()) {
            JLabel empty = Theme.mutedLabel("No messages yet. Say hello to " + selectedContact.name + "!");
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            messagesPanel.add(empty);
        } else {
            for (ChatMessage m : msgs) {
                boolean mine = m.senderEmail.equals(Session.email());
                messagesPanel.add(createBubble(m, mine));
                messagesPanel.add(Box.createVerticalStrut(8));
            }
        }
        messagesPanel.revalidate();
        messagesPanel.repaint();

        if (scrollToBottom) {
            SwingUtilities.invokeLater(() -> {
                JScrollBar v = messagesScroll.getVerticalScrollBar();
                v.setValue(v.getMaximum());
            });
        }
    }

    private JPanel createBubble(ChatMessage m, boolean mine) {
        JPanel row = new JPanel(new FlowLayout(mine ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel bubble = new JPanel(new BorderLayout(2, 2));
        bubble.setBackground(mine ? Theme.PRIMARY : Color.WHITE);
        bubble.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(mine ? Theme.PRIMARY_DARK : Theme.BORDER),
                new EmptyBorder(7, 12, 7, 12)
        ));

        JLabel text = new JLabel("<html><body style='width:310px'>" + escapeHtml(m.body) + "</body></html>");
        text.setFont(Theme.FONT_BODY);
        text.setForeground(mine ? Color.WHITE : Theme.TEXT_DARK);

        JLabel meta = new JLabel((mine ? "You" : m.senderName) + " • " + m.timeLabel);
        meta.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        meta.setForeground(mine ? new Color(210, 235, 245) : Theme.TEXT_MUTED);

        bubble.add(text, BorderLayout.CENTER);
        bubble.add(meta, BorderLayout.SOUTH);
        row.add(bubble);
        return row;
    }

    private void sendMessage() {
        if (selectedContact == null) {
            Theme.showError(this, "Please select a contact first.");
            return;
        }
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;

        SampleData.sendChatMessage(Session.email(), Session.name(),
                selectedContact.email, selectedContact.name, text);
        inputField.setText("");
        loadMessages(true);
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
