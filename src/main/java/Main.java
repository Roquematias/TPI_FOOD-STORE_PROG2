
import dao.CategoriaDAO;
import dao.UsuarioDAO;
import entities.Categoria;
import entities.Usuario;
import enums.Rol;
import dao.ProductoDAO;
import entities.Producto;
import dao.PedidoDAO;
import entities.Pedido;
import enums.Estado;
import entities.DetallePedido;
import enums.FormaPago;
import exception.EntityNotFoundException;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private static final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static final ProductoDAO productoDAO = new ProductoDAO();
    private static final PedidoDAO pedidoDAO = new PedidoDAO();

    public static void main(String[] args) {
        int opcion;
        do {
            System.out.println("\n=== SISTEMA DE PEDIDOS (FOOD STORE) ===");
            System.out.println("1. Gestión de Categorías");
            System.out.println("2. Gestión de Productos");
            System.out.println("3. Gestión de Usuarios");
            System.out.println("4. Gestión de Pedidos");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");
            opcion = tomarEntero();

            switch (opcion) {
                case 1 -> menuCategorias();
                case 2 -> menuProductos();
                case 3 -> menuUsuarios();
                case 4 -> menuPedidos();
                case 0 -> System.out.println("¡Gracias por utilizar Food Store!");
                default -> System.out.println("Opción no válida en el Menú Principal.");
            }
        } while (opcion != 0);
    }

    private static void menuCategorias() {
        int op;
        do {
            System.out.println("\n--- SUBMENÚ CATEGORÍAS ---");
            System.out.println("1. Crear categoría");
            System.out.println("2. Listar categorías");
            System.out.println("3. Editar categoría");
            System.out.println("4. Eliminar categoría - Soft Delete");
            System.out.println("0. Volver al Menú Principal");
            System.out.print("Seleccione una opción: ");
            op = tomarEntero();

            switch (op) {
                case 1 -> {
                    System.out.print("Ingrese el nombre de la categoría: ");
                    String nombre = scanner.nextLine();
                    System.out.print("Ingrese la descripción: ");
                    String desc = scanner.nextLine();

                    Categoria nuevaCat = new Categoria();
                    nuevaCat.setNombre(nombre);
                    nuevaCat.setDescripcion(desc);

                    categoriaDAO.guardar(nuevaCat);
                    System.out.println("¡Categoría guardada con éxito! ID asignado: " + nuevaCat.getId());
                }
                case 2 -> {
                    System.out.println("\n--- LISTA DE CATEGORÍAS EN BD ---");
                    List<Categoria> lista = categoriaDAO.listarTodo();
                    if (lista.isEmpty()) {
                        System.out.println("No hay categorías registradas o activas.");
                    } else {
                        for (Categoria cat : lista) {
                            System.out.println(cat);
                        }
                    }
                }
                case 3 -> {
                    System.out.print("Ingrese el ID de la categoría a editar: ");
                    long idEditar = tomarLong();
                    System.out.print("Ingrese el NUEVO nombre: ");
                    String nuevoNombre = scanner.nextLine();
                    System.out.print("Ingrese la NUEVA descripción: ");
                    String nuevaDesc = scanner.nextLine();

                    Categoria catEditada = new Categoria();
                    catEditada.setId(idEditar);
                    catEditada.setNombre(nuevoNombre);
                    catEditada.setDescripcion(nuevaDesc);

                    categoriaDAO.actualizar(catEditada);
                }
                case 4 -> {
                    System.out.print("Ingrese el ID de la categoría a eliminar: ");
                    long idEliminar = tomarLong();
                    System.out.print("¿Está seguro de eliminar la categoría ID " + idEliminar + "? (S/N): ");
                    String confirmacion = scanner.nextLine().trim().toUpperCase();
                    if (confirmacion.equals("S")) {
                        categoriaDAO.eliminarLogica(idEliminar);
                    } else {
                        System.out.println("Operación cancelada. No se modificó nada.");
                    }
                }
                case 0 -> System.out.println("Volviendo al menú principal...");
                default -> System.out.println("Opción no válida en el Submenú.");
            }
        } while (op != 0);
    }

    private static void menuUsuarios() {
        int op;
        do {
            System.out.println("\n--- SUBMENÚ USUARIOS ---");
            System.out.println("1. Crear usuario");
            System.out.println("2. Listar usuarios");
            System.out.println("3. Eliminar usuario - Soft Delete");
            System.out.println("0. Volver al Menú Principal");
            System.out.print("Seleccione una opción: ");
            op = tomarEntero();

            switch (op) {
                case 1 -> {
                    Usuario nuevoUsu = new Usuario();
                    System.out.print("Ingrese Nombre: ");
                    nuevoUsu.setNombre(scanner.nextLine());

                    System.out.print("Ingrese Apellido: ");
                    nuevoUsu.setApellido(scanner.nextLine());

                    System.out.print("Ingrese Mail: ");
                    nuevoUsu.setMail(scanner.nextLine());

                    System.out.print("Ingrese Número de Celular: ");
                    nuevoUsu.setCelular(scanner.nextLine());

                    System.out.print("Ingrese Contraseña: ");
                    nuevoUsu.setContasenia(scanner.nextLine());

                    System.out.println("Seleccione Rol (1. ADMIN | 2. USUARIO): ");
                    int r = tomarEntero();
                    nuevoUsu.setRol(r == 1 ? Rol.ADMIN : Rol.USUARIO);

                    usuarioDAO.guardar(nuevoUsu);
                    System.out.println("¡Usuario creado con éxito! ID asignado: " + nuevoUsu.getId());
                }
                case 2 -> {
                    System.out.println("\n--- LISTA DE USUARIOS EN BD ---");
                    List<Usuario> lista = usuarioDAO.listarTodo();
                    if (lista.isEmpty()) {
                        System.out.println("No hay usuarios registrados.");
                    } else {
                        for (Usuario u : lista) {
                            System.out.println(u);
                        }
                    }
                }
                case 3 -> {
                    System.out.print("Ingrese el ID del usuario a eliminar: ");
                    long idEliminar = tomarLong();
                    System.out.print("¿Está seguro de eliminar al usuario ID " + idEliminar + "? (S/N): ");
                    String confirmacion = scanner.nextLine().trim().toUpperCase();
                    if (confirmacion.equals("S")) {
                        usuarioDAO.eliminarLogica(idEliminar);
                    } else {
                        System.out.println("Operación cancelada.");
                    }
                }
                case 0 -> System.out.println("Volviendo al menú principal...");
                default -> System.out.println("Opción no válida.");
            }
        } while (op != 0);
    }

    private static int tomarEntero() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private static long tomarLong() {
        try {
            return Long.parseLong(scanner.nextLine().trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private static void menuProductos() {
        int op;
        do {
            System.out.println("\n--- SUBMENÚ PRODUCTOS ---");
            System.out.println("1. Crear producto)");
            System.out.println("2. Listar productos)");
            System.out.println("3. Eliminar producto - Soft Delete)");
            System.out.println("0. Volver al Menú Principal");
            System.out.print("Seleccione una opción: ");
            op = tomarEntero();

            switch (op) {
                case 1 -> {
                    Producto nuevoProd = new Producto();
                    System.out.print("Ingrese Nombre del Producto: ");
                    nuevoProd.setNombre(scanner.nextLine());

                    System.out.print("Ingrese Precio: ");
                    try {
                        nuevoProd.setPrecio(Double.parseDouble(scanner.nextLine().trim()));
                    } catch (Exception e) {
                        nuevoProd.setPrecio(0.0);
                    }

                    System.out.print("Ingrese el Stock disponible: ");
                    try {
                        nuevoProd.setStock(Integer.parseInt(scanner.nextLine().trim()));
                    } catch (Exception e) {
                        nuevoProd.setStock(0);
                    }

                    nuevoProd.setDisponible(true);

                    System.out.print("Ingrese el ID de la Categoría a la que pertenece: ");
                    long idCat = tomarLong();

                    Categoria catAsignada = new Categoria();
                    catAsignada.setId(idCat);
                    nuevoProd.setCategoria(catAsignada);

                    productoDAO.guardar(nuevoProd);
                    if (nuevoProd.getId() != null) {
                        System.out.println("¡Producto creado con éxito! ID asignado: " + nuevoProd.getId());
                    }
                }
                case 2 -> {
                    System.out.println("\n--- LISTA DE PRODUCTOS EN BD ---");
                    List<Producto> lista = productoDAO.listarTodo();
                    if (lista.isEmpty()) {
                        System.out.println("No hay productos registrados.");
                    } else {
                        for (Producto p : lista) {
                            System.out.println(p);
                        }
                    }
                }
                case 3 -> {
                    System.out.print("Ingrese el ID del producto a eliminar: ");
                    long idEliminar = tomarLong();
                    System.out.print("¿Está seguro de eliminar el producto ID " + idEliminar + "? (S/N): ");
                    String confirmacion = scanner.nextLine().trim().toUpperCase();
                    if (confirmacion.equals("S")) {
                        productoDAO.eliminarLogica(idEliminar);
                    } else {
                        System.out.println("Operación cancelada.");
                    }
                }
                case 0 -> System.out.println("Volviendo al menú principal...");
                default -> System.out.println("Opción no válida.");
            }
        } while (op != 0);
    }
    private static void menuPedidos() {
        int op;
        do {
            System.out.println("\n--- SUBMENÚ PEDIDOS ---");
            System.out.println("1. Crear Nuevo Pedido");
            System.out.println("2. Listar Pedidos (Cabecera)");
            System.out.println("3. Ver Detalle de un Pedido Específico");
            System.out.println("4. Actualizar Estado y Forma de Pago)");
            System.out.println("5. Eliminar Pedido - Soft Delete");
            System.out.println("0. Volver al Menú Principal");
            System.out.print("Seleccione una opción: ");
            op = tomarEntero();

            switch (op) {
                case 1 -> {
                    Pedido nuevoPedido = new Pedido();
                    System.out.print("Ingrese el ID del Usuario que realiza el pedido: ");
                    long idUsuario = tomarLong();
                    Usuario cliente = new Usuario();
                    cliente.setId(idUsuario);
                    nuevoPedido.setUsuario(cliente);

                    nuevoPedido.setEstado(Estado.PENDIENTE);

                    System.out.print("Ingrese el ID del Producto a comprar: ");
                    long idProd = tomarLong();
                    System.out.print("Ingrese el precio actual del producto: $");
                    double precioProd = 0.0;
                    try {
                        precioProd = Double.parseDouble(scanner.nextLine().trim());
                    } catch (Exception e) { precioProd = 0.0; }

                    System.out.print("Ingrese la Cantidad: ");
                    int cant = tomarEntero();

                    Producto prodSeleccionado = new Producto();
                    prodSeleccionado.setId(idProd);
                    prodSeleccionado.setPrecio(precioProd);

                    nuevoPedido.addDetallePedido(cant, prodSeleccionado);
                    pedidoDAO.guardar(nuevoPedido);
                }
                case 2 -> {
                    System.out.println("\n--- LISTA DE PEDIDOS EN BD ---");
                    List<Pedido> lista = pedidoDAO.listarTodo();
                    if (lista.isEmpty()) {
                        System.out.println("No hay pedidos registrados.");
                    } else {
                        for (Pedido ped : lista) {
                            System.out.println(ped);
                        }
                    }
                }
                case 3 -> {
                    System.out.print("Ingrese el ID del Pedido que desea consultar: ");
                    long idPed = tomarLong();
                    List<DetallePedido> detalles = pedidoDAO.buscarDetallesPorPedidoId(idPed);
                    if (detalles.isEmpty()) {
                        System.out.println("No se encontraron detalles para el Pedido ID " + idPed + " o el pedido no existe.");
                    } else {
                        System.out.println("\n=== DESGLOSE DEL PEDIDO ID: " + idPed + " ===");
                        double totalPedido = 0;
                        for (DetallePedido det : detalles) {
                            System.out.println("- Producto: " + det.getProducto().getNombre() +
                                    " | Cantidad: " + det.getCantidad() +
                                    " | Precio Unit: $" + det.getProducto().getPrecio() +
                                    " | Subtotal: $" + det.getSubtotal());
                            totalPedido += det.getSubtotal();
                        }
                        System.out.println("=========================================");
                        System.out.println("TOTAL GENERAL DEL PEDIDO: $" + totalPedido);
                    }
                }
                case 4 -> {
                    System.out.print("Ingrese el ID del Pedido a modificar: ");
                    long idModificar = tomarLong();

                    System.out.println("Seleccione el NUEVO Estado:");
                    System.out.println("1. PENDIENTE | 2. CONFIRMADO | 3. TERMINADO | 4. CANCELADO");
                    int estOp = tomarEntero();
                    Estado nuevoEst = switch (estOp) {
                        case 2 -> Estado.CONFIRMADO;
                        case 3 -> Estado.TERMINADO;
                        case 4 -> Estado.CANCELADO;
                        default -> Estado.PENDIENTE;
                    };

                    System.out.println("Seleccione la NUEVA Forma de Pago:");
                    System.out.println("1. EFECTIVO | 2. TARJETA | 3. TRANSFERENCIA");
                    int pagoOp = tomarEntero();
                    FormaPago nuevaForma = switch (pagoOp) {
                        case 2 -> FormaPago.TARJETA;
                        case 3 -> FormaPago.TRANSFERENCIA;
                        default -> FormaPago.EFECTIVO;
                    };

                    try {
                        pedidoDAO.actualizarEstadoYPago(idModificar, nuevoEst.name(), nuevaForma.name());
                    } catch (EntityNotFoundException e) {
                        System.out.println("Error de validación: " + e.getMessage());
                    }
                }
                case 5 -> {
                    System.out.print("Ingrese el ID del Pedido a eliminar: ");
                    long idEliminar = tomarLong();
                    System.out.print("¿Está seguro de eliminar el pedido ID " + idEliminar + "? (S/N): ");
                    String confirmacion = scanner.nextLine().trim().toUpperCase();

                    if (confirmacion.equals("S")) {
                        try {
                            pedidoDAO.eliminarLogica(idEliminar);
                        } catch (EntityNotFoundException e) {
                            System.out.println("Error de validación: " + e.getMessage());
                        }
                    } else {
                        System.out.println("Operación cancelada. No se modificó nada.");
                    }
                }
                case 0 -> System.out.println("Volviendo al menú principal...");
                default -> System.out.println("Opción no válida.");
            }
        } while (op != 0);
    }
}