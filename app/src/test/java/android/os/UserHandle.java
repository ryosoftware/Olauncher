package android.os;

/** Doble mínimo para pruebas JVM: el de android.jar no está implementado. */
public final class UserHandle {
    private final int id;

    public UserHandle(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "UserHandle{" + id + "}";
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof UserHandle && ((UserHandle) o).id == id;
    }

    @Override
    public int hashCode() {
        return id;
    }
}
