package org.jsp.LoginAndRegister.Controller;

import org.jsp.LoginAndRegister.Entity.Producto;
import org.jsp.LoginAndRegister.Repository.ProductoRepository;
import org.jsp.LoginAndRegister.Repository.CategoriaProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaProductoRepository categoriaProductoRepository;

    // --- LISTAR (Inicio) ---
    @GetMapping
    public String listarProductos(Model model) {
        configurarModelo(model, new Producto(), false);
        return "crud_productos";
    }

    // --- GUARDAR (Crear / Editar) ---
    @PostMapping("/guardar")
    public String guardarProducto(@ModelAttribute Producto producto) {
        productoRepository.save(producto);
        return "redirect:/productos";
    }

    // --- EDITAR (Formulario con datos) ---
    @GetMapping("/editar/{id}")
    public String editarProducto(@PathVariable Long id, Model model) {
        Optional<Producto> producto = productoRepository.findById(id);
        if (producto.isPresent()) {
            configurarModelo(model, producto.get(), false);
            return "crud_productos";
        }
        return "redirect:/productos";
    }

    // --- VER (Solo lectura) ---
    @GetMapping("/ver/{id}")
    public String verProducto(@PathVariable Long id, Model model) {
        Optional<Producto> producto = productoRepository.findById(id);
        if (producto.isPresent()) {
            configurarModelo(model, producto.get(), true);
            return "crud_productos";
        }
        return "redirect:/productos";
    }

    // --- ELIMINAR ---
    @GetMapping("/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id) {
        productoRepository.deleteById(id);
        return "redirect:/productos";
    }

    // --- BUSCAR ---
    @GetMapping("/buscar")
    public String buscarProductos(@RequestParam String nombre, Model model) {
        List<Producto> productos = productoRepository.findAll();
        String query = nombre.toLowerCase();

        List<Producto> filtrados = productos.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(query) ||
                        (p.getDescripcion() != null && p.getDescripcion().toLowerCase().contains(query)))
                .toList();

        model.addAttribute("listaProductos", filtrados);
        model.addAttribute("categorias", categoriaProductoRepository.findAll());
        model.addAttribute("producto", new Producto());
        model.addAttribute("readonly", false);
        return "crud_productos";
    }

    // Helper para configurar el modelo y evitar duplicidad
    private void configurarModelo(Model model, Producto producto, boolean readonly) {
        model.addAttribute("producto", producto);
        model.addAttribute("listaProductos", productoRepository.findAll());
        model.addAttribute("categorias", categoriaProductoRepository.findAll());
        model.addAttribute("readonly", readonly);
    }
}