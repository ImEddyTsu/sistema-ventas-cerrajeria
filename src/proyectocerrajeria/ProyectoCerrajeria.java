/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package proyectocerrajeria;

/**
 *
 * @author omarc
 */
public class ProyectoCerrajeria {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        Vista.Tema.instalar();
        java.awt.EventQueue.invokeLater(() -> new Vista.InicioDeSesion().setVisible(true));
    }
    
}
