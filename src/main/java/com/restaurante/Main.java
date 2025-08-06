package com.restaurante;

import com.restaurante.presentacion.MenuPrincipal;
import com.restaurante.util.HibernateUtil;

public class Main {
    public static void main(String[] args) {
        MenuPrincipal menu = null;
        try {

            HibernateUtil.getSessionFactory();

            menu = new MenuPrincipal();
            menu.mostrarMenu();
        } catch (Exception e) {
            System.err.println("Error en la aplicación: " + e.getMessage());
            e.printStackTrace();
        } finally {

            if (menu != null) {
                menu.cerrar();
            }
            HibernateUtil.shutdown();
        }
    }
}