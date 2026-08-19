public abstract class Sensor {

    private final String id;
    private String ubicacion;
    private volatile boolean activo;

    private volatile double ultimaLectura;
    private volatile boolean tieneLectura;

    public Sensor(String id, String ubicacion, boolean activo) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                "El id del sensor no puede estar vacío."
            );
        }

        if (ubicacion == null || ubicacion.isBlank()) {
            throw new IllegalArgumentException(
                "La ubicación no puede estar vacía."
            );
        }

        this.id = id;
        this.ubicacion = ubicacion;
        this.activo = activo;
        this.tieneLectura = false;
    }

    public String getId() {
        return id;
    }

    public synchronized String getUbicacion() {
        return ubicacion;
    }

    public synchronized void cambiarUbicacion(String nuevaUbicacion) {

        if (nuevaUbicacion == null || nuevaUbicacion.isBlank()) {
            throw new IllegalArgumentException(
                "La nueva ubicación no puede estar vacía."
            );
        }

        this.ubicacion = nuevaUbicacion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void activar() {
        activo = true;
    }

    public void desactivar() {
        activo = false;
    }

    public String evaluarEstado() {
        return activo ? "ACTIVO" : "INACTIVO";
    }

    protected final void guardarLectura(double lectura) {
        this.ultimaLectura = lectura;
        this.tieneLectura = true;
    }

    public final double getUltimaLectura() {

        if (!tieneLectura) {
            throw new IllegalStateException(
                "El sensor todavía no tiene una lectura."
            );
        }

        return ultimaLectura;
    }

    public final boolean tieneLectura() {
        return tieneLectura;
    }

    /*
     * Cada tipo concreto define su propia regla
     * para determinar cuándo está en estado crítico.
     */
    public abstract boolean estaEnEstadoCritico();

    /*
     * Cada sensor implementa su mecanismo específico
     * para generar una lectura.
     */
    public abstract double tomarLectura();
}

public class SensorHumedadSuelo extends Sensor {

    private double humedadPct;

    public SensorHumedadSuelo(
            String id,
            String ubicacion,
            boolean activo) {

        super(id, ubicacion, activo);
        this.humedadPct = 0.0;
    }

    @Override
    public double tomarLectura() {

        humedadPct = Math.random() * 100.0;

        guardarLectura(humedadPct);

        return humedadPct;
    }

    public double getHumedadPct() {
        return humedadPct;
    }

    @Override
    public boolean estaEnEstadoCritico() {

        if (!tieneLectura()) {
            return false;
        }

        return getHumedadPct() < 20.0;
    }
}

public class SensorTemperatura extends Sensor {

    private double celsius;

    public SensorTemperatura(
            String id,
            String ubicacion,
            boolean activo) {

        super(id, ubicacion, activo);
        this.celsius = 15.0;
    }

    @Override
    public double tomarLectura() {

        celsius = 15.0 + (Math.random() * 30.0);

        guardarLectura(celsius);

        return celsius;
    }

    public double getCelsius() {
        return celsius;
    }

    @Override
    public boolean estaEnEstadoCritico() {

        if (!tieneLectura()) {
            return false;
        }

        return getCelsius() > 38.0;
    }
}

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EstacionMonitoreo {

    private final List<Sensor> sensores;

    public EstacionMonitoreo() {
        sensores = new ArrayList<>();
    }

    public void agregarSensor(Sensor sensor) {

        if (sensor == null) {
            throw new IllegalArgumentException(
                "No se puede agregar un sensor null."
            );
        }

        sensores.add(sensor);
    }

    public void procesarLecturas() {

        for (Sensor sensor : sensores) {

            double lectura = sensor.tomarLectura();

            System.out.println(
                "Sensor: " + sensor.getId()
                + " | Ubicación: " + sensor.getUbicacion()
                + " | Lectura: " + String.format("%.2f", lectura)
                + " | Estado: " + sensor.evaluarEstado()
            );
        }
    }

    public List<Sensor> obtenerSensoresCriticos() {

        List<Sensor> sensoresCriticos = new ArrayList<>();

        for (Sensor sensor : sensores) {

            if (sensor.estaEnEstadoCritico()) {
                sensoresCriticos.add(sensor);
            }
        }

        return sensoresCriticos;
    }

    public List<Sensor> getSensores() {
        return Collections.unmodifiableList(sensores);
    }
}
