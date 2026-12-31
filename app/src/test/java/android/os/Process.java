package android.os;

/** Doble mínimo para pruebas JVM: el de android.jar no está implementado. */
public class Process {
    public static UserHandle myUserHandle() {
        return new UserHandle(0);
    }
}
