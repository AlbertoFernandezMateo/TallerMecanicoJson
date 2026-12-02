package org.iesalandalus.programacion.tallermecanico.modelo.negocio.sql;

import org.iesalandalus.programacion.tallermecanico.modelo.TallerMecanicoExcepcion;
import org.iesalandalus.programacion.tallermecanico.modelo.dominio.*;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.ITrabajos;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Trabajos implements ITrabajos {
    private static Trabajos instancia;
    private Connection conexion;

    private Trabajos() {
    }

    public static Trabajos getInstancia() {
        if (instancia == null) {
            instancia = new Trabajos();
        }
        return instancia;
    }

    @Override
    public void comenzar() {
        conexion = Sql.getConnection();
    }

    @Override
    public void terminar() {
        Sql.cerrarConexion();
    }

    @Override
    public List<Trabajo> get() {
        if (conexion == null){
            System.out.println("ES NULA!");
        }

        List<Trabajo> listaTrabajo = new ArrayList<>();
        String sql = "SELECT * FROM trabajos";

        try {
            assert conexion != null;
            Statement sentencia = conexion.createStatement();
            ResultSet resultado = sentencia.executeQuery(sql);
            while (resultado.next()) {
                String tipo = resultado.getString("tipo");
                if (tipo.equals("Revisión")){
                    Trabajo trabajo = new Revision(
                            resultado.getObject("Cliente",Cliente.class),
                            resultado.getObject("Vehiculo",Vehiculo.class),
                            resultado.getDate("fechaInicio").toLocalDate());
                } else if (tipo.equals("Mecánico")) {
                    Trabajo trabajo = new Mecanico(
                            resultado.getObject("Cliente",Cliente.class),
                            resultado.getObject("Vehiculo",Vehiculo.class),
                            resultado.getDate("fechaInicio").toLocalDate());
                }
            }
            resultado.close();
            sentencia.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return listaTrabajo;
    }

    @Override
    public List<Trabajo> get(Cliente cliente) {
        if (conexion == null){
            System.out.println("ES NULA!");
        }

        List<Trabajo> listaTrabajo = new ArrayList<>();
        String sql = "SELECT * FROM trabajo WHERE dni = ?";

        try {
            PreparedStatement sentencia = conexion.prepareStatement(sql);
            sentencia.setString(1, cliente.getDni());
            ResultSet resultado = sentencia.executeQuery();
            while (resultado.next()) {
                String tipo = resultado.getString("tipo");
                if (tipo.equals("Revisión")){
                    Trabajo trabajo = new Revision(
                            resultado.getObject("Cliente",Cliente.class),
                            resultado.getObject("Vehiculo",Vehiculo.class),
                            resultado.getDate("fechaInicio").toLocalDate());
                } else if (tipo.equals("Mecánico")) {
                    Trabajo trabajo = new Mecanico(
                            resultado.getObject("Cliente",Cliente.class),
                            resultado.getObject("Vehiculo",Vehiculo.class),
                            resultado.getDate("fechaInicio").toLocalDate());
                }
            }
            resultado.close();
            sentencia.close();
        }
        catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return listaTrabajo;
    }

    @Override
    public List<Trabajo> get(Vehiculo vehiculo) {
        if (conexion == null){
            System.out.println("ES NULA!");
        }

        List<Trabajo> listaTrabajo = new ArrayList<>();
        String sql = "SELECT * FROM trabajo WHERE matricula = ?";

        try {
            assert conexion != null;
            PreparedStatement sentencia = conexion.prepareStatement(sql);
            sentencia.setString(1, vehiculo.matricula());
            ResultSet resultado = sentencia.executeQuery();
            while (resultado.next()) {
                String tipo = resultado.getString("tipo");
                // El cliente se reconstruye a partir del DNI guardado en la fila
                Cliente cliente = Clientes.getInstancia().buscar(Cliente.get(resultado.getString("cliente")));
                if (tipo.equals("Revisión")){
                    Trabajo trabajo = new Revision(
                            cliente,
                            vehiculo,
                            resultado.getDate("fechaInicio").toLocalDate());
                    listaTrabajo.add(trabajo);
                } else if (tipo.equals("Mecánico")) {
                    Trabajo trabajo = new Mecanico(
                            cliente,
                            vehiculo,
                            resultado.getDate("fechaInicio").toLocalDate());
                    listaTrabajo.add(trabajo);
                }
            }
            resultado.close();
            sentencia.close();
        }
        catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return listaTrabajo;
    }

    @Override
    public Map<TipoTrabajo, Integer> getEstadisticasMensuales(LocalDate mes) {
        return Map.of();
    }

    @Override
    public void insertar(Trabajo trabajo) throws TallerMecanicoExcepcion {
        if (buscar(trabajo) != null) {
            System.out.println("El trabajo a insertar existe para el cliente: " + Trabajo.));
        } else {
            String sql = "INSERT INTO Trabajo (cliente,vehiculo,fechaInicio,fechaFin,tipo,horas,precioMaterial) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try {
                System.out.println("Sentencia: " + sql);
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                sentencia.setObject(1, trabajo.getCliente());
                sentencia.setObject(2, trabajo.getVehiculo());
                //
                sentencia.setDate(3, Date.valueOf(trabajo.getFechaInicio()));
                if (trabajo.getFechaFin() != null) {
                    sentencia.setDate(4, Date.valueOf(trabajo.getFechaFin()));
                } else {
                    sentencia.setNull(4, Types.DATE);
                }
                //
                if (trabajo instanceof Revision revision){
                    sentencia.setString(5, "Revisión");
                } else if (trabajo instanceof Mecanico mecanico){
                    sentencia.setString(5, "Mecánico");
                    sentencia.setFloat(7,mecanico.getPrecioMaterial());
                }
                sentencia.setInt(6,trabajo.getHoras());
                int filas = sentencia.executeUpdate();
                System.out.println("Insertado:" + filas);
                sentencia.close();
            } catch (SQLException e) {

                System.out.println(e.getMessage());
            }
        }
    }

    @Override
    public Trabajo anadirHoras(Trabajo trabajo, int horas) throws TallerMecanicoExcepcion {
        return null;
    }

    @Override
    public Trabajo anadirPrecioMaterial(Trabajo trabajo, float precioMaterial) throws TallerMecanicoExcepcion {
        return null;
    }

    @Override
    public Trabajo cerrar(Trabajo trabajo, LocalDate fechaFin) throws TallerMecanicoExcepcion {
        return null;
    }

    @Override
    public Trabajo buscar(Trabajo trabajo) {
        return null;
    }

    @Override
    public void borrar(Trabajo trabajo) throws TallerMecanicoExcepcion {
        if (buscar(trabajo) == null) {
            System.out.println("El trabajo a borrar no existe, revisa los trabajo del cliente: " + trabajo.getCliente().getDni());
        } else {
            String sql = "DELETE from vehiculos where matricula = ";
            try {
                System.out.println("Sentencia: " + sql);
                Statement sentencia = conexion.createStatement();
                int filas = sentencia.executeUpdate(sql);
                sentencia.close();
                System.out.println("Borrado:" + filas);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}