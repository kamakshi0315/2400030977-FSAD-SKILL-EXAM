package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import java.util.Date;

public class ClientDemo {
    
    public static void main(String[] args) {
        Configuration cfg = new Configuration();
        cfg.configure("hibernate.cfg.xml");
        cfg.addAnnotatedClass(Vehicle.class);
        
        SessionFactory factory = cfg.buildSessionFactory();
        
        // I. Insert a new record
        insertVehicle(factory);
        
        // II. Update fields based on ID
        updateVehicle(factory, 1, "Updated Vehicle Name", "Active");
        
        factory.close();
    }
    
    // Insert operation
    public static void insertVehicle(SessionFactory factory) {
        Session session = factory.openSession();
        Transaction tx = null;
        
        try {
            tx = session.beginTransaction();
            
            Vehicle vehicle = new Vehicle("Toyota Camry", "Sedan Car", new Date(), "Available");
            session.save(vehicle);
            
            tx.commit();
            System.out.println("Vehicle inserted successfully with ID: " + vehicle.getId());
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
    
    // Update operation
    public static void updateVehicle(SessionFactory factory, int id, String newName, String newStatus) {
        Session session = factory.openSession();
        Transaction tx = null;
        
        try {
            tx = session.beginTransaction();
            
            Vehicle vehicle = session.get(Vehicle.class, id);
            if (vehicle != null) {
                vehicle.setName(newName);
                vehicle.setStatus(newStatus);
                session.update(vehicle);
                
                tx.commit();
                System.out.println("Vehicle updated successfully: " + vehicle);
            } else {
                System.out.println("Vehicle with ID " + id + " not found");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
}
