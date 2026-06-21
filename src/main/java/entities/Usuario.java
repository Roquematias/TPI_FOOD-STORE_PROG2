package entities;

import enums.Rol;

public class Usuario extends Base {
    private String nombre;
    private String apellido;
    private String mail;
    private String celular;
    private String contrasenia;
    private Rol rol;

    public Usuario() { super(); }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getCelular() { return celular; }
    public void setCelular(String celular) { this.celular = celular; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMail() { return mail; }
    public void setMail(String mail) { this.mail = mail; }
    public String getContasenia() { return contrasenia; }
    public void setContasenia(String contasenia) { this.contrasenia = contasenia; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    @Override
    public String toString() {
        return "ID: " + getId() + " | Nombre Completo: " + nombre + " " + (apellido != null ? apellido : "") + " | Mail: " + mail + " | Cel: " + (celular != null ? celular : "N/A") + " | Rol: " + rol;
    }
}
