package com.tap.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/conversation")
public class conversation extends HttpServlet {

	String url = "jdbc:mysql://localhost:3306/pg_find";
    String un = "root";
    String psw = "root";

    Connection con;

    @Override
    public void init() throws ServletException {
        try {
			Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, un, psw);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ================= FIRST PAGE LOAD ================= */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String tapid = req.getParameter("tapid");
        displayConversation(tapid, resp);
    }

    /* ================= FORM SUBMIT ================= */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String tapid = req.getParameter("tapid");
        String message = req.getParameter("message");

        /* INSERT ONLY IF MESSAGE EXISTS */
        if (message != null && !message.trim().isEmpty()) {
            try {
                String insertSql =
                    "INSERT INTO conversation (tap_id, message) VALUES (?, ?)";
                PreparedStatement pstmt = con.prepareStatement(insertSql);
                pstmt.setString(1, tapid);
                pstmt.setString(2, message);
                pstmt.executeUpdate();
                pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        /* REDIRECT TO GET (PRG PATTERN) */
        resp.sendRedirect("conversation?tapid=" + tapid);
    }

    /* ================= DISPLAY METHOD ================= */
    private void displayConversation(String tapid, HttpServletResponse resp)
            throws IOException {

        resp.setContentType("text/html");
        PrintWriter writer = resp.getWriter();

        try {
            String selectSql =
                "SELECT tap_id, message FROM conversation ORDER BY created_at";
            Statement stmt = con.createStatement();
            ResultSet res = stmt.executeQuery(selectSql);

            writer.println("<!DOCTYPE html>");
            writer.println("<html>");
            writer.println("<head>");
            writer.println("<title>Conversation</title>");
            writer.println("<link rel='stylesheet' href='conversation.css'>");
            writer.println("</head>");
            writer.println("<body>");

            writer.println("<div class='content'>");

            while (res.next()) {
                writer.println(
                		
                    "<p><b>" + res.getString("tap_id") +
                    ":</b> " + res.getString("message") + "</p>"
                );
            }
           

            writer.println("</div>");

            writer.println(
                "<form class='bottom-form' method='post' autocomplete='off' action='conversation'>" +
                "<input type='hidden' name='tapid' value='" + tapid + "' />" +
                "<input type='text' name='message' placeholder='Type your message...' required />" +
                "<button type='submit'>Send</button>" +
                "</form>"
            );

            writer.println("</body></html>");

            res.close();
            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
            writer.println("Database Error");
        }
    }
}
