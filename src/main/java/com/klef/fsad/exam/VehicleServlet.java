package com.klef.fsad.exam;

import com.google.gson.Gson;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/VehicleServlet")
public class VehicleServlet extends HttpServlet {
    private SessionFactory factory;
    private Gson gson = new Gson();

    @Override
    public void init() throws ServletException {
        Configuration cfg = new Configuration();
        cfg.configure("hibernate.cfg.xml");
        cfg.addAnnotatedClass(Vehicle.class);
        factory = cfg.buildSessionFactory();
    }

    // GET - Retrieve all vehicles
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        Session session = factory.openSession();
        try {
            Query<Vehicle> query = session.createQuery("FROM Vehicle", Vehicle.class);
            List<Vehicle> vehicles = query.list();
            response.getWriter().write(gson.toJson(vehicles));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(Map.of("message", e.getMessage())));
        } finally {
            session.close();
        }
    }

    // POST - Insert new vehicle
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        BufferedReader reader = request.getReader();
        Map<String, String> vehicleData = gson.fromJson(reader, Map.class);
        
        Session session = factory.openSession();
        Transaction tx = null;
        
        try {
            tx = session.beginTransaction();
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date date = sdf.parse(vehicleData.get("date"));
            
            Vehicle vehicle = new Vehicle(
                vehicleData.get("name"),
                vehicleData.get("description"),
                date,
                vehicleData.get("status")
            );
            
            session.save(vehicle);
            tx.commit();
            
            Map<String, Object> result = new HashMap<>();
            result.put("message", "Vehicle inserted successfully");
            result.put("id", vehicle.getId());
            
            response.getWriter().write(gson.toJson(result));
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(Map.of("message", e.getMessage())));
        } finally {
            session.close();
        }
    }

    // PUT - Update vehicle
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        BufferedReader reader = request.getReader();
        Map<String, Object> vehicleData = gson.fromJson(reader, Map.class);
        
        Session session = factory.openSession();
        Transaction tx = null;
        
        try {
            tx = session.beginTransaction();
            
            int id = ((Double) vehicleData.get("id")).intValue();
            Vehicle vehicle = session.get(Vehicle.class, id);
            
            if (vehicle != null) {
                vehicle.setName((String) vehicleData.get("name"));
                vehicle.setStatus((String) vehicleData.get("status"));
                session.update(vehicle);
                tx.commit();
                
                response.getWriter().write(gson.toJson(Map.of("message", "Vehicle updated successfully")));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write(gson.toJson(Map.of("message", "Vehicle not found")));
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(Map.of("message", e.getMessage())));
        } finally {
            session.close();
        }
    }

    @Override
    public void destroy() {
        if (factory != null) {
            factory.close();
        }
    }
}
