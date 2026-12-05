/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Modelo;

/**
 *
 * @author omarc
 */
public class login {
    
    private int id;
    private String nombre;
    private String correo;
    private String pass;
    private String rol = ROL_VENDEDOR;

    /** Segundos que faltan para que se desbloquee (0 si no esta bloqueado). */
    private int espera;
    /** Intentos que le quedan antes de bloquearse (solo despues de un intento fallido). */
    private int intentosRestantes = -1;

    public static final String ROL_ADMIN = "Administrador";
    public static final String ROL_VENDEDOR = "Vendedor";

    public login() {
    }

    public login(int id, String nombre, String correo, String pass) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.pass = pass;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public int getEspera() {
        return espera;
    }

    public void setEspera(int espera) {
        this.espera = espera;
    }

    public int getIntentosRestantes() {
        return intentosRestantes;
    }

    public void setIntentosRestantes(int intentosRestantes) {
        this.intentosRestantes = intentosRestantes;
    }

    /** true si puede administrar usuarios y la configuracion. */
    public boolean esAdmin() {
        return ROL_ADMIN.equals(rol);
    }
    
            
   
    

    
    
    
    
    
    
}
