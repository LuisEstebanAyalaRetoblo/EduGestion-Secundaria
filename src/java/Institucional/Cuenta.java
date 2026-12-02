package Institucional;

/** Identidad autenticada sin hash ni contraseña; puede almacenarse en sesión. */
public final class Cuenta implements java.io.Serializable {
    private static final long serialVersionUID=1L;
    private final int id, version;
    private final String usuario, rol;
    private final boolean cambio;
    public Cuenta(int id,String usuario,String rol,boolean cambio,int version) { this.id=id;this.usuario=usuario;this.rol=rol;this.cambio=cambio;this.version=version; }
    public int getId(){return id;}
    public int getVersion(){return version;}
    public String getUsuario(){return usuario;}
    public String getRol(){return rol;}
    public boolean isCambio(){return cambio;}
}
