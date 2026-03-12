package com.tap.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class loginpage
 */
@WebServlet("/loginpage")
public class loginpage extends HttpServlet {
	Connection con = null;
	PreparedStatement stmt = null;
	
	
	String url = null;
	String un = null;
	String psw = null;
	
	@Override
		public void init() throws ServletException {
			try {
				ServletContext context = getServletContext();
				url = context.getInitParameter("tapurl");
				un = context.getInitParameter("un");
				psw = context.getInitParameter("psw");
				Class.forName("com.mysql.cj.jdbc.Driver");
				con = DriverManager.getConnection(url , un , psw);
				
			} catch (ClassNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		 
		String id = req.getParameter("tapid");
		String query =  "select * from tap_students where tap_id = ? ";
		PrintWriter writer	= resp.getWriter();
		
		try {
			stmt = con.prepareStatement(query);
			stmt.setString(1, id);
			ResultSet res = stmt.executeQuery();
			
			if(res.next())
			{
				req.getRequestDispatcher("conversation").forward(req, resp);	
			}else {
				req.getRequestDispatcher("loginpage.html").forward(req, resp);
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	
	}


}
